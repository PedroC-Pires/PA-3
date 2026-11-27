export const ROTAS = [
  "dashboard",
  "pastilhas",
  "fabricantes",
  "fornecedores",
  "movimentacoes",
  "alertas",
  "historico",
  "relatorios",
  "auditoria",
  "usuarios",
] as const

export type Rota = typeof ROTAS[number]

export const ROTA_PADRAO: Rota = "dashboard"

const valores = new Set<string>(ROTAS)

export function ehRota(valor: string): valor is Rota {
  return valores.has(valor)
}

export const ROTAS_GERENTE = new Set<Rota>([
  "alertas",
  "historico",
  "relatorios",
  "auditoria",
  "usuarios",
])

export function irPara(rota: Rota, params?: Record<string, string>) {
  const query = params ? new URLSearchParams(params).toString() : ""
  window.location.hash = `#/${rota}${query ? `?${query}` : ""}`
}
