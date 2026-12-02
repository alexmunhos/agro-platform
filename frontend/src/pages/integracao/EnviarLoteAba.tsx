import { useState } from 'react'
import { ApiError } from '../../api/http'
import { integracaoApi } from '../../api/integracao'
import Alerta from '../../components/Alerta'
import Campo from '../../components/Campo'
import { exemplos, type NomeExemplo } from './exemplos'

const nomesExemplos: Record<NomeExemplo, string> = {
  produtorValido: 'Produtor com laboratório e propriedades',
  exemploDoEnunciado: 'Payload do enunciado (vai para a DLQ)',
  laboratorios: 'Lote de laboratórios (um inválido)',
}

function formatar(nome: NomeExemplo) {
  return JSON.stringify(exemplos[nome], null, 2)
}

export default function EnviarLoteAba({ aoEnviar }: { aoEnviar: () => void }) {
  const [exemplo, setExemplo] = useState<NomeExemplo>('produtorValido')
  const [json, setJson] = useState(formatar('produtorValido'))
  const [erro, setErro] = useState<string | null>(null)

  function trocarExemplo(nome: NomeExemplo) {
    setExemplo(nome)
    setJson(formatar(nome))
  }

  async function enviar() {
    setErro(null)
    try {
      await integracaoApi.enviarLote(JSON.parse(json))
      aoEnviar()
    } catch (e) {
      setErro(e instanceof SyntaxError ? 'JSON inválido.' : (e as ApiError).message)
    }
  }

  return (
    <div className="painel">
      <h2>Simular envio de um sistema parceiro</h2>
      <p className="suave">
        O lote é gravado na hora e processado em segundo plano. Reenviar o mesmo lote não duplica registros.
      </p>
      <Alerta mensagem={erro} />
      <div className="grade" style={{ marginBottom: 12 }}>
        <Campo label="Exemplo">
          <select value={exemplo} onChange={(e) => trocarExemplo(e.target.value as NomeExemplo)}>
            {Object.entries(nomesExemplos).map(([valor, texto]) => (
              <option key={valor} value={valor}>
                {texto}
              </option>
            ))}
          </select>
        </Campo>
      </div>
      <textarea
        className="codigo"
        rows={22}
        style={{ width: '100%' }}
        value={json}
        onChange={(e) => setJson(e.target.value)}
      />
      <div className="acoes">
        <button onClick={enviar}>Enviar lote</button>
      </div>
    </div>
  )
}
