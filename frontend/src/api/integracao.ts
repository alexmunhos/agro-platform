import { http } from './http'
import type { Lote, LoteResumo, Mensagem, StatusMensagem } from './types'

export const integracaoApi = {
  enviarLote: (lote: unknown) => http.post<Lote>('/api/integracao/lotes', lote),
  listarLotes: () => http.get<LoteResumo[]>('/api/integracao/lotes'),
  buscarLote: (id: number) => http.get<Lote>(`/api/integracao/lotes/${id}`),
  reprocessarLote: (id: number) => http.post<Lote>(`/api/integracao/lotes/${id}/reprocessar`),
  listarMensagens: (status: StatusMensagem) => http.get<Mensagem[]>(`/api/integracao/mensagens?status=${status}`),
  reprocessarMensagem: (id: number, payloadCorrigido?: unknown) =>
    http.post<Mensagem>(`/api/integracao/mensagens/${id}/reprocessar`, payloadCorrigido),
}
