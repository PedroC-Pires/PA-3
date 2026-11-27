import { useMemo, useState } from "react"
import { api } from "../api/endpoints"
import type { AlertaEstoque, Movimentacao, Pastilha } from "../api/types"
import {
  Button,
  Card,
  EmptyState,
  ErrorState,
  Loading,
  PageTitle,
  Badge,
  LinhaVazia,
  Tabela,
} from "../components/ui"
import { useAuth } from "../auth/AuthContext"
import { useAsync } from "../hooks/useAsync"
import { hojeIso } from "../lib/format"
import { irPara } from "../routes"

type Dados = [AlertaEstoque[], Movimentacao[], Pastilha[]]

export default function DashboardPage() {
  const { gerente } = useAuth()
  const periodo = useMemo(hojeIso, [])
  const consulta = useAsync<Dados>(
    () => {
      if (gerente) {
        return Promise.all([
          api.listarAlertas(),
          api.listarMovimentacoes({
            dataInicio: periodo.inicio,
            dataFim: periodo.fim,
          }),
          api.listarPastilhas(),
        ])
      }

      return api.listarPastilhas().then((pastilhas): Dados => {
        const criticas = pastilhas.filter(
          (item) =>
            item.ativo &&
            (item.saldoAtual ?? 0) <= item.estoqueMinimo,
        )
        const alertas: AlertaEstoque[] = criticas.map((item) => {
          const saldoAtual = item.saldoAtual ?? 0
          return {
            pastilhaId: item.id,
            codigo: item.codigo,
            descricao: item.descricao,
            saldoAtual,
            estoqueMinimo: item.estoqueMinimo,
            quantidadeFaltante: Math.max(0, item.estoqueMinimo - saldoAtual),
            situacao: saldoAtual === 0 ? "ZERADO" : "ABAIXO_DO_MINIMO",
          }
        })
        return [alertas, [], pastilhas]
      })
    },
    [gerente, periodo.inicio, periodo.fim],
  )
  const [filtro, setFiltro] = useState<"TODOS" | "ZERADO" | "ABAIXO_DO_MINIMO">(
    "TODOS",
  )

  if (consulta.loading)
    return <Loading mensagem="Carregando indicadores do estoque…" />
  if (consulta.error)
    return <ErrorState error={consulta.error} onRetry={consulta.recarregar} />

  const [alertas, movimentacoes, pastilhas] = consulta.data ?? [[], [], []]
  const zerados = alertas.filter((item) => item.situacao === "ZERADO").length
  const ativas = pastilhas.filter((item) => item.ativo).length
  const entrada = movimentacoes.filter((item) => item.tipo === "ENTRADA").length
  const saida = movimentacoes.filter((item) => item.tipo === "SAIDA").length
  const unidades = pastilhas.reduce(
    (total, item) => total + (item.saldoAtual ?? 0),
    0,
  )

  const indicadores = [
    {
      label: "Itens críticos",
      valor: alertas.length,
      detalhe: "no mínimo ou abaixo",
      cor: "text-danger",
    },
    {
      label: "Itens zerados",
      valor: zerados,
      detalhe: "sem saldo disponível",
      cor: "text-danger",
    },
    gerente
      ? {
          label: "Movimentações hoje",
          valor: movimentacoes.length,
          detalhe: `${entrada} entradas · ${saida} saídas`,
          cor: "text-warning",
        }
      : {
          label: "Unidades em estoque",
          valor: unidades,
          detalhe: "saldo somado do catálogo",
          cor: "text-warning",
        },
    {
      label: "Pastilhas ativas",
      valor: ativas,
      detalhe: "no catálogo",
      cor: "text-primary",
    },
  ]

  const filtrados =
    filtro === "TODOS"
      ? alertas
      : alertas.filter((item) => item.situacao === filtro)

  return (
    <div className="flex max-w-[1400px] flex-col gap-6">
      <PageTitle
        titulo="Dashboard"
        descricao="Indicadores calculados a partir dos dados reais da API."
        acoes={
          <>
            <Button
              variant="primary"
              onClick={() => irPara("movimentacoes", { tipo: "ENTRADA" })}
            >
              ↓ Nova Entrada
            </Button>
            <Button onClick={() => irPara("movimentacoes", { tipo: "SAIDA" })}>
              ↑ Nova Saída
            </Button>
          </>
        }
      />

      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4">
        {indicadores.map((indicador) => (
          <Card
            key={indicador.label}
            className="border-t-4 border-t-primary p-5"
          >
            <div className="mb-3 text-[11px] font-semibold tracking-wide text-muted-foreground uppercase">
              {indicador.label}
            </div>
            <div className={`font-mono text-3xl font-bold ${indicador.cor}`}>
              {indicador.valor}
            </div>
            <div className="mt-1 text-[11px] text-muted-foreground">
              {indicador.detalhe}
            </div>
          </Card>
        ))}
      </div>

      <Card>
        <div className="flex flex-wrap items-center justify-between gap-3 border-b border-border px-5 py-4">
          <div>
            <span className="text-[13px] font-semibold text-foreground">
              Estoque crítico
            </span>
            <span className="ml-3 font-mono text-[11px] text-muted-foreground">
              {filtrados.length} itens
            </span>
          </div>
          <div className="flex items-center gap-1.5">
            {(["TODOS", "ABAIXO_DO_MINIMO", "ZERADO"] as const).map((opcao) => (
              <button
                key={opcao}
                type="button"
                onClick={() => setFiltro(opcao)}
                className={`rounded border px-3 py-1.5 text-[11px] font-medium transition-colors ${
                  filtro === opcao
                    ? "border-primary bg-primary/15 text-primary"
                    : "border-border bg-transparent text-muted-foreground hover:bg-secondary"
                }`}
              >
                {opcao === "TODOS"
                  ? "Todos"
                  : opcao === "ZERADO"
                    ? "Zerados"
                    : "Abaixo do mínimo"}
              </button>
            ))}
          </div>
        </div>

        {filtrados.length === 0 ? (
          <div className="p-4">
            <EmptyState mensagem="Nenhum item crítico para o filtro selecionado." />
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
            {filtrados.length === 0 ? (
              <LinhaVazia colunas={6} mensagem="Nenhum item encontrado." />
            ) : (
              filtrados.map((item) => (
                <tr
                  key={item.pastilhaId}
                  className="border-b border-border/50 last:border-0 hover:bg-secondary/40"
                >
                  <td className="px-4 py-3 font-mono text-[12px] text-primary">
                    {item.codigo}
                  </td>
                  <td className="px-4 py-3 text-[13px] text-foreground">
                    {item.descricao ?? "—"}
                  </td>
                  <td className="px-4 py-3 font-mono text-[13px] font-semibold text-danger">
                    {item.saldoAtual}
                  </td>
                  <td className="px-4 py-3 font-mono text-[12px] text-muted-foreground">
                    {item.estoqueMinimo}
                  </td>
                  <td className="px-4 py-3 font-mono text-[12px] text-warning">
                    {item.quantidadeFaltante ??
                      Math.max(0, item.estoqueMinimo - item.saldoAtual)}
                  </td>
                  <td className="px-4 py-3">
                    <Badge
                      tom={item.situacao === "ZERADO" ? "perigo" : "aviso"}
                    >
                      {item.situacao === "ZERADO"
                        ? "Zerado"
                        : "Abaixo do mínimo"}
                    </Badge>
                  </td>
                </tr>
              ))
            )}
          </Tabela>
        )}
      </Card>
    </div>
  )
}
