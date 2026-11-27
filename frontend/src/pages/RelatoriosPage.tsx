import { useState } from "react"
import { api } from "../api/endpoints"
import type {
  Movimentacao,
  Pastilha,
  RelatorioConsumo,
  RelatorioReposicao,
} from "../api/types"
import {
  Badge,
  Button,
  Card,
  EmptyState,
  ErrorState,
  Field,
  inputClass,
  Loading,
  PageTitle,
  Tabela,
} from "../components/ui"
import { useAsync } from "../hooks/useAsync"
import { baixarCsv, formatarDataHora } from "../lib/format"

type Aba = "consumo" | "reposicao" | "movimentacoes"
type Linha = {
  codigo?: string
  descricao?: string
  valor: number
  secundario?: number
  detalhe?: string
  situacao?: string
}

function dataRecente(dias: number) {
  const data = new Date()
  data.setDate(data.getDate() - dias)
  return data.toISOString().slice(0, 10)
}

export default function RelatoriosPage() {
  const [aba, setAba] = useState<Aba>("consumo")
  const [dataInicio, setDataInicio] = useState(dataRecente(30))
  const [dataFim, setDataFim] = useState(new Date().toISOString().slice(0, 10))
  const [pastilhaId, setPastilhaId] = useState("")

  const pastilhasReq = useAsync(() => api.listarPastilhas(), [])
  const consulta = useAsync<Linha[]>(async () => {
    if (aba === "reposicao") {
      const dados = await api.relatorioReposicao()
      return dados.map((item: RelatorioReposicao) => ({
        codigo: item.codigo,
        descricao: item.descricao,
        valor: item.quantidadeReposicao,
        secundario: item.saldoAtual,
        detalhe: `Mínimo: ${item.estoqueMinimo}`,
        situacao: "Reposição sugerida",
      }))
    }
    if (!dataInicio || !dataFim) return []
    if (aba === "consumo") {
      const dados = await api.relatorioConsumo(dataInicio, dataFim)
      return dados.map((item: RelatorioConsumo) => ({
        codigo: item.codigo,
        descricao: item.descricao,
        valor: item.quantidadeConsumida,
        detalhe: `${item.dataInicio ?? dataInicio} a ${item.dataFim ?? dataFim}`,
        situacao: "Consumo",
      }))
    }
    const dados = await api.relatorioMovimentacoes(
      dataInicio,
      dataFim,
      pastilhaId ? Number(pastilhaId) : undefined,
    )
    return dados.map((item: Movimentacao) => ({
      codigo: item.codigoPastilha,
      descricao: item.motivo,
      valor: item.quantidade,
      detalhe: formatarDataHora(item.dataHora),
      situacao: item.tipo,
    }))
  }, [aba, dataInicio, dataFim, pastilhaId])

  if (consulta.loading) return <Loading mensagem="Gerando relatório…" />
  if (consulta.error)
    return <ErrorState error={consulta.error} onRetry={consulta.recarregar} />

  const linhas = consulta.data ?? []

  const titulos: Record<Aba, string> = {
    consumo: "Consumo de materiais",
    reposicao: "Necessidade de reposição",
    movimentacoes: "Histórico de movimentações",
  }
  const colunas: Record<Aba, string[]> = {
    consumo: ["Código", "Descrição", "Quantidade consumida", "Período"],
    reposicao: [
      "Código",
      "Descrição",
      "Reposição sugerida",
      "Saldo atual",
      "Detalhe",
    ],
    movimentacoes: ["Código", "Referência", "Quantidade", "Data", "Tipo"],
  }

  function exportar() {
    baixarCsv(`relatorio-${aba}.csv`, [
      colunas[aba],
      ...linhas.map((linha) => [
        linha.codigo,
        linha.descricao,
        linha.valor,
        linha.secundario,
        linha.detalhe,
      ]),
    ])
  }

  return (
    <div className="flex flex-col gap-5">
      <PageTitle
        titulo="Relatórios"
        descricao="Relatórios de consumo e reposição para apoio ao setor de compras."
        acoes={
          <Button onClick={exportar} disabled={linhas.length === 0}>
            Exportar CSV
          </Button>
        }
      />

      <Card className="p-4">
        <div className="mb-4 flex flex-wrap gap-2">
          {(["consumo", "reposicao", "movimentacoes"] as const).map((opcao) => (
            <button
              key={opcao}
              type="button"
              onClick={() => setAba(opcao)}
              className={`rounded border px-3 py-1.5 text-[12px] font-medium capitalize transition-colors ${
                aba === opcao
                  ? "border-primary bg-primary/15 text-primary"
                  : "border-border text-muted-foreground hover:bg-secondary"
              }`}
            >
              {opcao === "consumo"
                ? "Consumo"
                : opcao === "reposicao"
                  ? "Reposição"
                  : "Movimentações"}
            </button>
          ))}
        </div>

        {aba !== "reposicao" && (
          <div className="flex flex-wrap items-end gap-3">
            <div className="min-w-40">
              <Field label="De" obrigatorio>
                <input
                  className={inputClass}
                  type="date"
                  value={dataInicio}
                  onChange={(evento) => setDataInicio(evento.target.value)}
                  required
                />
              </Field>
            </div>
            <div className="min-w-40">
              <Field label="Até" obrigatorio>
                <input
                  className={inputClass}
                  type="date"
                  value={dataFim}
                  onChange={(evento) => setDataFim(evento.target.value)}
                  required
                />
              </Field>
            </div>
            {aba === "movimentacoes" && (
              <div className="min-w-56">
                <Field label="Pastilha">
                  <select
                    className={inputClass}
                    value={pastilhaId}
                    onChange={(evento) => setPastilhaId(evento.target.value)}
                  >
                    <option value="">Todas</option>
                    {!pastilhasReq.loading &&
                      (pastilhasReq.data ?? []).map((item: Pastilha) => (
                        <option key={item.id} value={item.id}>
                          {item.codigo} — {item.descricao}
                        </option>
                      ))}
                  </select>
                </Field>
              </div>
            )}
          </div>
        )}
      </Card>

      <Card>
        <div className="border-b border-border px-5 py-4 text-[13px] font-semibold text-foreground">
          {titulos[aba]}
          <span className="ml-3 font-mono text-[11px] font-normal text-muted-foreground">
            {linhas.length} registros
          </span>
        </div>
        {linhas.length === 0 ? (
          <div className="p-4">
            <EmptyState mensagem="Nenhum dado encontrado para os filtros informados." />
          </div>
        ) : (
          <Tabela cabecalhos={colunas[aba]}>
            {linhas.map((linha, indice) => (
              <tr
                key={`${linha.codigo ?? "linha"}-${indice}`}
                className="border-b border-border/50 last:border-0 hover:bg-secondary/40"
              >
                <td className="px-4 py-3 font-mono text-[12px] text-primary">
                  {linha.codigo ?? "—"}
                </td>
                <td className="px-4 py-3 text-[13px] text-foreground">
                  {linha.descricao ?? "—"}
                </td>
                <td className="px-4 py-3 font-mono text-[13px] font-semibold text-foreground">
                  {linha.valor}
                </td>
                {aba === "reposicao" && (
                  <td className="px-4 py-3 font-mono text-[12px] text-warning">
                    {linha.secundario ?? "—"}
                  </td>
                )}
                {aba === "movimentacoes" && (
                  <td className="px-4 py-3">
                    <Badge
                      tom={
                        linha.situacao === "ENTRADA"
                          ? "sucesso"
                          : linha.situacao === "SAIDA"
                            ? "info"
                            : "aviso"
                      }
                    >
                      {linha.situacao}
                    </Badge>
                  </td>
                )}
                <td className="px-4 py-3 text-[12px] text-muted-foreground">
                  {linha.detalhe ?? "—"}
                </td>
              </tr>
            ))}
          </Tabela>
        )}
      </Card>
    </div>
  )
}
