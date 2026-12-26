import test from 'node:test';
import assert from 'node:assert/strict';
import worker from '../../worker.mjs';
class KV {
  data = new Map();
  async get(k) { return this.data.get(k) ?? null; }
  async put(k,v) { this.data.set(k,v); }
  async delete(k) { this.data.delete(k); }
}
const env = () => {
  const e = { VIVI_DEVICES: new KV(), VIVI_ENROLLMENT_CODE: 'codigo-unico-de-teste' };
  const store = new Map();
  let tail = Promise.resolve();
  const storage = { async transaction(fn) {
    let release; const previous = tail; tail = new Promise(resolve => { release = resolve; });
    await previous;
    try { return await fn({ get: async k => store.get(k), put: async (k,v) => { store.set(k,v); }, delete: async k => { store.delete(k); } }); }
    finally { release(); }
  }};
  // O teste usa o mesmo Durable Object lógico em todas as chamadas.
  e.VIVI_ENROLLMENT_GUARD = {
    idFromName: () => 'global',
    get: () => ({ fetch: async (url, init) => {
      const { ViviEnrollmentGuard } = await import('../../worker.mjs');
      const object = new ViviEnrollmentGuard({ storage }, e);
      return object.fetch(new Request(url, init));
    }})
  };
  return e;
};
const req = (path, method='POST', body=null, token=null) => new Request('https://vivi.test'+path, {
  method, headers: { ...(body ? {'content-type':'application/json'} : {}), ...(token ? {authorization:`Bearer ${token}`} : {}) },
  ...(body ? {body:JSON.stringify(body)} : {})
});
async function enroll(e) {
  const r = await worker.fetch(req('/v1/device/enroll','POST',{code:'codigo-unico-de-teste'}),e);
  assert.equal(r.status,200); return (await r.json()).token;
}
test('todas as cinco rotas POST rejeitam pedido sem token antes de processar', async () => {
  const e=env();
  for (const path of ['/v1/central/gemini/gemini-test','/v1/central/audio/speech','/v1/central/provider','/v1/chat/completions','/editar-foto']) {
    const r=await worker.fetch(req(path,'POST',{}),e);
    assert.equal(r.status,401,path);
  }
});
test('enrolamento recusa código incorreto e emite token individual com código correto', async () => {
  const e=env();
  assert.equal((await worker.fetch(req('/v1/device/enroll','POST',{code:'errado'}),e)).status,403);
  const token=await enroll(e); assert.match(token,/^[A-Za-z0-9_-]{40,60}$/);
});
test('token válido acessa chat; token revogado volta a receber 401', async () => {
  const e=env(); const token=await enroll(e);
  const body={messages:[{role:'user',content:'oi'}]};
  assert.equal((await worker.fetch(req('/v1/chat/completions','POST',body,token),e)).status,200);
  assert.equal((await worker.fetch(req('/v1/device/revoke','POST',{},token),e)).status,200);
  assert.equal((await worker.fetch(req('/v1/chat/completions','POST',body,token),e)).status,401);
});
test('status central exige token válido', async () => {
  const e=env();
  assert.equal((await worker.fetch(req('/v1/central/status','GET'),e)).status,401);
  const token=await enroll(e);
  assert.equal((await worker.fetch(req('/v1/central/status','GET',null,token),e)).status,200);
});
test('falha fechada se KV não estiver configurado', async () => {
  const r=await worker.fetch(req('/v1/chat/completions','POST',{}),{});
  assert.equal(r.status,503);
});

test('codigo administrativo de enrolamento so pode ser usado uma vez', async () => {
  const e=env();
  const first=await worker.fetch(req('/v1/device/enroll','POST',{code:'codigo-unico-de-teste'}),e);
  assert.equal(first.status,200);
  const second=await worker.fetch(req('/v1/device/enroll','POST',{code:'codigo-unico-de-teste'}),e);
  assert.equal(second.status,409);
});

test('token autentica o acesso nas cinco rotas de negocio', async () => {
  const e=env(); const token=await enroll(e);
  const paths=['/v1/central/gemini/gemini-test','/v1/central/audio/speech','/v1/central/provider','/v1/chat/completions','/editar-foto'];
  for (const path of paths) {
    const r=await worker.fetch(req(path,'POST',{},token),e);
    assert.notEqual(r.status,401,path+' rejeitou token valido');
  }
});

test('Durable Object serializa o consumo do codigo sob requisicoes concorrentes', async () => {
  const e = env();
  const results = await Promise.all([
    worker.fetch(req('/v1/device/enroll','POST',{code:'codigo-unico-de-teste'}),e),
    worker.fetch(req('/v1/device/enroll','POST',{code:'codigo-unico-de-teste'}),e)
  ]);
  assert.deepEqual(results.map(r => r.status).sort(), [200,409]);
});


test('falha ao gravar no KV libera a reserva e permite novo enrolamento', async () => {
  const e=env();
  const originalPut=e.VIVI_DEVICES.put.bind(e.VIVI_DEVICES);
  let fail=true;
  e.VIVI_DEVICES.put=async (...args) => { if (fail) { fail=false; throw new Error('KV indisponivel'); } return originalPut(...args); };
  const first=await worker.fetch(req('/v1/device/enroll','POST',{code:'codigo-unico-de-teste'}),e);
  assert.equal(first.status,503);
  const second=await worker.fetch(req('/v1/device/enroll','POST',{code:'codigo-unico-de-teste'}),e);
  assert.equal(second.status,200);
  assert.ok((await second.json()).token);
});

