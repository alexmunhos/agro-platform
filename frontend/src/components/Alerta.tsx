interface Props {
  mensagem: string | null
  tipo?: 'erro' | 'sucesso'
}

export default function Alerta({ mensagem, tipo = 'erro' }: Props) {
  if (!mensagem) {
    return null
  }
  return <div className={`alerta alerta-${tipo}`}>{mensagem}</div>
}
