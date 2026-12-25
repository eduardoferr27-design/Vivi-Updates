// Servidor da Vivi (grátis, Cloudflare Workers).
// Acesso para a Vivi e para a Android: mesmo endereço, sem chave.
// A Vivi manda o cabeçalho X-Cliente: vivi; a Android, X-Cliente: android.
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
    return json({ erro: "rota nao encontrada", rotas: ["/", "/v1/chat/completions"] }, 404);
  },
};
