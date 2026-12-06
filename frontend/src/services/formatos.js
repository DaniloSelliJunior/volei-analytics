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
