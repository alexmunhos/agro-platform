const moeda = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' })
const numero = new Intl.NumberFormat('pt-BR', { maximumFractionDigits: 2 })

export function formatarMoeda(valor: number | null | undefined) {
  return valor == null ? '-' : moeda.format(valor)
}

export function formatarNumero(valor: number | null | undefined) {
  return valor == null ? '-' : numero.format(valor)
}

export function formatarDataHora(iso: string | null | undefined) {
  return iso ? new Date(iso).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' }) : '-'
}

export function formatarData(iso: string | null | undefined) {
  return iso ? new Date(iso).toLocaleDateString('pt-BR') : '-'
}

export function isoParaInputLocal(iso: string) {
  const data = new Date(iso)
  const local = new Date(data.getTime() - data.getTimezoneOffset() * 60000)
  return local.toISOString().slice(0, 16)
}

export function inputLocalParaIso(valor: string) {
  return new Date(valor).toISOString()
}