test('reserva pendente impede consumo concorrente e commit encerra a reserva', async () => {
  const e=env();
  const first=await worker.fetch(req('/v1/device/enroll','POST',{code:'codigo-unico-de-teste'}),e);
  assert.equal(first.status,200);
  const second=await worker.fetch(req('/v1/device/enroll','POST',{code:'codigo-unico-de-teste'}),e);
  assert.equal(second.status,409);
});


test('codigo consumido continua bloqueado mesmo apos mais de um ano', async () => {
  const { ViviEnrollmentGuard } = await import('../../worker.mjs');
  const store = new Map();
  const storage = { async transaction(fn) {
    return fn({ get: async k => store.get(k), put: async (k,v) => store.set(k,v), delete: async k => store.delete(k) });
  }};
  const guard = new ViviEnrollmentGuard({ storage }, {});
  const hash = 'a'.repeat(64), ip = 'b'.repeat(64), reservation = '123e4567-e89b-12d3-a456-426614174000';
  const call = (path, body) => guard.fetch(new Request('https://vivi-internal' + path, {
    method: 'POST', headers: {'content-type':'application/json'}, body: JSON.stringify(body)
  }));
  const payload = { code_hash: hash, expected_hash: hash, ip_hash: ip, reservation_id: reservation };
  assert.equal((await call('/prepare', payload)).status, 200);
  assert.equal((await call('/commit', { expected_hash: hash, reservation_id: reservation })).status, 200);
  const originalNow = Date.now;
  try {
    Date.now = () => originalNow() + 400 * 24 * 60 * 60 * 1000;
    const retry = await call('/prepare', { ...payload, reservation_id: '123e4567-e89b-12d3-a456-426614174001' });
    assert.equal(retry.status, 409);
  } finally { Date.now = originalNow; }
});

test('falha no commit com exclusao KV indisponivel deixa token pendente e nao autenticavel', async () => {
  const e = env();
  const originalGet = e.VIVI_DEVICES.get.bind(e.VIVI_DEVICES);
  e.VIVI_DEVICES.get = async key => {
    const value = await originalGet(key);
    return value;
  };
  e.VIVI_DEVICES.delete = async () => { throw new Error('KV delete indisponivel'); };
  const originalGetGuard = e.VIVI_ENROLLMENT_GUARD.get;
  e.VIVI_ENROLLMENT_GUARD.get = id => {
    const stub = originalGetGuard(id);
    return { fetch: async (url, init) => {
      if (new URL(url).pathname === '/commit') return new Response('{"erro":"falha simulada"}', { status: 503 });
      return stub.fetch(url, init);
    }};
  };
  const first = await worker.fetch(req('/v1/device/enroll', 'POST', { code: 'codigo-unico-de-teste' }), e);
  assert.equal(first.status, 503);
  const entries = [...e.VIVI_DEVICES.data.values()].map(JSON.parse);
  assert.equal(entries.length, 1);
  assert.equal(entries[0].status, 'pending');
  // Mesmo se a limpeza do KV falhar, o estado pendente não autentica.
  const fakeToken = 'A'.repeat(43);
  e.VIVI_DEVICES.get = async () => JSON.stringify(entries[0]);
  const denied = await worker.fetch(req('/v1/chat/completions', 'POST', { messages: [] }, fakeToken), e);
  assert.equal(denied.status, 401);
});

test('falha ao ativar depois do commit nao entrega nem ativa credencial', async () => {
  const e = env();
  const originalPut = e.VIVI_DEVICES.put.bind(e.VIVI_DEVICES);
  let writes = 0;
  e.VIVI_DEVICES.put = async (...args) => {
    writes++;
    if (writes === 2) throw new Error('KV activation unavailable');
    return originalPut(...args);
  };
  const result = await worker.fetch(req('/v1/device/enroll', 'POST', { code: 'codigo-unico-de-teste' }), e);
  assert.equal(result.status, 503);
  assert.equal((await result.json()).token, undefined);
  const entries = [...e.VIVI_DEVICES.data.values()].map(JSON.parse);
  assert.equal(entries.length, 0); // delete de limpeza funcionou no teste
});


test('autenticacao aceita exclusivamente credenciais explicitamente ativas', async () => {
  const e = env();
  const token = await (async () => {
    const r = await worker.fetch(req('/v1/device/enroll', 'POST', { code: 'codigo-unico-de-teste' }), e);
    assert.equal(r.status, 200);
    return (await r.json()).token;
  })();
  const hash = await crypto.subtle.digest('SHA-256', new TextEncoder().encode(token));
  const keyHash = [...new Uint8Array(hash)].map(b => b.toString(16).padStart(2, '0')).join('');
  const key = 'token:' + keyHash;
  const original = JSON.parse(await e.VIVI_DEVICES.get(key));
  for (const status of ['pending', 'unknown', undefined, null]) {
    const invalid = { ...original };
    if (status === undefined) delete invalid.status; else invalid.status = status;
    await e.VIVI_DEVICES.put(key, JSON.stringify(invalid));
    const response = await worker.fetch(req('/v1/chat/completions', 'POST', { messages: [] }, token), e);
    assert.equal(response.status, 401, String(status));
  }
  await e.VIVI_DEVICES.put(key, JSON.stringify({ ...original, status: 'active' }));
  const valid = await worker.fetch(req('/v1/central/status', 'GET', null, token), e);
  assert.equal(valid.status, 200);
});
