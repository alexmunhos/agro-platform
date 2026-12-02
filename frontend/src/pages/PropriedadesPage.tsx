import { useEffect, useState, type FormEvent } from 'react'
import { propriedadesApi } from '../api/cadastro'
import { ApiError } from '../api/http'
import type { Propriedade, PropriedadeForm } from '../api/types'
import Alerta from '../components/Alerta'
import Campo from '../components/Campo'
import { formatarNumero } from '../utils/formato'

const formVazio: PropriedadeForm = { nome: '', inscricaoFiscal: '', endereco: '', areaHectares: null }

export default function PropriedadesPage() {
  const [propriedades, setPropriedades] = useState<Propriedade[]>([])
  const [form, setForm] = useState<PropriedadeForm>(formVazio)
  const [editandoId, setEditandoId] = useState<number | null>(null)
  const [erro, setErro] = useState<string | null>(null)
  const [errosCampos, setErrosCampos] = useState<Record<string, string>>({})

  useEffect(() => {
    carregar()
  }, [])

  async function carregar() {
    setPropriedades(await propriedadesApi.listar())
  }

  function editar(propriedade: Propriedade) {
    setEditandoId(propriedade.id)
    setForm({
      nome: propriedade.nome,
      inscricaoFiscal: propriedade.inscricaoFiscal,
      endereco: propriedade.endereco,
      areaHectares: propriedade.areaHectares,
    })
  }

  function limpar() {
    setEditandoId(null)
    setForm(formVazio)
    setErro(null)
    setErrosCampos({})
  }

  async function salvar(evento: FormEvent) {
    evento.preventDefault()
    try {
      if (editandoId) {
        await propriedadesApi.atualizar(editandoId, form)
      } else {
        await propriedadesApi.criar(form)
      }
      limpar()
      await carregar()
    } catch (e) {
      const apiErro = e as ApiError
      setErro(apiErro.message)
      setErrosCampos(apiErro.campos ?? {})
    }
  }

  async function excluir(propriedade: Propriedade) {
    if (!confirm(`Excluir a propriedade "${propriedade.nome}"?`)) {
      return
    }
    try {
      await propriedadesApi.excluir(propriedade.id)
      await carregar()
    } catch (e) {
      setErro((e as ApiError).message)
    }
  }

  return (
    <>
      <header className="pagina-cabecalho">
        <div>
          <h1>Propriedades</h1>
          <p>Cadastro estrutural. Uma propriedade pertence a no máximo um produtor.</p>
        </div>
      </header>

      <form className="painel" onSubmit={salvar}>
        <h2>{editandoId ? 'Editar propriedade' : 'Nova propriedade'}</h2>
        <Alerta mensagem={erro} />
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
          <Campo label="Área (hectares)" erro={errosCampos.areaHectares}>
            <input
              type="number"
              step="0.01"
              min="0"
              value={form.areaHectares ?? ''}
              onChange={(e) => setForm({ ...form, areaHectares: e.target.value ? Number(e.target.value) : null })}
            />
          </Campo>
        </div>
        <div className="acoes">
          <button type="submit">{editandoId ? 'Salvar alterações' : 'Cadastrar'}</button>
          {editandoId && (
            <button type="button" className="secundario" onClick={limpar}>
              Cancelar
            </button>
          )}
        </div>
      </form>

      <table>
        <thead>
          <tr>
            <th>Nome</th>
            <th>CPF / CNPJ</th>
            <th>Endereço</th>
            <th className="numero">Área (ha)</th>
            <th>Produtor</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          {propriedades.map((propriedade) => (
            <tr key={propriedade.id}>
              <td>{propriedade.nome}</td>
              <td>{propriedade.inscricaoFiscal}</td>
              <td>{propriedade.endereco}</td>
              <td className="numero">{formatarNumero(propriedade.areaHectares)}</td>
              <td>{propriedade.produtorId ? `#${propriedade.produtorId}` : <span className="suave">livre</span>}</td>
              <td className="acoes-linha">
                <button className="link" onClick={() => editar(propriedade)}>
                  Editar
                </button>
                <button className="link perigo" onClick={() => excluir(propriedade)}>
                  Excluir
                </button>
              </td>
            </tr>
          ))}
          {propriedades.length === 0 && (
            <tr>
              <td colSpan={6} className="vazio">
                Nenhuma propriedade cadastrada.
              </td>
            </tr>
          )}
        </tbody>
      </table>
    </>
  )
}
