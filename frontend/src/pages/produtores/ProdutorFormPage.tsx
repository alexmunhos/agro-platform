import { useEffect, useState, type FormEvent } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { laboratoriosApi, produtoresApi, propriedadesApi } from '../../api/cadastro'
import { ApiError } from '../../api/http'
import type { Laboratorio, ProdutorForm, Propriedade } from '../../api/types'
import Alerta from '../../components/Alerta'
import Campo from '../../components/Campo'
import { formatarNumero, inputLocalParaIso, isoParaInputLocal } from '../../utils/formato'

const formVazio: ProdutorForm = {
  nome: '',
  inscricaoFiscal: '',
  endereco: '',
  dataInicial: '',
  dataFinal: '',
  observacoes: '',
  valorProducao: null,
  percentualComissao: null,
  laboratorioId: null,
  propriedadeIds: [],
}

export default function ProdutorFormPage() {
  const { id } = useParams()
  const produtorId = id ? Number(id) : null
  const navigate = useNavigate()

  const [form, setForm] = useState<ProdutorForm>(formVazio)
  const [laboratorios, setLaboratorios] = useState<Laboratorio[]>([])
  const [propriedades, setPropriedades] = useState<Propriedade[]>([])
  const [filtroPropriedade, setFiltroPropriedade] = useState('')
  const [erro, setErro] = useState<string | null>(null)
  const [errosCampos, setErrosCampos] = useState<Record<string, string>>({})
  const [salvando, setSalvando] = useState(false)

  useEffect(() => {
    carregar()
  }, [produtorId])

  async function carregar() {
    const [listaLaboratorios, listaPropriedades] = await Promise.all([
      laboratoriosApi.listar(),
      propriedadesApi.listar(),
    ])
    setLaboratorios(listaLaboratorios)
    setPropriedades(listaPropriedades.filter((p) => p.produtorId === null || p.produtorId === produtorId))

    if (produtorId) {
      const produtor = await produtoresApi.buscar(produtorId)
      setForm({
        nome: produtor.nome,
        inscricaoFiscal: produtor.inscricaoFiscal,
        endereco: produtor.endereco,
        dataInicial: isoParaInputLocal(produtor.dataInicial),
        dataFinal: isoParaInputLocal(produtor.dataFinal),
        observacoes: produtor.observacoes ?? '',
        valorProducao: produtor.valorProducao,
        percentualComissao: produtor.percentualComissao,
        laboratorioId: produtor.laboratorio.id,
        propriedadeIds: produtor.propriedades.map((p) => p.id),
      })
    }
  }

  function alternarPropriedade(propriedadeId: number) {
    const selecionada = form.propriedadeIds.includes(propriedadeId)
    setForm({
      ...form,
      propriedadeIds: selecionada
        ? form.propriedadeIds.filter((id) => id !== propriedadeId)
        : [...form.propriedadeIds, propriedadeId],
    })
  }

  async function salvar(evento: FormEvent) {
    evento.preventDefault()
    setSalvando(true)
    setErro(null)
    setErrosCampos({})

    const dados = {
      ...form,
      dataInicial: form.dataInicial ? inputLocalParaIso(form.dataInicial) : '',
      dataFinal: form.dataFinal ? inputLocalParaIso(form.dataFinal) : '',
    }

    try {
      if (produtorId) {
        await produtoresApi.atualizar(produtorId, dados)
      } else {
        await produtoresApi.criar(dados)
      }
      navigate('/produtores')
    } catch (e) {
      const apiErro = e as ApiError
      setErro(apiErro.message)
      setErrosCampos(apiErro.campos ?? {})
    } finally {
      setSalvando(false)
    }
  }

  const propriedadesFiltradas = propriedades.filter((p) =>
    p.nome.toLowerCase().includes(filtroPropriedade.toLowerCase()),
  )

  return (
    <>
      <header className="pagina-cabecalho">
        <div>
          <h1>{produtorId ? 'Editar produtor' : 'Novo produtor'}</h1>
        </div>
      </header>

      <form onSubmit={salvar}>
        <Alerta mensagem={erro} />

        <section className="painel">
          <h2>Dados do produtor</h2>
          <div className="grade">
            <Campo label="Nome" erro={errosCampos.nome}>
              <input value={form.nome} onChange={(e) => setForm({ ...form, nome: e.target.value })} />
            </Campo>
            <Campo label="CPF / CNPJ" erro={errosCampos.inscricaoFiscal}>
              <input
                value={form.inscricaoFiscal}
                onChange={(e) => setForm({ ...form, inscricaoFiscal: e.target.value })}
              />
            </Campo>
            <Campo label="Endereço" erro={errosCampos.endereco}>
              <input value={form.endereco} onChange={(e) => setForm({ ...form, endereco: e.target.value })} />
            </Campo>
            <Campo label="Data inicial" erro={errosCampos.dataInicial}>
              <input
                type="datetime-local"
                value={form.dataInicial}
                onChange={(e) => setForm({ ...form, dataInicial: e.target.value })}
              />
            </Campo>
            <Campo label="Data final" erro={errosCampos.dataFinal}>
              <input
                type="datetime-local"
                value={form.dataFinal}
                onChange={(e) => setForm({ ...form, dataFinal: e.target.value })}
              />
            </Campo>
            <Campo label="Valor de produção (R$)" erro={errosCampos.valorProducao}>
              <input
                type="number"
                step="0.01"
                min="0"
                value={form.valorProducao ?? ''}
                onChange={(e) =>
                  setForm({ ...form, valorProducao: e.target.value ? Number(e.target.value) : null })
                }
              />
            </Campo>
            <Campo label="Comissão (%)" erro={errosCampos.percentualComissao}>
              <input
                type="number"
                step="0.01"
                min="0"
                max="100"
                value={form.percentualComissao ?? ''}
                onChange={(e) =>
                  setForm({ ...form, percentualComissao: e.target.value ? Number(e.target.value) : null })
                }
              />
            </Campo>
            <div className="largo">
              <Campo label="Observações">
                <textarea
                  rows={3}
                  value={form.observacoes}
                  onChange={(e) => setForm({ ...form, observacoes: e.target.value })}
                />
              </Campo>
            </div>
          </div>
        </section>

        <section className="painel">
          <h2>Vínculos</h2>
          <div className="grade">
            <Campo label="Laboratório" erro={errosCampos.laboratorioId}>
              <select
                value={form.laboratorioId ?? ''}
                onChange={(e) => setForm({ ...form, laboratorioId: e.target.value ? Number(e.target.value) : null })}
              >
                <option value="">Selecione...</option>
                {laboratorios.map((laboratorio) => (
                  <option key={laboratorio.id} value={laboratorio.id}>
                    {laboratorio.nome}
                  </option>
                ))}
              </select>
            </Campo>

            <div className="largo">
              <Campo label={`Propriedades (${form.propriedadeIds.length} selecionada(s))`}>
                <input
                  placeholder="Filtrar por nome"
                  value={filtroPropriedade}
                  onChange={(e) => setFiltroPropriedade(e.target.value)}
                />
              </Campo>
              <div className="lista-opcoes" style={{ marginTop: 6 }}>
                {propriedadesFiltradas.map((propriedade) => (
                  <label key={propriedade.id}>
                    <input
                      type="checkbox"
                      checked={form.propriedadeIds.includes(propriedade.id)}
                      onChange={() => alternarPropriedade(propriedade.id)}
                    />
                    <span>{propriedade.nome}</span>
                    <span className="suave">
                      {propriedade.inscricaoFiscal} · {formatarNumero(propriedade.areaHectares)} ha
                    </span>
                  </label>
                ))}
                {propriedadesFiltradas.length === 0 && (
                  <div className="vazio">Nenhuma propriedade disponível.</div>
                )}
              </div>
            </div>
          </div>
        </section>

        <div className="acoes">
          <button type="submit" disabled={salvando}>
            {salvando ? 'Salvando...' : 'Salvar'}
          </button>
          <Link to="/produtores" className="botao secundario">
            Cancelar
          </Link>
        </div>
      </form>
    </>
  )
}
