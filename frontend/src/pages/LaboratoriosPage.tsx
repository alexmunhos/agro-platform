import { useEffect, useState, type FormEvent } from 'react'
import { laboratoriosApi } from '../api/cadastro'
import { ApiError } from '../api/http'
import type { Laboratorio, LaboratorioForm } from '../api/types'
import Alerta from '../components/Alerta'
import Campo from '../components/Campo'

const formVazio: LaboratorioForm = { nome: '', inscricaoFiscal: '', endereco: '' }

export default function LaboratoriosPage() {
  const [laboratorios, setLaboratorios] = useState<Laboratorio[]>([])
  const [form, setForm] = useState<LaboratorioForm>(formVazio)
  const [editandoId, setEditandoId] = useState<number | null>(null)
  const [erro, setErro] = useState<string | null>(null)
  const [errosCampos, setErrosCampos] = useState<Record<string, string>>({})

  useEffect(() => {
    carregar()
  }, [])

  async function carregar() {
    setLaboratorios(await laboratoriosApi.listar())
  }

  function editar(laboratorio: Laboratorio) {
    setEditandoId(laboratorio.id)
    setForm({
      nome: laboratorio.nome,
      inscricaoFiscal: laboratorio.inscricaoFiscal,
      endereco: laboratorio.endereco,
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
        await laboratoriosApi.atualizar(editandoId, form)
      } else {
        await laboratoriosApi.criar(form)
      }
      limpar()
      await carregar()
    } catch (e) {
      const apiErro = e as ApiError
      setErro(apiErro.message)
      setErrosCampos(apiErro.campos ?? {})
    }
  }

  async function excluir(laboratorio: Laboratorio) {
    if (!confirm(`Excluir o laboratório "${laboratorio.nome}"?`)) {
      return
    }
    try {
      await laboratoriosApi.excluir(laboratorio.id)
      await carregar()
    } catch (e) {
      setErro((e as ApiError).message)
    }
  }

  return (
    <>
      <header className="pagina-cabecalho">
        <div>
          <h1>Laboratórios</h1>
          <p>Cadastro estrutural. Cada produtor é vinculado a um laboratório.</p>
        </div>
      </header>

      <form className="painel" onSubmit={salvar}>
        <h2>{editandoId ? 'Editar laboratório' : 'Novo laboratório'}</h2>
        <Alerta mensagem={erro} />
        <div className="grade">
          <Campo label="Nome" erro={errosCampos.nome}>
            <input value={form.nome} onChange={(e) => setForm({ ...form, nome: e.target.value })} />
          </Campo>
          <Campo label="CNPJ / CPF" erro={errosCampos.inscricaoFiscal}>
            <input
              value={form.inscricaoFiscal}
              onChange={(e) => setForm({ ...form, inscricaoFiscal: e.target.value })}
            />
          </Campo>
          <Campo label="Endereço" erro={errosCampos.endereco}>
            <input value={form.endereco} onChange={(e) => setForm({ ...form, endereco: e.target.value })} />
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
            <th>CNPJ / CPF</th>
            <th>Endereço</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          {laboratorios.map((laboratorio) => (
            <tr key={laboratorio.id}>
              <td>{laboratorio.nome}</td>
              <td>{laboratorio.inscricaoFiscal}</td>
              <td>{laboratorio.endereco}</td>
              <td className="acoes-linha">
                <button className="link" onClick={() => editar(laboratorio)}>
                  Editar
                </button>
                <button className="link perigo" onClick={() => excluir(laboratorio)}>
                  Excluir
                </button>
              </td>
            </tr>
          ))}
          {laboratorios.length === 0 && (
            <tr>
              <td colSpan={4} className="vazio">
                Nenhum laboratório cadastrado.
              </td>
            </tr>
          )}
        </tbody>
      </table>
    </>
  )
}
