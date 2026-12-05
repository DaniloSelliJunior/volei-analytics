// Mensagem de erro ou sucesso exibida no topo das telas.
export default function Mensagem({ mensagem }) {
  if (!mensagem) return null
  return (
    <p className={`mensagem mensagem-${mensagem.tipo}`} role={mensagem.tipo === 'erro' ? 'alert' : 'status'}>
      {mensagem.texto}
    </p>
  )
}
