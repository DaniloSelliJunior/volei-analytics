// O protótipo não tem login real (ver AGENTS.md). O usuário escolhido em
// "Entrar como" fica no localStorage e vai em todo request no header X-Usuario-Id.
const CHAVE = 'voleiUsuarioId'

export function obterUsuarioId() {
  try {
    return localStorage.getItem(CHAVE)
  } catch {
    return null
  }
}

export function definirUsuarioId(id) {
  try {
    if (id) localStorage.setItem(CHAVE, String(id))
    else localStorage.removeItem(CHAVE)
  } catch {
    // localStorage indisponível: segue sem guardar
  }
}
