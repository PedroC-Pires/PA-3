import { useEffect, useState } from "react"
import Header from "./components/Header"
import Sidebar from "./components/Sidebar"
import { Button, PageTitle } from "./components/ui"
import { useAuth } from "./auth/AuthContext"
import { useHashRoute } from "./hooks/useHashRoute"
import { ROTAS_GERENTE, irPara } from "./routes"
import LoginPage from "./pages/LoginPage"
import DashboardPage from "./pages/DashboardPage"
import PastilhasPage from "./pages/PastilhasPage"
import FabricantesPage from "./pages/FabricantesPage"
import FornecedoresPage from "./pages/FornecedoresPage"
import MovimentacoesPage from "./pages/MovimentacoesPage"
import AlertasPage from "./pages/AlertasPage"
import HistoricoPage from "./pages/HistoricoPage"
import RelatoriosPage from "./pages/RelatoriosPage"
import AuditoriaPage from "./pages/AuditoriaPage"
import UsuariosPage from "./pages/UsuariosPage"

function AcessoNegado() {
  return (
    <div className="mx-auto max-w-xl">
      <PageTitle
        titulo="Acesso negado"
        descricao="Esta área está disponível apenas para o perfil GERENTE."
      />
      <div className="rounded border border-danger/40 bg-danger/5 p-6 text-[13px]">
        <p className="m-0 text-foreground">
          Seu perfil não possui permissão para acessar este módulo, conforme as
          regras de acesso do sistema.
        </p>
        <Button className="mt-4" onClick={() => irPara("dashboard")}>
          Voltar ao dashboard
        </Button>
      </div>
    </div>
  )
}

export default function App() {
  const { autenticado, gerente } = useAuth()
  const { rota, params } = useHashRoute()
  const [sidebarAberta, setSidebarAberta] = useState(true)

  useEffect(() => {
    if (!autenticado && rota !== "dashboard") {
      window.location.hash = "#/dashboard"
    }
  }, [autenticado, rota])

  if (!autenticado) {
    return <LoginPage />
  }

  const negado = ROTAS_GERENTE.has(rota) && !gerente

  function conteudo() {
    if (negado) return <AcessoNegado />
    switch (rota) {
      case "dashboard":
        return <DashboardPage />
      case "pastilhas":
        return <PastilhasPage />
      case "fabricantes":
        return <FabricantesPage />
      case "fornecedores":
        return <FornecedoresPage />
      case "movimentacoes":
        return <MovimentacoesPage tipoInicial={params.tipo} />
      case "alertas":
        return <AlertasPage />
      case "historico":
        return <HistoricoPage />
      case "relatorios":
        return <RelatoriosPage />
      case "auditoria":
        return <AuditoriaPage />
      case "usuarios":
        return <UsuariosPage />
    }
  }

  return (
    <div className="flex h-full bg-background">
      <Sidebar
        rotaAtual={rota}
        aberta={sidebarAberta}
        onAlternar={() => setSidebarAberta((aberta) => !aberta)}
      />
      <div className="flex min-w-0 flex-1 flex-col overflow-hidden">
        <Header
          rota={rota}
          sidebarAberta={sidebarAberta}
          onAlternarSidebar={() => setSidebarAberta((aberta) => !aberta)}
        />
        <main className="flex-1 overflow-auto p-6">{conteudo()}</main>
      </div>
    </div>
  )
}
