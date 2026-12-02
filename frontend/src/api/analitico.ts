import { http } from './http'
import type { FiltroConsolidado, LaboratorioConsolidado } from './types'

export const analiticoApi = {
  consultar: (filtro: FiltroConsolidado) => {
    const params = new URLSearchParams()
    params.set('qtdMinimaProdutores', String(filtro.qtdMinimaProdutores))
    if (filtro.dataInicialInicio) params.set('dataInicialInicio', inicioDoDia(filtro.dataInicialInicio))
    if (filtro.dataInicialFim) params.set('dataInicialFim', fimDoDia(filtro.dataInicialFim))
    if (filtro.dataFinalInicio) params.set('dataFinalInicio', inicioDoDia(filtro.dataFinalInicio))
    if (filtro.dataFinalFim) params.set('dataFinalFim', fimDoDia(filtro.dataFinalFim))
    if (filtro.buscaTexto) params.set('buscaTexto', filtro.buscaTexto)
    return http.get<LaboratorioConsolidado[]>(`/api/analitico/laboratorios?${params}`)
  },
}

function inicioDoDia(data: string) {
  return new Date(`${data}T00:00:00`).toISOString()
}

function fimDoDia(data: string) {
  return new Date(`${data}T23:59:59`).toISOString()
}
