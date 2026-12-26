// Servidor da Vivi (grátis, Cloudflare Workers).
// Acesso protegido por token individual emitido no enrolamento do dispositivo.
// X-Cliente é apenas informativo; nunca é usado como autenticação.
// Rotas:
//   GET  /                      -> estado do servidor
//   POST /v1/chat/completions  -> conversa (formato OpenAI)
// 92.0: rotas/modelos gratis mais fortes primeiro em corrida,
// resposta curta, saudacao na hora e montagem de codigo com
// contexto numerado + edicao por linhas. Sem chave nova, sem pagar.
// 72.0: CORRIDA paralela — primeira empresa que responder vence,
// sem esperar uma por uma (era a demora de minutos). Saudação
// curta responde na hora, sem chamar empresa nenhuma.
// 71.0: mais empresas grátis por trás — Cloudflare Workers AI (na
// própria conta dele, cota grátis), OVHcloud (modelos da Meta,
// Microsoft/OpenAI, Mistral e Qwen), Kilo, Pollinations e LLM7.
// Se uma limitar/falhar/responder vazio, tenta a próxima sozinho.
// Limite honesto: quem responde são servidores grátis de terceiros;
// eles ainda podem limitar/falhar. Este servidor não guarda conversa,
// não pede senha/código e não tem chave nenhuma dentro.

const EMPRESAS = ["Cloudflare", "OVHcloud", "Kilo", "Pollinations", "LLM7"];
const OVH = "https://oai.endpoints.kepler.ai.cloud.ovh.net/v1/chat/completions";
const ROTAS = [
  [OVH, "gpt-oss-120b"],
  [OVH, "Meta-Llama-3_3-70B-Instruct"],
  [OVH, "Mistral-Small-3.2-24B-Instruct-2506"],
  ["https://ai-gateway.kilo.ai/api/v1/chat/completions", "kilo-auto/free"],
  [OVH, "gpt-oss-20b"],
  [OVH, "Qwen3.8-27B"],
  ["https://text.pollinations.ai/openai", "openai"],
  ["https://api.llm7.io/v1/chat/completions", "default"],
];
const MODELOS_CLOUDFLARE = [
  "@cf/meta/llama-3.3-70b-instruct-fp8-fast",
  "@cf/meta/llama-3.1-8b-instruct",
];
const ROTAS_FOTO = [
  ["https://oai.endpoints.kepler.ai.cloud.ovh.net/v1/chat/completions", "Qwen3.8-27B"],
  ["https://oai.endpoints.kepler.ai.cloud.ovh.net/v1/chat/completions", "Qwen2.5-VL-72B-Instruct"],
];

// Adaptadores oficiais opcionais. Permanecem DESATIVADOS ate que
// o titular configure VIVI_OFICIAL_ATIVO=true e as credenciais como
// secrets do Worker. Isso evita consumo/cobranca sem autorizacao.
const OFICIAIS = {
  chatgpt: { env: "OPENAI_API_KEY", url: "https://api.openai.com/v1/chat/completions", model: "gpt-4o-mini", protocol: "openai" },
  gemini: { env: "GEMINI_API_KEY", url: "https://generativelanguage.googleapis.com/v1beta/openai/chat/completions", model: "gemini-3.8-flash", protocol: "openai" },
  claude: { env: "ANTHROPIC_API_KEY", url: "https://api.anthropic.com/v1/messages", model: "claude-3-5-haiku-latest", protocol: "anthropic" },
  deepseek: { env: "DEEPSEEK_API_KEY", url: "https://api.deepseek.com/chat/completions", model: "deepseek-chat", protocol: "openai" },
};
function statusOficiais(env) {
  const ativo = !!(env && env.VIVI_OFICIAL_ATIVO === "true");
  return Object.fromEntries(Object.entries(OFICIAIS).map(([nome, spec]) => {
    const configurada = !!(env && typeof env[spec.env] === "string" && env[spec.env].trim());
    return [nome, { oficial: true, credencial_configurada: configurada,
      habilitado: ativo && configurada,
      status: !configurada ? "aguardando_credencial" : (!ativo ? "desativado_por_seguranca" : "credencial_configurada_nao_validada") }];
  }));
}
function provedoresPara(corpo) {
  const texto = textoPedido(corpo).toLowerCase();
  if (/codigo|programa|bug|erro|corrig/.test(texto)) return ["deepseek", "claude"];
  if (/imagem|foto|documento/.test(texto)) return ["gemini", "chatgpt"];
  if (/plano|projeto|arquitetura/.test(texto)) return ["chatgpt", "claude"];
  return ["chatgpt"];
}
async function tentarOficial(env, nome, corpo) {
  const spec = OFICIAIS[nome];
  const key = env && env[spec.env];
  if (!key) throw new Error("credencial ausente");
  const mensagens = (corpo.messages || []).filter(m => m && ["system", "user", "assistant"].includes(m.role));
  let url = spec.url, headers = { "content-type": "application/json" }, body;
  if (spec.protocol === "anthropic") {
    const system = mensagens.filter(m => m.role === "system").map(m => String(m.content || "")).join("\n");
    const msgs = mensagens.filter(m => m.role !== "system");
    body = { model: spec.model, max_tokens: Math.min(corpo.max_tokens || 700, 2000), messages: msgs };
    if (system) body.system = system;
    headers["x-api-key"] = key;
    headers["anthropic-version"] = "2023-06-01";
  } else {
    body = { model: spec.model, messages: mensagens,
      max_tokens: Math.min(corpo.max_tokens || 400, 1200),
      temperature: corpo.temperature ?? 0.4 };
    headers.authorization = "Bearer " + key;
  }
  const ctrl = new AbortController();
  const timer = setTimeout(() => ctrl.abort(), 12000);
  try {
    const response = await fetch(url, { method: "POST", headers,
      body: JSON.stringify(body), signal: ctrl.signal });
    if (!response.ok) throw new Error("provedor " + response.status);
    const data = await response.json();
    let answer = "";
    if (spec.protocol === "anthropic") answer = (data.content || []).filter(x => x.type === "text").map(x => x.text || "").join("\n").trim();
    else answer = textoDaResposta(data);
    if (!answer) throw new Error("resposta vazia");
    return { choices: [{ message: { role: "assistant", content: answer } }],
      model: spec.model, servidor_vivi: true, provedor_oficial: nome, oficial: true };
  } finally { clearTimeout(timer); }
}

