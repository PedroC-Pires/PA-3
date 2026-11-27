import { api } from "../api/endpoints"
import {
  Badge,
  Button,
  Card,
  EmptyState,
  ErrorState,
  Loading,
  PageTitle,
  Tabela,
} from "../components/ui"
import { useAsync } from "../hooks/useAsync"
import { irPara } from "../routes"

export default function AlertasPage() {
  const consulta = useAsync(() => api.listarAlertas(), [])

  if (consulta.loading) return <Loading mensagem="Carregando alertas…" />
  if (consulta.error)
    return <ErrorState error={consulta.error} onRetry={consulta.recarregar} />

  const alertas = consulta.data ?? []

  return (
    <div className="flex flex-col gap-5">
      <PageTitle
        titulo="Alertas de estoque"
        descricao="Itens com saldo no estoque mínimo ou abaixo dele, conforme RN02."
        acoes={
          <Button
            variant="primary"
            onClick={() => irPara("movimentacoes", { tipo: "ENTRADA" })}
          >
            ↓ Registrar entrada
          </Button>
        }
      />

      <Card>
        {alertas.length === 0 ? (
          <div className="p-4">
            <EmptyState mensagem="Nenhum item em situação crítica." />
          </div>
        ) : (
          <Tabela
            cabecalhos={[
              "Código",
              "Descrição",
              "Saldo",
              "Mínimo",
              "Faltante",
              "Situação",
            ]}
          >
            {alertas.map((alerta) => (
              <tr
                key={alerta.pastilhaId}
                className="border-b border-border/50 last:border-0 hover:bg-secondary/40"
              >
                <td className="px-4 py-3 font-mono text-[12px] text-primary">
                  {alerta.codigo}
                </td>
                <td className="px-4 py-3 text-[13px] text-foreground">
                  {alerta.descricao ?? "—"}
                </td>
                <td className="px-4 py-3 font-mono text-[13px] font-semibold text-danger">
                  {alerta.saldoAtual}
                </td>
                <td className="px-4 py-3 font-mono text-[12px] text-muted-foreground">
                  {alerta.estoqueMinimo}
                </td>
                <td className="px-4 py-3 font-mono text-[12px] text-warning">
                  {alerta.quantidadeFaltante ?? "—"}
                </td>
                <td className="px-4 py-3">
                  <Badge
                    tom={alerta.situacao === "ZERADO" ? "perigo" : "aviso"}
                  >
                    {alerta.situacao === "ZERADO"
                      ? "Zerado"
                      : "Abaixo do mínimo"}
                  </Badge>
                </td>
              </tr>
            ))}
          </Tabela>
        )}
      </Card>
    </div>
  )
}
