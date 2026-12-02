import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { produtoresApi } from '../../api/cadastro'
import { ApiError } from '../../api/http'
import type { Produtor } from '../../api/types'
import Alerta from '../../components/Alerta'
import { formatarData, formatarMoeda, formatarNumero } from '../../utils/formato'

export default function ProdutoresPage() {
  const navigate = useNavigate()
  const [produtores, setProdutores] = useState<Produtor[]>([])
  const [erro, setErro] = useState<string | null>(null)

  useEffect(() => {
    carregar()
  }, [])

  async function carregar() {
    setProdutores(await produtoresApi.listar())
  }

  async function excluir(produtor: Produtor) {
    if (!confirm(`Excluir o produtor "${produtor.nome}"? As propriedades serão desvinculadas.`)) {
      return
    }
    try {
      await produtoresApi.excluir(produtor.id)
      await carregar()
    } catch (e) {
      setErro((e as ApiError).message)
    }
  }

  return (
    <>
      <header className="pagina-cabecalho">
        <div>
          <h1>Produtores</h1>
          <p>{produtores.length} produtor(es) cadastrado(s)</p>
        </div>
        <Link to="/produtores/novo" className="botao">
          Novo produtor
        </Link>
      </header>

      <Alerta mensagem={erro} />

      <table>
        <thead>
          <tr>
            <th>Nome</th>
            <th>CPF / CNPJ</th>
            <th>Laboratório</th>
            <th>Propriedades</th>
            <th>Período</th>
            <th className="numero">Produção</th>
            <th className="numero">Comissão</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          {produtores.map((produtor) => (
            <tr key={produtor.id}>
              <td>{produtor.nome}</td>
              <td>{produtor.inscricaoFiscal}</td>
              <td>{produtor.laboratorio.nome}</td>
              <td>
                {produtor.propriedades.length === 0 && <span className="suave">nenhuma</span>}
                {produtor.propriedades.map((p) => (
                  <div key={p.id}>{p.nome}</div>
                ))}
              </td>
              <td>
                {formatarData(produtor.dataInicial)} a {formatarData(produtor.dataFinal)}
              </td>
              <td className="numero">{formatarMoeda(produtor.valorProducao)}</td>
              <td className="numero">{formatarNumero(produtor.percentualComissao)}%</td>
              <td className="acoes-linha">
                <button className="link" onClick={() => navigate(`/produtores/${produtor.id}`)}>
                  Editar
                </button>
                <button className="link perigo" onClick={() => excluir(produtor)}>
                  Excluir
                </button>
              </td>
            </tr>
          ))}
          {produtores.length === 0 && (
            <tr>
              <td colSpan={8} className="vazio">
                Nenhum produtor cadastrado.
              </td>
            </tr>
          )}
        </tbody>
      </table>
    </>
  )
}