function json(obj, status = 200) {
  return new Response(JSON.stringify(obj), {
    status,
    headers: {
      "Content-Type": "application/json; charset=utf-8",
      "Cache-Control": "no-store",
      "Access-Control-Allow-Origin": "*",
      "Access-Control-Allow-Headers": "Content-Type, Authorization, X-Cliente",
      "Access-Control-Allow-Methods": "GET, POST, OPTIONS",
    },
  });
}

function textoDaResposta(dados) {
  const msg = dados && dados.choices && dados.choices[0] && dados.choices[0].message;
  if (!msg) return "";
  if (typeof msg.content === "string") return msg.content.trim();
  if (Array.isArray(msg.content))
    return msg.content.map((p) => (p && p.text) || "").join("").trim();
  return "";
}

async function tentarRota(url, modelo, corpo) {
  const ctrl = new AbortController();
  const timer = setTimeout(() => ctrl.abort(), corpo.__timeout || 8000);
  try {
    const r = await fetch(url, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ ...corpo, __timeout: undefined, __codigo: undefined, model: modelo }),
      signal: ctrl.signal,
    });
    if (!r.ok) throw new Error("erro " + r.status);
    const dados = await r.json();
    if (!textoDaResposta(dados)) throw new Error("vazio");
    dados.model = modelo;
    dados.servidor_vivi = true;
    return dados;
  } finally {
    clearTimeout(timer);
  }
}

function comTimeout(promessa, ms) {
  return Promise.race([promessa,
    new Promise((_, rejeita) => setTimeout(() => rejeita(new Error("tempo")), ms))]);
}

async function tentarCloudflareModelo(env, corpo, modelo) {
  if (!env || !env.AI) throw new Error("sem Workers AI");
  const msgs = corpo.messages.map((m) => ({
    role: m.role || "user",
    content: typeof m.content === "string" ? m.content
      : (Array.isArray(m.content)
          ? m.content.map((p) => (p && p.text) || "").join(" ") : ""),
  })).filter((m) => m.content);
  const r = await comTimeout(env.AI.run(modelo, {
    messages: msgs,
    max_tokens: Math.min(corpo.max_tokens || 240, corpo.__codigo ? 4000 : 700),
  }), 8000);
  const texto = String((r && (r.response || r.result)) || "").trim();
  if (!texto) throw new Error("vazio");
  return { choices: [{ message: { role: "assistant", content: texto } }],
           model: modelo, servidor_vivi: true, empresa: "Cloudflare" };
}

