// Textos de exibição dos enums do backend. Use estes em vez de repetir strings nas views.
export const FORMATO = {
  SET_UNICO: 'Set único',
  MELHOR_DE_3: 'Melhor de 3',
  MELHOR_DE_5: 'Melhor de 5',
}

export const STATUS_EVENTO = {
  ABERTO: 'Aberto',
  ENCERRADO: 'Encerrado',
  CANCELADO: 'Cancelado',
}

export const TIPO_EVENTO = {
  TREINO: 'Treino',
  PARTIDA: 'Partida',
}

export function dataHora(iso) {
  if (!iso) return ''
  const [data, hora] = iso.split('T')
  const [a, m, d] = data.split('-')
  return `${d}/${m}/${a} ${hora.slice(0, 5)}`
}

// TR.01: data sem hora (ex.: dataNascimento "2004-05-10" → "10/05/2004")
export function data(iso) {
  if (!iso) return ''
  const [a, m, d] = iso.split('-')
  return `${d}/${m}/${a}`
}

export const POSICAO = {
  LEVANTADOR: 'Levantador',
  OPOSTO: 'Oposto',
  PONTEIRO: 'Ponteiro',
  CENTRAL: 'Central',
  LIBERO: 'Líbero',
}

export const FUNDAMENTO = {
  DEFESA: 'Defesa',
  PASSE: 'Passe',
  SAQUE: 'Saque',
  ATAQUE: 'Ataque',
  BLOQUEIO: 'Bloqueio',
  LEVANTAMENTO: 'Levantamento',
}
// TR.09: nomes de exibição das classificações de Fundamento.getClassificacoes()
export const CLASSIFICACAO = {
  Def: 'Defesa certa',
  Err_def: 'Erro de defesa',
  A: 'Passe A',
  B: 'Passe B',
  C: 'Passe C',
  D: 'Passe D',
  Flu: 'Flutuante',
  ACE: 'Ace',
  Via: 'Viagem',
  Cima: 'Por cima',
  Fora: 'Fora',
  Dentro: 'Dentro',
  Convertido: 'Convertido',
  Errado: 'Errado',
  Pipe: 'Pipe',
  Ponta: 'Ponta',
  Centro: 'Centro',
  Oposto: 'Oposto',
  Errou: 'Errou',
}

export const PERFIL = {
  ADMINISTRADOR: 'Administrador',
  TREINADOR: 'Treinador',
  JOGADOR: 'Jogador',
  AUXILIAR_TECNICO: 'Auxiliar técnico',
}

// Quantos sets o formato pode ter e quantos é preciso vencer (igual a FormatoDisputa no backend).
export const SETS_MAXIMOS = { SET_UNICO: 1, MELHOR_DE_3: 3, MELHOR_DE_5: 5 }
export const SETS_PARA_VENCER = { SET_UNICO: 1, MELHOR_DE_3: 2, MELHOR_DE_5: 3 }

const MESES = ['jan', 'fev', 'mar', 'abr', 'mai', 'jun', 'jul', 'ago', 'set', 'out', 'nov', 'dez']

// Partes da data para o selo de data dos cartões: { dia: '06', mes: 'dez' }.
export function diaEMes(iso) {
  if (!iso) return { dia: '', mes: '' }
  const [, m, d] = iso.split('T')[0].split('-')
  return { dia: d, mes: MESES[Number(m) - 1] }
}

export function dataSimples(iso) {
  return iso.slice(0, 10).split('-').reverse().join('/')
}
