import type { StatusMensagem } from '../../api/types'

const textos: Record<StatusMensagem, string> = {
  PENDENTE: 'Pendente',
  PROCESSADO: 'Processado',
  DLQ: 'DLQ',
}

export default function StatusEtiqueta({ status }: { status: StatusMensagem }) {
  return <span className={`etiqueta ${status.toLowerCase()}`}>{textos[status]}</span>
}