async function tentarCloudflare(env, corpo) {
  if (!env || !env.AI) throw new Error("sem Workers AI");
  const msgs = corpo.messages.map((m) => ({
    role: m.role || "user",
    content: typeof m.content === "string" ? m.content
      : (Array.isArray(m.content)
          ? m.content.map((p) => (p && p.text) || "").join(" ") : ""),
  })).filter((m) => m.content);
  let ultimo = "";
  for (const modelo of MODELOS_CLOUDFLARE) {
    try {
      const r = await env.AI.run(modelo, {
        messages: msgs,
        max_tokens: Math.min(corpo.max_tokens || 400, corpo.__codigo ? 4000 : 700),
      });
      const texto = String((r && (r.response || r.result)) || "").trim();
      if (!texto) throw new Error("vazio");
      return { choices: [{ message: { role: "assistant", content: texto } }],
               model: modelo, servidor_vivi: true, empresa: "Cloudflare" };
    } catch (e) { ultimo = String(e && e.message || e); }
  }
  throw new Error(ultimo || "cloudflare falhou");
}

function textoPedido(corpo) {
  return (corpo.messages || []).map((m) =>
    typeof m.content === "string" ? m.content
      : Array.isArray(m.content)
        ? m.content.map((p) => (p && p.text) || "").join(" ") : ""
  ).join("\n");
}
function ehMontagemCodigo(corpo) {
  const t = textoPedido(corpo).toLowerCase();
  return t.includes("linha_inicio") || t.includes("\"edits\"")
    || t.includes("procurar") && t.includes("substituir")
    || t.includes("montagem") || t.includes("trecho numerado")
    || /\b\d+\|/.test(t) && t.includes("arquivo");
}
function limparResposta92(corpo, dados) {
  // Sem resumo/aprovacao grudada, salvo se ele pediu.
  const pedido = textoPedido(corpo).toLowerCase();
  const msg = dados && dados.choices && dados.choices[0]
    && dados.choices[0].message;
  if (!msg || typeof msg.content !== "string") return dados;
  let txt = msg.content;
  if (!pedido.includes("resumo do dia")) {
    const i = txt.toLowerCase().indexOf("resumo do dia");
    if (i >= 0) txt = txt.slice(0, i).trim();
  }
  if (!ehMontagemCodigo(corpo))
    txt = txt.replace(/Aprovado,?\s+senhor\.?\s*Já pedi\.?/gi, " ")
      .replace(/\s+/g, " ").trim();
  if (txt) msg.content = txt;
  return dados;
}

