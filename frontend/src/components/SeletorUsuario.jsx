import { useEffect, useState } from 'react'
import { api } from '../services/api'
import { definirUsuarioId, obterUsuarioId } from '../services/usuarioLogado'
import { PERFIL } from '../services/formatos'

// "Entrar como": substitui o login no protótipo.
export default function SeletorUsuario() {
  const [usuarios, setUsuarios] = useState([])
  const [atual, setAtual] = useState(obterUsuarioId() ?? '')

  useEffect(() => {
    api.get('/usuarios').then(setUsuarios).catch(() => setUsuarios([]))
  }, [])

  function trocar(evento) {
    setAtual(evento.target.value)
    definirUsuarioId(evento.target.value)
    window.location.reload()
  }

  return (
    <label className="seletor-usuario">
      <span className="eyebrow">Entrar como</span>
      <select value={atual} onChange={trocar}>
        <option value="">Visitante</option>
        {usuarios.map((u) => (
          <option key={u.id} value={u.id}>
            {u.nome} ({PERFIL[u.perfil] ?? u.perfil})
          </option>
        ))}
      </select>
    </label>
  )
}
