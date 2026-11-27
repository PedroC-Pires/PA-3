import { useAuth } from "../auth/AuthContext"
import { Button } from "./ui"
import type { Rota } from "../routes"

const rotulos: Record<Rota, string> = {
  dashboard: "Dashboard",
  pastilhas: "Pastilhas",
  fabricantes: "Fabricantes",
  fornecedores: "Fornecedores",
  movimentacoes: "Movimentações — Entradas e Saídas",
  alertas: "Alertas de Estoque",
  historico: "Histórico de Movimentações",
  relatorios: "Relatórios",
  auditoria: "Log de Auditoria",
  usuarios: "Gerenciamento de Usuários",
}

export default function Header({
  rota,
  sidebarAberta,
  onAlternarSidebar,
}: {
  rota: Rota
  sidebarAberta: boolean
  onAlternarSidebar: () => void
}) {
  const { usuario, logout } = useAuth()
  const iniciais = usuario?.nome
    ?.trim()
    .split(/\s+/)
    .slice(0, 2)
    .map((parte) => parte[0]?.toUpperCase())
    .join("")

  return (
    <header className="flex h-16 shrink-0 items-center justify-between gap-4 border-b border-border bg-card px-6">
      <div className="flex min-w-0 items-center gap-3">
        <Button
          variant="ghost"
          className="px-2 py-1 lg:hidden"
          onClick={onAlternarSidebar}
          aria-label={sidebarAberta ? "Recolher menu" : "Expandir menu"}
        >
          ☰
        </Button>
        <div className="min-w-0">
          <div className="truncate text-[15px] font-semibold text-foreground">
            {rotulos[rota]}
          </div>
          <div className="font-mono text-[11px] tracking-widest text-muted-foreground uppercase">
            Sistema de Gestão de Estoque
          </div>
        </div>
      </div>

      <div className="flex shrink-0 items-center gap-4">
        <div className="hidden items-center gap-3 sm:flex">
          <div className="flex h-9 w-9 items-center justify-center rounded bg-linear-to-br from-primary to-[#0d4a9e] text-[13px] font-bold text-white">
            {iniciais || "—"}
          </div>
          <div>
            <div className="text-[13px] font-medium text-foreground">
              {usuario?.nome}
            </div>
            <div className="font-mono text-[10px] font-medium tracking-widest text-accent uppercase">
              {usuario?.perfil}
            </div>
          </div>
        </div>
        <button
          type="button"
          onClick={logout}
          className="rounded border border-border px-3 py-1.5 text-[12px] font-medium text-muted-foreground transition-colors hover:border-danger hover:text-danger"
        >
          Sair
        </button>
      </div>
    </header>
  )
}