// R12 — autenticação individual. Requer KV binding VIVI_DEVICES e
// secret VIVI_ENROLLMENT_CODE. Tokens aleatórios nunca ficam no código.
const TOKEN_TTL = 60 * 60 * 24 * 30;
async function sha256hex(value) {
  const bytes = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(value));
  return [...new Uint8Array(bytes)].map(x => x.toString(16).padStart(2, "0")).join("");
}
function tokenAleatorio() {
  const bytes = crypto.getRandomValues(new Uint8Array(32));
  return btoa(String.fromCharCode(...bytes)).replace(/\+/g, "-").replace(/\//g, "_").replace(/=+$/g, "");
}
function compararConstante(a, b) {
  const x = new TextEncoder().encode(String(a));
  const y = new TextEncoder().encode(String(b));
  let diff = x.length ^ y.length;
  for (let i = 0; i < Math.max(x.length, y.length); i++) diff |= (x[i % (x.length || 1)] || 0) ^ (y[i % (y.length || 1)] || 0);
  return diff === 0;
}
async function autenticar(request, env) {
  if (!env || !env.VIVI_DEVICES || typeof env.VIVI_DEVICES.get !== "function")
    return { ok: false, response: json({ erro: "autenticacao indisponivel: KV VIVI_DEVICES nao configurado" }, 503) };
  const header = request.headers.get("Authorization") || "";
  const match = /^Bearer ([A-Za-z0-9_-]{40,60})$/.exec(header);
  if (!match) return { ok: false, response: json({ erro: "autenticacao obrigatoria" }, 401) };
  const hash = await sha256hex(match[1]);
  const registro = await env.VIVI_DEVICES.get("token:" + hash);
  if (!registro) return { ok: false, response: json({ erro: "token invalido ou revogado" }, 401) };
  let dados;
  try { dados = JSON.parse(registro); } catch { return { ok: false, response: json({ erro: "credencial invalida" }, 401) }; }
  if (!dados || dados.ativo !== true || !dados.device_id || dados.status !== "active") return { ok: false, response: json({ erro: "dispositivo revogado ou enrolamento incompleto" }, 401) };
  return { ok: true, hash, device: dados };
}


// R17 — enrolamento em duas fases. A reserva expira se o Worker cair antes
// do commit; o código só fica definitivamente usado após o KV confirmar o token.
export class ViviEnrollmentGuard {
  constructor(ctx, env) { this.ctx = ctx; this.env = env; }
  async fetch(request) {
    const path = new URL(request.url).pathname;
    if (request.method !== "POST" || !["/prepare", "/commit", "/abort"].includes(path))
      return json({ erro: "nao encontrado" }, 404);
    let body;
    try { body = await request.json(); } catch { return json({ erro: "pedido invalido" }, 400); }
    const now = Date.now();
    if (path === "/prepare") {
      if (!/^[a-f0-9]{64}$/.test(body.code_hash || "") ||
          !/^[a-f0-9]{64}$/.test(body.expected_hash || "") ||
          !/^[a-f0-9]{64}$/.test(body.ip_hash || "") ||
          !/^[a-f0-9-]{36}$/i.test(body.reservation_id || ""))
        return json({ erro: "dados de controle invalidos" }, 400);
      const result = await this.ctx.storage.transaction(async tx => {
        const attemptKey = "attempt:" + body.ip_hash;
        const previous = await tx.get(attemptKey);
        const attempts = previous && previous.resetAt > now ? previous.count : 0;
        if (attempts >= 5) return { status: 429, erro: "muitas tentativas; aguarde 15 minutos" };
        await tx.put(attemptKey, { count: attempts + 1, resetAt: now + 900000 });
        if (body.code_hash !== body.expected_hash)
          return { status: 403, erro: "codigo de enrolamento incorreto" };
        const usedKey = "used:" + body.expected_hash;
        const used = await tx.get(usedKey);
        // O hash consumido permanece registrado sem expiração. Para novo
        // enrolamento administrativo, gere e configure um segredo novo.
        if (used)
          return { status: 409, erro: "codigo de enrolamento ja utilizado; gere um novo codigo" };
        const pendingKey = "pending:" + body.expected_hash;
        const pending = await tx.get(pendingKey);
        if (pending && pending.expiresAt > now)
          return { status: 409, erro: "enrolamento em andamento; tente novamente" };
        await tx.put(pendingKey, { reservationId: body.reservation_id, expiresAt: now + 300000 });
        return { status: 200, ok: true };
      });
      return json(result.status === 200 ? { ok: true } : { erro: result.erro }, result.status);
    }
    if (!/^[a-f0-9]{64}$/.test(body.expected_hash || "") ||
        !/^[a-f0-9-]{36}$/i.test(body.reservation_id || ""))
      return json({ erro: "dados de controle invalidos" }, 400);
    const result = await this.ctx.storage.transaction(async tx => {
      const pendingKey = "pending:" + body.expected_hash;
      const pending = await tx.get(pendingKey);
      if (!pending || pending.expiresAt <= now || pending.reservationId !== body.reservation_id)
        return { status: 409, erro: "reserva inexistente ou expirada" };
      if (path === "/commit") {
        await tx.put("used:" + body.expected_hash, { usedAt: now });
      }
      await tx.delete(pendingKey);
      return { status: 200, ok: true };
    });
    return json(result.status === 200 ? { ok: true } : { erro: result.erro }, result.status);
  }
}

export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    const cliente = (request.headers.get("X-Cliente") || "").toLowerCase();
    if (request.method === "OPTIONS") return json({ ok: true });
    // Enrolamento exige segredo de uso administrativo, enviado fora do APK.
    if (request.method === "POST" && url.pathname === "/v1/device/enroll") {
      if (!env || typeof env.VIVI_ENROLLMENT_CODE !== "string" || !env.VIVI_ENROLLMENT_CODE)
        return json({ erro: "enrolamento nao configurado" }, 503);
      if (!env.VIVI_DEVICES || typeof env.VIVI_DEVICES.put !== "function")
        return json({ erro: "KV VIVI_DEVICES nao configurado" }, 503);
      let entrada;
      try { entrada = await request.json(); } catch { return json({ erro: "pedido invalido" }, 400); }
      // O Durable Object serializa a validação/consumo do código numa
      // transação; KV sozinho não oferece compare-and-set contra corridas.
      if (!env.VIVI_ENROLLMENT_GUARD || typeof env.VIVI_ENROLLMENT_GUARD.idFromName !== "function")
        return json({ erro: "Durable Object VIVI_ENROLLMENT_GUARD nao configurado" }, 503);
      const guard = env.VIVI_ENROLLMENT_GUARD.get(env.VIVI_ENROLLMENT_GUARD.idFromName("global"));
      const ip = request.headers.get("CF-Connecting-IP") || "desconhecido";
      const expectedHash = await sha256hex(env.VIVI_ENROLLMENT_CODE);
      const reservationId = crypto.randomUUID();
      const controle = await guard.fetch("https://vivi-internal/prepare", {
        method: "POST", headers: { "content-type": "application/json" },
        body: JSON.stringify({
          code_hash: await sha256hex(String(entrada && entrada.code || "")),
          expected_hash: expectedHash, ip_hash: await sha256hex(ip), reservation_id: reservationId
        })
      });
      if (!controle.ok) return new Response(await controle.text(), {
        status: controle.status, headers: { "content-type": "application/json; charset=utf-8" }
      });
      const token = tokenAleatorio();
      const hash = await sha256hex(token);
      const deviceId = crypto.randomUUID();
      const tokenKey = "token:" + hash;
      const controleBody = JSON.stringify({ expected_hash: expectedHash, reservation_id: reservationId });
      const controleInit = { method: "POST", headers: { "content-type": "application/json" }, body: controleBody };
      // Primeiro grava como pendente. A autenticação rejeita esse estado, mesmo
      // se o commit falhar e o KV também não conseguir apagar a entrada.
      try {
        await env.VIVI_DEVICES.put(tokenKey, JSON.stringify({ device_id: deviceId, ativo: true, status: "pending", criado_em: new Date().toISOString() }), { expirationTtl: TOKEN_TTL });
      } catch {
        try { await guard.fetch("https://vivi-internal/abort", controleInit); } catch {}
        return json({ erro: "nao foi possivel armazenar a credencial; tente novamente" }, 503);
      }
      let confirmado;
      try { confirmado = await guard.fetch("https://vivi-internal/commit", controleInit); }
      catch { confirmado = null; }
      if (!confirmado || !confirmado.ok) {
        // A exclusão é apenas limpeza: segurança não depende dela, pois pending
        // nunca autentica. A reserva é liberada quando ainda existir.
        try { await env.VIVI_DEVICES.delete(tokenKey); } catch {}
        try { await guard.fetch("https://vivi-internal/abort", controleInit); } catch {}
        return json({ erro: "nao foi possivel confirmar o enrolamento; tente novamente" }, 503);
      }
      // Só ativa depois do commit definitivo. Se esta gravação falhar, o token
      // permanece pendente/inutilizável e não é entregue ao aplicativo.
      try {
        await env.VIVI_DEVICES.put(tokenKey, JSON.stringify({ device_id: deviceId, ativo: true, status: "active", criado_em: new Date().toISOString() }), { expirationTtl: TOKEN_TTL });
      } catch {
        try { await env.VIVI_DEVICES.delete(tokenKey); } catch {}
        return json({ erro: "enrolamento confirmado, mas a ativacao da credencial falhou; gere um novo codigo administrativo" }, 503);
      }
      return json({ ok: true, token, device_id: deviceId, expires_in: TOKEN_TTL });
    }
    // Todas as rotas de negócio e status exigem identidade válida.
    const protegido = (request.method === "POST" && url.pathname !== "/v1/device/enroll")
      || (request.method === "GET" && url.pathname === "/v1/central/status");
    let identidade = null;
    if (protegido) {
      identidade = await autenticar(request, env);
      if (!identidade.ok) return identidade.response;
    }
    if (request.method === "POST" && url.pathname === "/v1/device/revoke") {
      await env.VIVI_DEVICES.delete("token:" + identidade.hash);
      return json({ ok: true, revogado: true });
    }
    if (request.method === "GET" && url.pathname === "/v1/central/status") {
      return json({ ok: true, modo_oficial_ativo: !!(env && env.VIVI_OFICIAL_ATIVO === "true"),
        provedores: statusOficiais(env), aviso: "Credencial configurada nao significa autenticacao validada. Nenhuma chave e exibida." });
    }
    // Proxy Gemini central: chave Google permanece exclusivamente no Worker.
    if (request.method === "POST" && url.pathname.startsWith("/v1/central/gemini/")) {
      if (!env || env.VIVI_OFICIAL_ATIVO !== "true")
        return json({ erro: "modo oficial desativado por seguranca" }, 403);
      const key = env.GEMINI_API_KEY;
      if (typeof key !== "string" || !key.trim())
        return json({ erro: "credencial Gemini nao configurada" }, 503);
      const modelo = decodeURIComponent(url.pathname.slice("/v1/central/gemini/".length));
      if (!/^gemini-[a-z0-9.-]{2,100}$/.test(modelo))
        return json({ erro: "modelo Gemini invalido" }, 400);
      const tamanho = Number(request.headers.get("content-length") || 0);
      if (tamanho > 8 * 1024 * 1024)
        return json({ erro: "pedido acima de 8 MB" }, 413);
      let corpo;
      try { corpo = await request.json(); } catch { return json({ erro: "pedido invalido" }, 400); }
      if (!corpo || !Array.isArray(corpo.contents) || !corpo.contents.length)
        return json({ erro: "faltou contents" }, 400);
      const serializado = JSON.stringify(corpo);
      if (serializado.length > 8 * 1024 * 1024)
        return json({ erro: "pedido acima de 8 MB" }, 413);
      const ctrl = new AbortController();
      const timer = setTimeout(() => ctrl.abort(), 35000);
      try {
        const upstream = await fetch("https://generativelanguage.googleapis.com/v1beta/models/"
          + encodeURIComponent(modelo) + ":generateContent", {
            method: "POST",
            headers: { "Content-Type": "application/json", "x-goog-api-key": key },
            body: serializado,
            signal: ctrl.signal
          });
        const resposta = await upstream.text();
        return new Response(resposta, { status: upstream.status, headers: {
          "Content-Type": "application/json; charset=utf-8",
          "Cache-Control": "no-store",
          "Access-Control-Allow-Origin": "*",
          "Access-Control-Allow-Headers": "Content-Type, Authorization, X-Cliente",
          "Access-Control-Allow-Methods": "GET, POST, OPTIONS"
        }});
      } catch (erro) {
        return json({ erro: "falha de rede no provedor Gemini" }, 502);
      } finally { clearTimeout(timer); }
    }
    // TTS oficial centralizado: a chave OpenAI fica apenas como secret do Worker.
    if (request.method === "POST" && url.pathname === "/v1/central/audio/speech") {
      if (!env || env.VIVI_OFICIAL_ATIVO !== "true")
        return json({ erro: "modo oficial desativado por seguranca" }, 403);
      const key = env.OPENAI_API_KEY;
      if (typeof key !== "string" || !key.trim())
        return json({ erro: "credencial OpenAI nao configurada" }, 503);
      let entrada;
      try { entrada = await request.json(); } catch { return json({ erro: "pedido invalido" }, 400); }
      const input = String(entrada && entrada.input || "").trim();
      if (!input || input.length > 4000) return json({ erro: "texto ausente ou acima de 4000 caracteres" }, 400);
      const model = String(entrada.model || "tts-1");
      const voice = String(entrada.voice || "nova");
      if (!["tts-1", "tts-1-hd"].includes(model) || !["alloy", "ash", "ballad", "coral", "echo", "fable", "nova", "onyx", "sage", "shimmer"].includes(voice))
        return json({ erro: "modelo ou voz nao permitido" }, 400);
      const ctrl = new AbortController();
      const timer = setTimeout(() => ctrl.abort(), 25000);
      try {
        const upstream = await fetch("https://api.openai.com/v1/audio/speech", {
          method: "POST", headers: { "Authorization": "Bearer " + key, "Content-Type": "application/json" },
          body: JSON.stringify({ model, voice, input, response_format: "mp3" }), signal: ctrl.signal
        });
        if (!upstream.ok) return json({ erro: "falha no provedor de voz", status_provedor: upstream.status }, 502);
        return new Response(upstream.body, { status: 200, headers: {
          "Content-Type": "audio/mpeg", "Cache-Control": "no-store",
          "Access-Control-Allow-Origin": "*", "Access-Control-Allow-Headers": "Content-Type, Authorization, X-Cliente",
          "Access-Control-Allow-Methods": "GET, POST, OPTIONS"
        }});
      } catch (erro) { return json({ erro: "falha de rede no provedor de voz" }, 502); }
      finally { clearTimeout(timer); }
    }
    // Chamada oficial por provedor: o Android envia apenas o pedido;
    // as credenciais permanecem exclusivamente como secrets do Worker.
    if (request.method === "POST" && url.pathname === "/v1/central/provider") {
      if (!env || env.VIVI_OFICIAL_ATIVO !== "true")
        return json({ erro: "modo oficial desativado por seguranca" }, 403);
      let entrada;
      try { entrada = await request.json(); } catch { return json({ erro: "pedido invalido" }, 400); }
      const nome = String(entrada && entrada.provider || "").toLowerCase();
      if (!Object.prototype.hasOwnProperty.call(OFICIAIS, nome))
        return json({ erro: "provedor desconhecido" }, 400);
      const estado = statusOficiais(env)[nome];
      if (!estado.habilitado) return json({ erro: "credencial nao configurada" }, 503);
      const corpo = entrada && entrada.request;
      if (!corpo || !Array.isArray(corpo.messages) || !corpo.messages.length)
        return json({ erro: "faltou a conversa (messages)" }, 400);
      try { return json(await tentarOficial(env, nome, corpo)); }
      catch (erro) { return json({ erro: "falha no provedor oficial", detalhe: String(erro && erro.message || "erro") }, 502); }
    }
    if (request.method === "GET" && (url.pathname === "/" || url.pathname === "/saude")) {
      return json({
        ok: true,
        servidor: "vivi",
        acesso: ["vivi", "android"],
        cliente: cliente || "sem-identificacao",
        versao: "92.0",
        melhorias: ["rotas fortes em corrida", "resposta curta",
          "saudacao na hora", "codigo com contexto numerado e edicao por linhas",
          "sem resumo/aprovacao grudada"],
        rotas: ROTAS.length + MODELOS_CLOUDFLARE.length,
        empresas: EMPRESAS,
        aviso: "Servidor grátis da Vivi. Sem senha, sem código. Não guarda conversa.",
      });
    }
    if (request.method === "POST" && url.pathname === "/v1/chat/completions") {
      let corpo;
      try { corpo = await request.json(); } catch { return json({ erro: "pedido invalido" }, 400); }
      if (!corpo || !Array.isArray(corpo.messages) || corpo.messages.length === 0)
        return json({ erro: "faltou a conversa (messages)" }, 400);
      const temFoto = JSON.stringify(corpo.messages).includes("image_url");
      // 72.0: saudação/frase curta na hora, sem empresa.
      if (!temFoto) {
        const ultima = [...corpo.messages].reverse()
          .find((m) => m.role === "user");
        const txt = String((ultima && ultima.content) || "")
          .toLowerCase().normalize("NFD").replace(/[\u0300-\u036f]/g, "")
          .replace(/[^a-z0-9 ]/g, " ").replace(/\s+/g, " ").trim();
        const curtas = { "oi": "Oi, senhor. À disposição.",
          "ola": "Oi, senhor. À disposição.",
          "oi vivi": "Oi, senhor. À disposição.",
          "bom dia": "Bom dia, senhor. À disposição.",
          "boa tarde": "Boa tarde, senhor. À disposição.",
          "boa noite": "Boa noite, senhor. À disposição.",
          "vivi": "À disposição, senhor.",
          "obrigado": "Por nada, senhor.", "valeu": "Por nada, senhor.",
          "ok": "Certo, senhor.", "tudo bem": "Tudo bem, senhor. À disposição." };
        if (curtas[txt]) return json({
          choices: [{ message: { role: "assistant", content: curtas[txt] } }],
          model: "vivi-local", servidor_vivi: true, empresa: "local" });
      }
      // Chamada oficial so ocorre apos opt-in explicito no ambiente.
      // Sem opt-in, preserva o fluxo gratuito anterior sem consumir APIs pagas.
      if (env && env.VIVI_OFICIAL_ATIVO === "true") {
        const disponiveis = statusOficiais(env);
        const candidatos = provedoresPara(corpo).filter(nome => disponiveis[nome].habilitado);
        for (const nome of candidatos) {
          try { return json(await tentarOficial(env, nome, corpo)); }
          catch (_) { /* falha oficial nao e sucesso; tenta proximo ou fluxo gratuito */ }
        }
      }
      const rotas = temFoto ? ROTAS_FOTO : ROTAS;
      const codigo = !temFoto && ehMontagemCodigo(corpo);
      if (codigo) {
        corpo.__codigo = true;
        corpo.temperature = Math.min(corpo.temperature ?? 0.2, 0.2);
        corpo.max_tokens = Math.max(corpo.max_tokens || 0, 4000);
        corpo.messages = [...corpo.messages, { role: "system",
          content: "Montagem de codigo da Vivi: use o contexto numerado. "
            + "Responda SO o JSON de edicao pedido, sem explicacao: "
            + "prefira {\"edits\":[{\"arquivo\":\"...\",\"linha_inicio\":N,"
            + "\"linha_fim\":M,\"substituir\":\"...\","
            + "\"primeira_linha_esperada\":\"...\"}]} com linhas do "
            + "contexto numerado; ou procurar/substituir com trecho "
            + "exato e unico. Nada de resumo nem aprovacao." }];
      } else if (!temFoto) {
        // Resposta curta por padrao; ele pede mais se quiser.
        corpo.max_tokens = Math.min(corpo.max_tokens || 240, 400);
        corpo.temperature = corpo.temperature ?? 0.4;
      }
      let ultimoErro = "";
      // 92.0: fortes primeiro, tudo em corrida na primeira leva.
      const levas = temFoto
        ? [rotas.map(([e, m]) => () => tentarRota(e, m, { ...corpo, __timeout: 15000 }))]
        : codigo
        ? [
            [() => tentarCloudflareModelo(env, corpo, MODELOS_CLOUDFLARE[0]),
             ...rotas.slice(0, 4).map(([e, m]) => () => tentarRota(e, m, { ...corpo, __timeout: 25000 }))],
            [() => tentarCloudflareModelo(env, corpo, MODELOS_CLOUDFLARE[1]),
             ...rotas.slice(4).map(([e, m]) => () => tentarRota(e, m, { ...corpo, __timeout: 25000 }))],
          ]
        : [
            [() => tentarCloudflareModelo(env, corpo, MODELOS_CLOUDFLARE[0]),
             ...rotas.slice(0, 4).map(([e, m]) => () => tentarRota(e, m, corpo))],
            [() => tentarCloudflareModelo(env, corpo, MODELOS_CLOUDFLARE[1]),
             ...rotas.slice(4).map(([e, m]) => () => tentarRota(e, m, { ...corpo, __timeout: 10000 }))],
          ];
      for (const leva of levas) {
        try { return json(limparResposta92(corpo,
          await Promise.any(leva.map((f) => f())))); }
        catch (e) {
          ultimoErro = String((e && e.errors && e.errors[0] && e.errors[0].message)
            || (e && e.message) || e);
        }
      }
      return json({ erro: "servidores gratis nao responderam agora", detalhe: ultimoErro }, 502);
    }
    if (request.method === "POST" && url.pathname === "/editar-foto") {
      // Editor 1.6: edicao de foto com Workers AI (conta dele, cota
      // gratis). Modelos img2img em corrida; primeira foto vence.
      let corpo;
      try { corpo = await request.json(); } catch { return json({ erro: "pedido invalido" }, 400); }
      const pedido = String((corpo && corpo.prompt) || "").slice(0, 500);
      const b64 = String((corpo && corpo.image_b64) || "");
      if (!pedido || !b64 || b64.length > 4000000)
        return json({ erro: "faltou prompt ou foto" }, 400);
      const baixo = pedido.toLowerCase();
      if (/pelad|sem roupa|tirar a roupa|tira a roupa|nudez|roupa curta|mais curta|encurt|decote|sensual|sexy|biquini/.test(baixo))
        return json({ erro: "pedido recusado" }, 400);
      if (!env || !env.AI) return json({ erro: "sem Workers AI" }, 502);
      let bytes;
      try {
        const bin = atob(b64);
        bytes = new Uint8Array(bin.length);
        for (let i = 0; i < bin.length; i++) bytes[i] = bin.charCodeAt(i);
      } catch { return json({ erro: "foto invalida" }, 400); }
      const promptFinal = "Edit this photo as requested, keep the same person, face, pose "
        + "and clothing length and coverage, realistic, clear and sharp, no nudity. Request: " + pedido;
      const forca = Math.min(0.85, Math.max(0.25, Number(corpo.strength) || 0.55));
      const modelos = [
        "@cf/black-forest-labs/flux-2-klein-4b",
        "@cf/black-forest-labs/flux-2-klein-9b",
        "@cf/black-forest-labs/flux-2-dev",
      ];
      const tentativas = modelos.map((modelo) => (async () => {
        const form = new FormData();
        form.append("prompt", promptFinal);
        form.append("width", "768");
        form.append("height", "768");
        form.append("input_image_0",
          new Blob([bytes], { type: "image/jpeg" }), "foto.jpg");
        const formResp = new Response(form);
        const r = await comTimeout(env.AI.run(modelo, {
          multipart: {
            body: formResp.body,
            contentType: formResp.headers.get("content-type"),
          },
        }), 60000);
        const buf = r instanceof ReadableStream
          ? await new Response(r).arrayBuffer()
          : (r && r.image ? Uint8Array.from(atob(r.image), (c) => c.charCodeAt(0)).buffer : null);
        if (!buf || buf.byteLength < 5000) throw new Error(modelo + " sem foto");
        return { modelo, buf };
      })());
      try {
        const { modelo, buf } = await Promise.any(tentativas);
        return new Response(buf, { headers: {
          "Content-Type": "image/png",
          "Access-Control-Allow-Origin": "*",
          "X-Modelo": modelo,
        } });
      } catch (e) {
        const detalhe = String((e && e.errors && e.errors.map((x) => String(x && x.message || x)).join(" | "))
          || (e && e.message) || e).slice(0, 600);
        return json({ erro: "IA de foto nao respondeu agora", detalhe }, 502);
      }
    }
    return json({ erro: "rota nao encontrada", rotas: ["/", "/saude", "/v1/central/status", "/v1/chat/completions", "/editar-foto"] }, 404);
  },
};
