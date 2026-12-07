// Mensagem exibida no topo das telas.
// Uso: <Mensagem mensagem={{ tipo: 'erro' | 'sucesso' | 'aviso' | 'info', texto, titulo? }} />
// O título é opcional; sem ele, mostra só o texto.
const ICONES = {
  erro: <><circle cx="12" cy="12" r="9" /><path d="M12 7.5v5.5M12 16.5v.01" /></>,
  sucesso: <><circle cx="12" cy="12" r="9" /><path d="m8 12.5 2.8 2.8L16.5 9.5" /></>,
  aviso: <><path d="M12 3.5 2.8 19.5h18.4z" /><path d="M12 10v4M12 17v.01" /></>,
  info: <><circle cx="12" cy="12" r="9" /><path d="M12 11v5.5M12 7.5v.01" /></>,
}

export default function Mensagem({ mensagem }) {
  if (!mensagem) return null
  const tipo = ICONES[mensagem.tipo] ? mensagem.tipo : 'info'
  return (
    <div className={`mensagem mensagem-${tipo}`} role={tipo === 'erro' ? 'alert' : 'status'}>
      <svg className="mensagem-icone" viewBox="0 0 24 24" aria-hidden="true">{ICONES[tipo]}</svg>
      <div>
        {mensagem.titulo && <strong className="mensagem-titulo">{mensagem.titulo}</strong>}
        <span>{mensagem.texto}</span>
      </div>
    </div>
  )
}
