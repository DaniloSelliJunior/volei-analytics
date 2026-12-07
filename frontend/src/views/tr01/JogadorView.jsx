import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import Mensagem from '../../components/Mensagem'
import { api } from '../../services/api'
import { dataSimples, POSICAO } from '../../services/formatos'
import './JogadorView.css'

const TAMANHOS_CAMISA = ['PP', 'P', 'M', 'G', 'GG', 'XG']

const FORMULARIO_VAZIO = {
  nome: '',
  apelido: '',
  posicao: '',
  posicoesSecundarias: [],
  numeroCamisa: '',
  email: '',
  senha: '',
  tamanhoCamisa: '',
  dataNascimento: '',
  descricao: '',
}

/**
 * TR.01 - Gerenciar o cadastro dos jogadores da Instituição (dono: Enzo).
 * «view» JogadorView do diagrama de classes de projeto: carregarElenco, submeterCadastro,
 * clicarExcluir, clicarDesativar, exibirSucesso e exibirErro.
 */
export default function JogadorView() {
  const [elenco, setElenco] = useState(null)
  const [formulario, setFormulario] = useState(FORMULARIO_VAZIO)
  const [mensagem, setMensagem] = useState(null)
  const [bloqueado, setBloqueado] = useState(null) // jogador cuja exclusão foi bloqueada (RN-3)
  const [enviando, setEnviando] = useState(false)

  function exibirSucesso(texto) {
    setMensagem({ tipo: 'sucesso', texto })
  }

  function exibirErro(texto) {
    setMensagem({ tipo: 'erro', texto })
  }

  const carregarElenco = useCallback(async () => {
    setElenco(await api.get('/jogadores'))
  }, [])

  useEffect(() => {
    api.get('/jogadores')
      .then(setElenco)
      .catch((e) => exibirErro(e.message))
  }, [])

  function alterarCampo(campo, valor) {
    setFormulario((atual) => ({ ...atual, [campo]: valor }))
  }

  function alternarPosicaoSecundaria(posicao) {
    setFormulario((atual) => ({
      ...atual,
      posicoesSecundarias: atual.posicoesSecundarias.includes(posicao)
        ? atual.posicoesSecundarias.filter((p) => p !== posicao)
        : [...atual.posicoesSecundarias, posicao],
    }))
  }

  async function submeterCadastro(evento) {
    evento.preventDefault()
    setEnviando(true)
    setBloqueado(null)
    try {
      const novo = await api.post('/jogadores', {
        ...formulario,
        posicao: formulario.posicao || null,
        posicoesSecundarias: formulario.posicoesSecundarias.filter((p) => p !== formulario.posicao),
        numeroCamisa: formulario.numeroCamisa === '' ? null : Number(formulario.numeroCamisa),
        dataNascimento: formulario.dataNascimento || null,
      })
      setFormulario(FORMULARIO_VAZIO)
      await carregarElenco()
      exibirSucesso(`${novo.nome} cadastrado com a camisa ${novo.numeroCamisa}.`)
    } catch (e) {
      exibirErro(e.message)
    } finally {
      setEnviando(false)
    }
  }

  async function clicarExcluir(jogador) {
    if (!window.confirm(`Excluir ${jogador.nome} do elenco? Esta ação não pode ser desfeita.`)) return
    setEnviando(true)
    try {
      await api.delete(`/jogadores/${jogador.id}`)
      setBloqueado(null)
      await carregarElenco()
      exibirSucesso(`${jogador.nome} foi excluído do elenco.`)
    } catch (e) {
      exibirErro(e.message)
      setBloqueado(jogador) // RN-3: oferece a desativação no lugar da exclusão
    } finally {
      setEnviando(false)
    }
  }

  async function clicarDesativar(jogador) {
    setEnviando(true)
    try {
      await api.patch(`/jogadores/${jogador.id}/desativar`)
      setBloqueado(null)
      await carregarElenco()
      exibirSucesso(`${jogador.nome} foi desativado. A camisa ${jogador.numeroCamisa} ficou livre.`)
    } catch (e) {
      exibirErro(e.message)
    } finally {
      setEnviando(false)
    }
  }

  if (!elenco) {
    return (
      <section>
        <Mensagem mensagem={mensagem} />
        {!mensagem && <p>Carregando…</p>}
      </section>
    )
  }

  const ativos = elenco.jogadores.filter((j) => j.ativo).length

  return (
    <section className="elenco">
      <p><Link to="/">← Eventos</Link></p>
      <h1>Elenco – {elenco.instituicaoNome}</h1>
      <p className="elenco-info">{ativos} jogadores ativos · {elenco.jogadores.length - ativos} desativados</p>

      <Mensagem mensagem={mensagem} />
      {bloqueado && (
        <div className="elenco-bloqueio" role="group" aria-label="Exclusão bloqueada">
          <span>A exclusão de <strong>{bloqueado.nome}</strong> foi bloqueada. Deseja desativar o atleta?</span>
          <button type="button" onClick={() => clicarDesativar(bloqueado)} disabled={enviando}>Desativar atleta</button>
          <button type="button" className="botao-secundario" onClick={() => setBloqueado(null)}>Cancelar</button>
        </div>
      )}

      <div className="elenco-tabela">
        <table className="tabela">
          <thead>
            <tr>
              <th>Nº</th>
              <th>Nome</th>
              <th>Posições</th>
              <th>Camisa</th>
              <th>Nascimento</th>
              <th>E-mail</th>
              <th>Status</th>
              <th>Ações</th>
            </tr>
          </thead>
          <tbody>
            {elenco.jogadores.map((j) => (
              <tr key={j.id} className={j.ativo ? '' : 'elenco-inativo'}>
                <td className="elenco-numero">{j.numeroCamisa}</td>
                <td>
                  {j.nome}
                  {j.apelido && <small className="elenco-apelido">“{j.apelido}”</small>}
                  {j.descricao && <small className="elenco-descricao">{j.descricao}</small>}
                </td>
                <td>
                  <strong>{POSICAO[j.posicao]}</strong>
                  {j.posicoesSecundarias.length > 0 && `, ${j.posicoesSecundarias.map((p) => POSICAO[p]).join(', ')}`}
                </td>
                <td>{j.tamanhoCamisa ?? '—'}</td>
                <td>{j.dataNascimento ? dataSimples(j.dataNascimento) : '—'}</td>
                <td>{j.email ?? '—'}</td>
                <td>
                  <span className={`etiqueta ${j.ativo ? 'etiqueta-aberto' : 'etiqueta-encerrado'}`}>
                    {j.ativo ? 'Ativo' : 'Desativado'}
                  </span>
                </td>
                <td className="elenco-acoes">
                  {j.ativo && (
                    <button type="button" className="botao-secundario" onClick={() => clicarDesativar(j)} disabled={enviando}>
                      Desativar
                    </button>
                  )}
                  <button type="button" className="botao-excluir" onClick={() => clicarExcluir(j)} disabled={enviando}>
                    Excluir
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <form className="form-jogador" onSubmit={submeterCadastro} noValidate>
        <h2>Adicionar jogador</h2>
        <p className="form-legenda">Campos com * são obrigatórios (TR.01 RN-1).</p>

        <label>Nome *
          <input value={formulario.nome} onChange={(e) => alterarCampo('nome', e.target.value)} />
        </label>
        <label>Apelido
          <input value={formulario.apelido} onChange={(e) => alterarCampo('apelido', e.target.value)} />
        </label>
        <label>Posição principal *
          <select value={formulario.posicao} onChange={(e) => alterarCampo('posicao', e.target.value)}>
            <option value="">Selecione…</option>
            {Object.entries(POSICAO).map(([valor, texto]) => <option key={valor} value={valor}>{texto}</option>)}
          </select>
        </label>
        <fieldset className="form-posicoes">
          <legend>Outras posições</legend>
          {Object.entries(POSICAO).filter(([valor]) => valor !== formulario.posicao).map(([valor, texto]) => (
            <label key={valor} className="form-check">
              <input type="checkbox" checked={formulario.posicoesSecundarias.includes(valor)}
                onChange={() => alternarPosicaoSecundaria(valor)} />
              {texto}
            </label>
          ))}
        </fieldset>
        <label>Número da camisa *
          <input type="number" min="0" value={formulario.numeroCamisa}
            onChange={(e) => alterarCampo('numeroCamisa', e.target.value)} />
        </label>
        <label>Tamanho da camisa *
          <select value={formulario.tamanhoCamisa} onChange={(e) => alterarCampo('tamanhoCamisa', e.target.value)}>
            <option value="">Selecione…</option>
            {TAMANHOS_CAMISA.map((t) => <option key={t} value={t}>{t}</option>)}
          </select>
        </label>
        <label>Data de nascimento *
          <input type="date" value={formulario.dataNascimento}
            onChange={(e) => alterarCampo('dataNascimento', e.target.value)} />
        </label>
        <label>E-mail *
          <input type="email" value={formulario.email} onChange={(e) => alterarCampo('email', e.target.value)} />
        </label>
        <label>Senha *
          <input type="password" value={formulario.senha} onChange={(e) => alterarCampo('senha', e.target.value)} />
        </label>
        <label className="form-largo">Descrição pessoal
          <textarea rows="2" maxLength={500} value={formulario.descricao}
            onChange={(e) => alterarCampo('descricao', e.target.value)} />
        </label>
        <div className="form-largo">
          <button type="submit" disabled={enviando}>Salvar jogador</button>
        </div>
      </form>
    </section>
  )
}
