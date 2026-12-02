import { NavLink, Navigate, Route, Routes } from 'react-router-dom'
import ProdutoresPage from './pages/produtores/ProdutoresPage'
import ProdutorFormPage from './pages/produtores/ProdutorFormPage'
import LaboratoriosPage from './pages/LaboratoriosPage'
import PropriedadesPage from './pages/PropriedadesPage'
import DashboardPage from './pages/DashboardPage'
import IntegracaoPage from './pages/integracao/IntegracaoPage'

export default function App() {
  return (
    <div className="layout">
      <aside className="menu">
        <div className="menu-marca">Agro Platform</div>

        <span className="menu-grupo">Cadastros</span>
        <NavLink to="/produtores">Produtores</NavLink>
        <NavLink to="/propriedades">Propriedades</NavLink>
        <NavLink to="/laboratorios">Laboratórios</NavLink>

        <span className="menu-grupo">Análise</span>
        <NavLink to="/dashboard">Dashboard de laboratórios</NavLink>

        <span className="menu-grupo">Integração</span>
        <NavLink to="/integracao">Monitoramento</NavLink>
      </aside>

      <main className="conteudo">
        <Routes>
          <Route path="/" element={<Navigate to="/produtores" replace />} />
          <Route path="/produtores" element={<ProdutoresPage />} />
          <Route path="/produtores/novo" element={<ProdutorFormPage />} />
          <Route path="/produtores/:id" element={<ProdutorFormPage />} />
          <Route path="/propriedades" element={<PropriedadesPage />} />
          <Route path="/laboratorios" element={<LaboratoriosPage />} />
          <Route path="/dashboard" element={<DashboardPage />} />
          <Route path="/integracao" element={<IntegracaoPage />} />
        </Routes>
      </main>
    </div>
  )
}
