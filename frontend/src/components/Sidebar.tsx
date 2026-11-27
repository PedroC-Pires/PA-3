import { useAuth } from "../auth/AuthContext"
import { irPara, type Rota } from "../routes"

type ItemNav = {
  rota: Rota
  label: string
  icone: string
  gerente?: boolean
}

const itens: ItemNav[] = [
  {
    rota: "dashboard",
    label: "Dashboard",
    icone:
      "M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6",
  },
  {
    rota: "pastilhas",
    label: "Pastilhas",
    icone:
      "M19 11H5m14 0a2 2 0 012 2v6a2 2 0 01-2 2H5a2 2 0 01-2-2v-6a2 2 0 012-2m14 0V9a2 2 0 00-2-2M5 11V9a2 2 0 012-2m0 0V5a2 2 0 012-2h6a2 2 0 012 2v2M7 7h10",
  },
  {
    rota: "movimentacoes",
    label: "Movimentações",
    icone: "M7 16V4m0 0L3 8m4-4l4 4m6 0v12m0 0l4-4m-4 4l-4-4",
  },
  {
    rota: "fabricantes",
    label: "Fabricantes",
    icone: "M3 21h18M5 21V7l7-4 7 4v14M9 21v-6h6v6",
    gerente: true,
  },
  {
    rota: "fornecedores",
    label: "Fornecedores",
    icone: "M3 21h18M6 21V9l6-4 6 4v12M9 21v-5h6v5",
    gerente: true,
  },
  {
    rota: "alertas",
    label: "Alertas de estoque",
    icone:
      "M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z",
    gerente: true,
  },
  {
    rota: "historico",
    label: "Histórico",
    icone: "M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z",
    gerente: true,
  },
  {
    rota: "relatorios",
    label: "Relatórios",
    icone:
      "M9 17v-2m3 2v-4m3 4v-6m2 10H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z",
    gerente: true,
  },
  {
    rota: "auditoria",
    label: "Auditoria",
    icone:
      "M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z",
    gerente: true,
  },
  {
    rota: "usuarios",
    label: "Usuários",
    icone:
      "M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0z",
    gerente: true,
  },
]

export default function Sidebar({
  rotaAtual,
  aberta,
  onAlternar,
}: {
  rotaAtual: Rota
  aberta: boolean
  onAlternar: () => void
}) {
  const { gerente } = useAuth()
  const visiveis = itens.filter((item) => !item.gerente || gerente)

  return (
    <aside
      className="flex h-full shrink-0 flex-col overflow-hidden border-r border-border bg-[#0a0f15] transition-[width] duration-200"
      style={{ width: aberta ? 260 : 64 }}
    >
      <div className="flex min-h-16 items-center gap-3 border-b border-border px-4 py-5">
        <div className="flex h-8 w-8 shrink-0 items-center justify-center rounded bg-primary font-mono text-[13px] font-bold text-white">
          D
        </div>
        {aberta && (
          <div className="overflow-hidden whitespace-nowrap">
            <div className="text-[14px] font-bold tracking-wide text-foreground">
              DDA
            </div>
            <div className="text-[10px] tracking-widest text-muted-foreground uppercase">
              Metalúrgica
            </div>
          </div>
        )}
      </div>

      <nav className="flex flex-1 flex-col gap-0.5 p-2">
        {visiveis.map((item) => {
          const ativa = rotaAtual === item.rota
          return (
            <button
              key={item.rota}
              type="button"
              title={!aberta ? item.label : undefined}
              aria-current={ativa ? "page" : undefined}
              onClick={() => irPara(item.rota)}
              className={`flex w-full items-center gap-3 overflow-hidden rounded px-3 py-2.5 text-left whitespace-nowrap transition-colors ${
                ativa
                  ? "bg-primary text-white"
                  : "bg-transparent text-muted-foreground hover:bg-secondary hover:text-foreground"
              }`}
            >
              <svg
                width="18"
                height="18"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                strokeWidth="1.8"
                strokeLinecap="round"
                strokeLinejoin="round"
                className="shrink-0"
                aria-hidden="true"
              >
                <path d={item.icone} />
              </svg>
              {aberta && (
                <span className="text-[13px] font-medium">{item.label}</span>
              )}
            </button>
          )
        })}
      </nav>

      <button
        type="button"
        onClick={onAlternar}
        aria-label={aberta ? "Recolher menu" : "Expandir menu"}
        className="m-2 flex items-center justify-center rounded border border-border p-2.5 text-muted-foreground transition-colors hover:bg-secondary"
      >
        <svg
          width="16"
          height="16"
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          strokeWidth="2"
        >
          <path
            d={
              aberta
                ? "M11 19l-7-7 7-7M18 19l-7-7 7-7"
                : "M13 5l7 7-7 7M6 5l7 7-7 7"
            }
            strokeLinecap="round"
            strokeLinejoin="round"
          />
        </svg>
      </button>
    </aside>
  )
}
