import { useEffect, useState, type FormEvent } from 'react'
import { analiticoApi } from '../api/analitico'
import { ApiError } from '../api/http'
import type { FiltroConsolidado, LaboratorioConsolidado } from '../api/types'
import Alerta from '../components/Alerta'
import Campo from '../components/Campo'
import { formatarMoeda } from '../utils/formato'

const filtroInicial: FiltroConsolidado = {
  dataInicialInicio: '',
  dataInicialFim: '',
  dataFinalInicio: '',
  dataFinalFim: '',
  buscaTexto: '',
  qtdMinimaProdutores: 1,
}

export default function DashboardPage() {
  const [filtro, setFiltro] = useState<FiltroConsolidado>(filtroInicial)
  const [laboratorios, setLaboratorios] = useState<LaboratorioConsolidado[]>([])
  const [erro, setErro] = useState<string | null>(null)

  useEffect(() => {
    consultar(filtroInicial)
  }, [])

  async function consultar(filtroAtual: FiltroConsolidado) {
    setErro(null)
    try {
      setLaboratorios(await analiticoApi.consultar(filtroAtual))
    } catch (e) {
      setErro((e as ApiError).message)
    }
  }

  function aplicar(evento: FormEvent) {
    evento.preventDefault()
    consultar(filtro)
  }

  function limpar() {
    setFiltro(filtroInicial)
    consultar(filtroInicial)
  }

  const maiorTotal = Math.max(1, ...laboratorios.map((l) => l.totalProdutores))
  const totalProdutores = laboratorios.reduce((soma, l) => soma + l.totalProdutores, 0)
  const valorTotal = laboratorios.reduce((soma, l) => soma + l.valorFinanceiroConsolidado, 0)

  return (
    <>
      <header className="pagina-cabecalho">
        <div>
          <h1>Dashboard de laboratórios</h1>
          <p>Produtores vinculados e valor financeiro consolidado por laboratório.</p>
        </div>
      </header>

      <form className="painel" onSubmit={aplicar}>
        <div className="grade">
          <Campo label="Data inicial do produtor: de">
            <input
              type="date"
              value={filtro.dataInicialInicio}
              onChange={(e) => setFiltro({ ...filtro, dataInicialInicio: e.target.value })}
            />
          </Campo>
          <Campo label="Data inicial do produtor: até">
            <input
              type="date"
              value={filtro.dataInicialFim}
              onChange={(e) => setFiltro({ ...filtro, dataInicialFim: e.target.value })}
            />
          </Campo>
          <Campo label="Data final do produtor: de">
            <input
              type="date"
              value={filtro.dataFinalInicio}
              onChange={(e) => setFiltro({ ...filtro, dataFinalInicio: e.target.value })}
            />
          </Campo>
          <Campo label="Data final do produtor: até">
            <input
              type="date"
              value={filtro.dataFinalFim}
              onChange={(e) => setFiltro({ ...filtro, dataFinalFim: e.target.value })}
            />
          </Campo>
          <Campo label="Texto nas observações">
            <input
              value={filtro.buscaTexto}
              onChange={(e) => setFiltro({ ...filtro, buscaTexto: e.target.value })}
            />
          </Campo>
          <Campo label="Mínimo de produtores">
            <input
              type="number"
              min="0"
              required
              value={filtro.qtdMinimaProdutores}
              onChange={(e) => setFiltro({ ...filtro, qtdMinimaProdutores: Number(e.target.value) })}
            />
          </Campo>
        </div>
        <div className="acoes">
          <button type="submit">Consultar</button>
          <button type="button" className="secundario" onClick={limpar}>
            Limpar filtros
          </button>
          <span className="suave">
            Com filtro de data inicial, empates são ordenados pelo produtor mais antigo.
          </span>
        </div>
      </form>

      <Alerta mensagem={erro} />

      <table>
        <thead>
          <tr>
            <th>Laboratório</th>
            <th className="numero">Produtores</th>
            <th style={{ width: '30%' }}></th>
            <th className="numero">Valor consolidado</th>
          </tr>
        </thead>
        <tbody>
          {laboratorios.map((laboratorio) => (
            <tr key={laboratorio.id}>
              <td>
                {laboratorio.nome} <span className="suave">#{laboratorio.id}</span>
              </td>
              <td className="numero">{laboratorio.totalProdutores}</td>
              <td>
                <div className="barra" style={{ width: `${(laboratorio.totalProdutores / maiorTotal) * 100}%` }} />
              </td>
              <td className="numero">{formatarMoeda(laboratorio.valorFinanceiroConsolidado)}</td>
            </tr>
          ))}
          {laboratorios.length === 0 && (
            <tr>
              <td colSpan={4} className="vazio">
                Nenhum laboratório atende aos filtros.
              </td>
            </tr>
          )}
        </tbody>
        {laboratorios.length > 0 && (
          <tfoot>
            <tr>
              <th>{laboratorios.length} laboratório(s)</th>
              <th className="numero">{totalProdutores}</th>
              <th></th>
              <th className="numero">{formatarMoeda(valorTotal)}</th>
            </tr>
          </tfoot>
        )}
      </table>
    </>
  )
}
