export interface Laboratorio {
  id: number
  nome: string
  inscricaoFiscal: string
  endereco: string
}

export interface LaboratorioForm {
  nome: string
  inscricaoFiscal: string
  endereco: string
}

export interface Propriedade {
  id: number
  nome: string
  inscricaoFiscal: string
  endereco: string
  areaHectares: number
  produtorId: number | null
}

export interface PropriedadeForm {
  nome: string
  inscricaoFiscal: string
  endereco: string
  areaHectares: number | null
}

export interface Produtor {
  id: number
  nome: string
  inscricaoFiscal: string
  endereco: string
  dataInicial: string
  dataFinal: string
  observacoes: string | null
  valorProducao: number
  percentualComissao: number
  laboratorio: Laboratorio
  propriedades: Propriedade[]
}

export interface ProdutorForm {
  nome: string
  inscricaoFiscal: string
  endereco: string
  dataInicial: string
  dataFinal: string
  observacoes: string
  valorProducao: number | null
  percentualComissao: number | null
  laboratorioId: number | null
  propriedadeIds: number[]
}

export interface LaboratorioConsolidado {
  id: number
  nome: string
  totalProdutores: number
  valorFinanceiroConsolidado: number
}

export interface FiltroConsolidado {
  dataInicialInicio: string
  dataInicialFim: string
  dataFinalInicio: string
  dataFinalFim: string
  buscaTexto: string
  qtdMinimaProdutores: number
}

export type TipoEntidade = 'PRODUTOR' | 'PROPRIEDADE' | 'LABORATORIO'
export type StatusMensagem = 'PENDENTE' | 'PROCESSADO' | 'DLQ'

export interface LoteResumo {
  id: number
  sistemaOrigem: string
  tipoEntidade: TipoEntidade
  recebidoEm: string
  total: number
  pendentes: number
  processadas: number
  dlq: number
}

export interface Mensagem {
  id: number
  loteId: number
  externalId: string | null
  status: StatusMensagem
  resultado: string | null
  tentativas: number
  ultimoErro: string | null
  proximaTentativa: string
  processadoEm: string | null
  payload: string
}

export interface Lote {
  id: number
  sistemaOrigem: string
  tipoEntidade: TipoEntidade
  recebidoEm: string
  mensagens: Mensagem[]
}
