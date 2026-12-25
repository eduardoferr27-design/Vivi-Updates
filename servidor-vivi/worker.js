// Servidor da Vivi (grátis, Cloudflare Workers).
// Acesso para a Vivi e para a Android: mesmo endereço, sem chave.
// A Vivi manda o cabeçalho X-Cliente: vivi; a Android, X-Cliente: android.
// Rotas:
//   GET  /                      -> estado do servidor
//   POST /v1/chat/completions  -> conversa (formato OpenAI)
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
const ROTAS = [
  ["https://oai.endpoints.kepler.ai.cloud.ovh.net/v1/chat/completions", "gpt-oss-20b"],
  ["https://oai.endpoints.kepler.ai.cloud.ovh.net/v1/chat/completions", "Mistral-Small-3.2-24B-Instruct-2506"],
  ["https://ai-gateway.kilo.ai/api/v1/chat/completions", "kilo-auto/free"],
  ["https://text.pollinations.ai/openai", "openai"],
  ["https://api.llm7.io/v1/chat/completions", "default"],
  ["https://oai.endpoints.kepler.ai.cloud.ovh.net/v1/chat/completions", "Qwen3.8-27B"],
  ["https://oai.endpoints.kepler.ai.cloud.ovh.net/v1/chat/completions", "gpt-oss-120b"],
  ["https://oai.endpoints.kepler.ai.cloud.ovh.net/v1/chat/completions", "Meta-Llama-3_3-70B-Instruct"],
];
const MODELOS_CLOUDFLARE = [
  "@cf/meta/llama-3.1-8b-instruct",
  "@cf/meta/llama-3.3-70b-instruct-fp8-fast",
];
const ROTAS_FOTO = [
  ["https://oai.endpoints.kepler.ai.cloud.ovh.net/v1/chat/completions", "Qwen3.8-27B"],
  ["https://oai.endpoints.kepler.ai.cloud.ovh.net/v1/chat/completions", "Qwen2.5-VL-72B-Instruct"],
];

function json(obj, status = 200) {
  return new Response(JSON.stringify(obj), {
    status,
    headers: {
      "Content-Type": "application/json; charset=utf-8",
      "Access-Control-Allow-Origin": "*",
      "Access-Control-Allow-Headers": "Content-Type, X-Cliente",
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
      body: JSON.stringify({ ...corpo, __timeout: undefined, model: modelo }),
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
    max_tokens: Math.min(corpo.max_tokens || 240, 700),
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
        max_tokens: Math.min(corpo.max_tokens || 400, 700),
      });
      const texto = String((r && (r.response || r.result)) || "").trim();
      if (!texto) throw new Error("vazio");
      return { choices: [{ message: { role: "assistant", content: texto } }],
               model: modelo, servidor_vivi: true, empresa: "Cloudflare" };
    } catch (e) { ultimo = String(e && e.message || e); }
  }
  throw new Error(ultimo || "cloudflare falhou");
}

export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    const cliente = (request.headers.get("X-Cliente") || "").toLowerCase();
    if (request.method === "OPTIONS") return json({ ok: true });
    if (request.method === "GET" && (url.pathname === "/" || url.pathname === "/saude")) {
      return json({
        ok: true,
        servidor: "vivi",
        acesso: ["vivi", "android"],
        cliente: cliente || "sem-identificacao",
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
      const rotas = temFoto ? ROTAS_FOTO : ROTAS;
      let ultimoErro = "";
      // 72.0: levas em corrida — primeira resposta vence.
      const levas = temFoto
        ? [rotas.map(([e, m]) => () => tentarRota(e, m, { ...corpo, __timeout: 15000 }))]
        : [
            [() => tentarCloudflareModelo(env, corpo, MODELOS_CLOUDFLARE[0]),
             ...rotas.slice(0, 3).map(([e, m]) => () => tentarRota(e, m, corpo))],
            [() => tentarCloudflareModelo(env, corpo, MODELOS_CLOUDFLARE[1]),
             ...rotas.slice(3).map(([e, m]) => () => tentarRota(e, m, { ...corpo, __timeout: 10000 }))],
          ];
      for (const leva of levas) {
        try { return json(await Promise.any(leva.map((f) => f()))); }
        catch (e) {
          ultimoErro = String((e && e.errors && e.errors[0] && e.errors[0].message)
            || (e && e.message) || e);
        }
      }
      return json({ erro: "servidores gratis nao responderam agora", detalhe: ultimoErro }, 502);
    }
    return json({ erro: "rota nao encontrada", rotas: ["/", "/v1/chat/completions"] }, 404);
  },
};
