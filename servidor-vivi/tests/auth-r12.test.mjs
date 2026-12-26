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
