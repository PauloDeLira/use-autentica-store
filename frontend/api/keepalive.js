// Mantem o backend do Render acordado e, quando o despertar dele falha,
// dispara um deploy. O estado `hibernate-wake-error` nao se recupera sozinho:
// sem isso a loja fica fora do ar ate alguem abrir o painel e clicar em deploy.
//
// Chamado pelo cron-job.org no lugar de bater direto no backend. O fetch daqui
// ja conta como trafego de entrada para o Render, entao continua aquecendo.

const HEALTH_URL = 'https://use-autentica-store.onrender.com/api/health';
const TIMEOUT_MS = 5000;
const COOLDOWN_MS = 20 * 60 * 1000;

// shortcut: cooldown em memoria so vale enquanto a instancia serverless esta
// quente, entao dois disparos seguidos sao possiveis se o Vercel criar outra.
// Trocar por armazenamento externo se na pratica acontecer deploy em duplicata.
let ultimoDeploy = 0;

export default async function handler(_req, res) {
  // Exposto em toda resposta (so o booleano, nunca a URL) para dar como
  // conferir a configuracao a qualquer momento, em vez de descobrir que ela
  // esta errada justamente na madrugada em que o deploy precisava disparar.
  const hookConfigurado = Boolean(process.env.RENDER_DEPLOY_HOOK);

  const controller = new AbortController();
  // Curto de proposito. Um despertar normal do Render demora 50s ou mais e
  // deixa a requisicao pendurada — isso nao e falha. Ja o hibernate-wake-error
  // responde 503 em menos de um segundo. O timeout e o que separa os dois.
  const timer = setTimeout(() => controller.abort(), TIMEOUT_MS);

  let status;
  let routing;
  try {
    const resposta = await fetch(HEALTH_URL, { signal: controller.signal });
    status = resposta.status;
    routing = resposta.headers.get('x-render-routing');
  } catch {
    return res.status(200).json({ acao: 'nenhuma', motivo: 'acordando', hookConfigurado });
  } finally {
    clearTimeout(timer);
  }

  if (routing !== 'hibernate-wake-error') {
    return res.status(200).json({ acao: 'nenhuma', status, routing, hookConfigurado });
  }

  const desdeUltimo = Date.now() - ultimoDeploy;
  if (desdeUltimo < COOLDOWN_MS) {
    return res.status(200).json({ acao: 'nenhuma', motivo: 'deploy recente' });
  }

  const hook = process.env.RENDER_DEPLOY_HOOK;
  if (!hook) {
    return res.status(500).json({ erro: 'RENDER_DEPLOY_HOOK nao configurada' });
  }

  const disparo = await fetch(hook, { method: 'POST' });
  if (disparo.ok) {
    ultimoDeploy = Date.now();
  }
  return res.status(200).json({ acao: 'deploy disparado', http: disparo.status });
}
