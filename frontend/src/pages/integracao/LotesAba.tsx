import { Fragment, useEffect, useState } from 'react'
import { ApiError } from '../../api/http'
import { integracaoApi } from '../../api/integracao'
import type { Lote, LoteResumo } from '../../api/types'
import Alerta from '../../components/Alerta'
import { formatarDataHora } from '../../utils/formato'
import StatusEtiqueta from './StatusEtiqueta'

export default function LotesAba() {
  const [lotes, setLotes] = useState<LoteResumo[]>([])
  const [loteAberto, setLoteAberto] = useState<Lote | null>(null)
  const [erro, setErro] = useState<string | null>(null)

  useEffect(() => {
    carregar()
    const intervalo = setInterval(carregar, 3000)
    return () => clearInterval(intervalo)
  }, [loteAberto?.id])

  async function carregar() {
    setLotes(await integracaoApi.listarLotes())
    if (loteAberto) {
      setLoteAberto(await integracaoApi.buscarLote(loteAberto.id))
    }
  }

  async function alternarLote(id: number) {
    setLoteAberto(loteAberto?.id === id ? null : await integracaoApi.buscarLote(id))
  }

  async function reprocessar(id: number) {
    try {
      await integracaoApi.reprocessarLote(id)
      await carregar()
    } catch (e) {
      setErro((e as ApiError).message)
    }
  }

  return (
    <>
      <Alerta mensagem={erro} />
      <table>
        <thead>
          <tr>
            <th>Lote</th>
            <th>Origem</th>
            <th>Tipo</th>
            <th>Recebido em</th>
            <th className="numero">Total</th>
            <th className="numero">Pendentes</th>
            <th className="numero">Processadas</th>
            <th className="numero">DLQ</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          {lotes.map((lote) => (
            <Fragment key={lote.id}>
              <tr>
                <td>#{lote.id}</td>
                <td>{lote.sistemaOrigem}</td>
                <td>{lote.tipoEntidade}</td>
                <td>{formatarDataHora(lote.recebidoEm)}</td>
                <td className="numero">{lote.total}</td>
                <td className="numero">{lote.pendentes}</td>
                <td className="numero">{lote.processadas}</td>
                <td className="numero">{lote.dlq}</td>
                <td className="acoes-linha">
                  <button className="link" onClick={() => alternarLote(lote.id)}>
                    {loteAberto?.id === lote.id ? 'Fechar' : 'Mensagens'}
                  </button>
                  {lote.dlq > 0 && (
                    <button className="link" onClick={() => reprocessar(lote.id)}>
                      Reprocessar falhas
                    </button>
                  )}
                </td>
              </tr>
              {loteAberto?.id === lote.id && (
                <tr>
                  <td colSpan={9} style={{ background: '#faf9f6' }}>
                    <MensagensDoLote lote={loteAberto} />
                  </td>
                </tr>
              )}
            </Fragment>
          ))}
          {lotes.length === 0 && (
            <tr>
              <td colSpan={9} className="vazio">
                Nenhum lote recebido ainda.
              </td>
            </tr>
          )}
        </tbody>
      </table>
    </>
  )
}

function MensagensDoLote({ lote }: { lote: Lote }) {
  return (
    <table>
      <thead>
        <tr>
          <th>Mensagem</th>
          <th>ID externo</th>
          <th>Status</th>
          <th>Resultado</th>
          <th className="numero">Tentativas</th>
          <th>Próxima tentativa</th>
          <th>Último erro</th>
        </tr>
      </thead>
      <tbody>
        {lote.mensagens.map((mensagem) => (
          <tr key={mensagem.id}>
            <td>#{mensagem.id}</td>
            <td>{mensagem.externalId ?? <span className="suave">sem id</span>}</td>
            <td>
              <StatusEtiqueta status={mensagem.status} />
            </td>
            <td>{mensagem.resultado ?? '-'}</td>
            <td className="numero">{mensagem.tentativas}</td>
            <td>{mensagem.status === 'PENDENTE' ? formatarDataHora(mensagem.proximaTentativa) : '-'}</td>
            <td>{mensagem.ultimoErro ?? '-'}</td>
          </tr>
        ))}
      </tbody>
    </table>
  )
}
