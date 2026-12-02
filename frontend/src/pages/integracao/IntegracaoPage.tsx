import { useState } from 'react'
import LotesAba from './LotesAba'
import DlqAba from './DlqAba'
import EnviarLoteAba from './EnviarLoteAba'

type Aba = 'lotes' | 'dlq' | 'enviar'

export default function IntegracaoPage() {
  const [aba, setAba] = useState<Aba>('lotes')

  return (
    <>
      <header className="pagina-cabecalho">
        <div>
          <h1>Monitoramento da integração</h1>
          <p>Lotes recebidos de sistemas parceiros, falhas e reprocessamento. Atualiza a cada 3 segundos.</p>
        </div>
      </header>

      <nav className="abas">
        <button className={aba === 'lotes' ? 'ativa' : ''} onClick={() => setAba('lotes')}>
          Lotes
        </button>
        <button className={aba === 'dlq' ? 'ativa' : ''} onClick={() => setAba('dlq')}>
          Falhas (DLQ)
        </button>
        <button className={aba === 'enviar' ? 'ativa' : ''} onClick={() => setAba('enviar')}>
          Enviar lote
        </button>
      </nav>

      {aba === 'lotes' && <LotesAba />}
      {aba === 'dlq' && <DlqAba />}
      {aba === 'enviar' && <EnviarLoteAba aoEnviar={() => setAba('lotes')} />}
    </>
  )
}
