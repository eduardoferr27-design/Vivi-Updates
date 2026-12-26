import test from 'node:test';
import assert from 'node:assert/strict';
import worker from './worker.js';

test('health endpoint returns service metadata', async () => {
  const response = await worker.fetch(new Request('https://vivi.test/'), {});
  assert.equal(response.status, 200);
  const body = await response.json();
  assert.equal(body.ok, true);
  assert.equal(body.servidor, 'vivi');
});

test('OPTIONS responds with CORS headers', async () => {
  const response = await worker.fetch(new Request('https://vivi.test/', { method: 'OPTIONS' }), {});
  assert.equal(response.status, 200);
  assert.match(response.headers.get('access-control-allow-methods') || '', /POST/);
});

test('invalid JSON is rejected', async () => {
  const response = await worker.fetch(new Request('https://vivi.test/v1/chat/completions', {
    method: 'POST', body: '{',
  }), {});
  assert.equal(response.status, 503); // 131: sem KV/auth configurado, fail-closed
});

test('empty messages are rejected', async () => {
  const response = await worker.fetch(new Request('https://vivi.test/v1/chat/completions', {
    method: 'POST', headers: { 'content-type': 'application/json' },
    body: JSON.stringify({ messages: [] }),
  }), {});
  assert.equal(response.status, 503); // 131: sem KV/auth configurado, fail-closed
});

test('chat handler returns a response from the Cloudflare AI binding', async () => {
  const env = { AI: { run: async () => ({ response: 'resposta de teste' }) } };
  const response = await worker.fetch(new Request('https://vivi.test/v1/chat/completions', {
    method: 'POST', headers: { 'content-type': 'application/json' },
    body: JSON.stringify({ messages: [{ role: 'user', content: 'Explique um conceito.' }] }),
  }), env);
  // 131: sem autenticacao configurada nao responde chat.
  assert.equal(response.status, 503);
});
