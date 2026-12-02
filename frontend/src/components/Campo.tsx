import type { ReactNode } from 'react'

interface Props {
  label: string
  erro?: string
  children: ReactNode
}

export default function Campo({ label, erro, children }: Props) {
  return (
    <label className="campo">
      <span className="campo-label">{label}</span>
      {children}
      {erro && <span className="campo-erro">{erro}</span>}
    </label>
  )
}
