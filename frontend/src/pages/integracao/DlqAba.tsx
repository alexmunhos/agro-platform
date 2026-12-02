import { useEffect, useState } from 'react'
import { ApiError } from '../../api/http'
import { integracaoApi } from '../../api/integracao'
import type { Mensagem } from '../../api/types'
import Alerta from '../../components/Alerta'
import { formatarDataHora } from '../../utils/formato'

export default function DlqAba() {
  const [mensagens, setMensagens] = useState<Mensagem[]>([])
  const [editando, setEditando] = useState<Mensagem | null>(null)
  const [payloadEditado, setPayloadEditado] = useState('')
  const [erro, setErro] = useState<string | null>(null)
  const [sucesso, setSucesso] = useState<string | null>(null)

  useEffect(() => {
    carregar()
    const intervalo = setInterval(carregar, 3000)
    return () => clearInterval(intervalo)
  }, [])

  async function carregar() {
    setMensagens(await integracaoApi.listarMensagens('DLQ'))
  }

  function abrirEdicao(mensagem: Mensagem) {
    setEditando(mensagem)
    setPayloadEditado(JSON.stringify(JSON.parse(mensagem.payload), null, 2))
    setErro(null)
  }

  async function reprocessar(mensagem: Mensagem, payloadCorrigido?: string) {
    setErro(null)
    try {
      const corpo = payloadCorrigido ? JSON.parse(payloadCorrigido) : undefined
      await integracaoApi.reprocessarMensagem(mensagem.id, corpo)
      setEditando(null)
      setSucesso(`Mensagem #${mensagem.id} voltou para a fila.`)
      await carregar()
    } catch (e) {
      setErro(e instanceof SyntaxError ? 'JSON inválido.' : (e as ApiError).message)
    }
  }

  return (
    <>
      <Alerta mensagem={erro} />
      <Alerta mensagem={sucesso} tipo="sucesso" />

      {editando && (
        <div className="painel">
          <h2>Corrigir payload da mensagem #{editando.id}</h2>
          <p className="suave">Erro: {editando.ultimoErro}</p>
          <textarea
            className="codigo"
            rows={16}
            style={{ width: '100%' }}
            value={payloadEditado}
            onChange={(e) => setPayloadEditado(e.target.value)}
          />
          <div className="acoes">
            <button onClick={() => reprocessar(editando, payloadEditado)}>Salvar e reprocessar</button>
            <button className="secundario" onClick={() => setEditando(null)}>
              Cancelar
            </button>
          </div>
        </div>
      )}

      <table>
        <thead>
          <tr>
            <th>Mensagem</th>
            <th>Lote</th>
            <th>ID externo</th>
            <th className="numero">Tentativas</th>
            <th>Falhou em</th>
            <th>Erro</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          {mensagens.map((mensagem) => (
            <tr key={mensagem.id}>
              <td>#{mensagem.id}</td>
              <td>#{mensagem.loteId}</td>
              <td>{mensagem.externalId ?? <span className="suave">sem id</span>}</td>
              <td className="numero">{mensagem.tentativas}</td>
              <td>{formatarDataHora(mensagem.processadoEm)}</td>
              <td>{mensagem.ultimoErro}</td>
              <td className="acoes-linha">
                <button className="link" onClick={() => reprocessar(mensagem)}>
                  Reprocessar
                </button>
                <button className="link" onClick={() => abrirEdicao(mensagem)}>
                  Corrigir
                </button>
              </td>
            </tr>
          ))}
          {mensagens.length === 0 && (
            <tr>
              <td colSpan={7} className="vazio">
                Nenhuma mensagem na DLQ.
              </td>
            </tr>
          )}
        </tbody>
      </table>
    </>
  )
}
