import { obterUsuarioId } from './usuarioLogado'

// Único ponto de acesso ao backend. Toda view usa estas funções, nunca fetch direto.
async function requisicao(metodo, caminho, corpo) {
  const headers = { 'Content-Type': 'application/json' }
  const usuarioId = obterUsuarioId()
  if (usuarioId) headers['X-Usuario-Id'] = usuarioId

  let resposta
  try {
    resposta = await fetch(`/api${caminho}`, {
      method: metodo,
      headers,
      body: corpo === undefined ? undefined : JSON.stringify(corpo),
    })
  } catch {
    // RNF-10: falha de conexão vira mensagem amigável
    throw new Error('Sem conexão com o servidor. Verifique se o backend está rodando.')
  }

  const texto = await resposta.text()
  const dados = texto ? JSON.parse(texto) : null
  if (!resposta.ok) {
    throw new Error(dados?.erro ?? `Erro ${resposta.status}`)
  }
  return dados
}

export const api = {
  get: (caminho) => requisicao('GET', caminho),
  post: (caminho, corpo) => requisicao('POST', caminho, corpo),
  put: (caminho, corpo) => requisicao('PUT', caminho, corpo),
  patch: (caminho, corpo) => requisicao('PATCH', caminho, corpo),
  delete: (caminho) => requisicao('DELETE', caminho),
}
