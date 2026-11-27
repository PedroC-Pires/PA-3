import { useState, type FormEvent } from "react"
import { api } from "../api/endpoints"
import type { FiltrosMovimentacao, TipoMovimentacao } from "../api/types"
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
import { baixarCsv, dataLocalParaIso, formatarDataHora } from "../lib/format"

type FiltroAplicado = {
  pastilhaId: string
  tipo: string
  dataInicio: string
  dataFim: string
}

const vazio: FiltroAplicado = {
  pastilhaId: "",
  tipo: "",
  dataInicio: "",
  dataFim: "",
}

const rotuloTipo: Record<TipoMovimentacao, string> = {
  ENTRADA: "Entrada",
  SAIDA: "Saída",
  AJUSTE: "Ajuste",
}

export default function HistoricoPage() {
  const [form, setForm] = useState<FiltroAplicado>(vazio)
  const [aplicado, setAplicado] = useState<FiltroAplicado>(vazio)

  const consulta = useAsync(
    () =>
      Promise.all([
        api.listarMovimentacoes({
          pastilhaId: aplicado.pastilhaId
            ? Number(aplicado.pastilhaId)
            : undefined,
          tipo: (aplicado.tipo || undefined) as TipoMovimentacao | undefined,
          dataInicio: dataLocalParaIso(aplicado.dataInicio),
          dataFim: dataLocalParaIso(aplicado.dataFim),
        } satisfies FiltrosMovimentacao),
        api.listarPastilhas(),
      ]),
    [aplicado.pastilhaId, aplicado.tipo, aplicado.dataInicio, aplicado.dataFim],
  )

  if (consulta.loading) return <Loading mensagem="Carregando histórico…" />
  if (consulta.error)
    return <ErrorState error={consulta.error} onRetry={consulta.recarregar} />

  const [movimentacoes, pastilhas] = consulta.data ?? [[], []]

  function aplicar(evento: FormEvent) {
    evento.preventDefault()
    setAplicado({ ...form })
  }

  function exportar() {
    baixarCsv("historico-movimentacoes.csv", [
      [
        "Data",
        "Código",
        "Tipo",
        "Quantidade",
        "Referência",
        "Motivo ajuste",
        "Saldo após",
      ],
      ...movimentacoes.map((item) => [
        item.dataHora,
        item.codigoPastilha,
        item.tipo,
        item.quantidade,
        item.motivo,
        item.motivoAjuste,
        item.saldoAposMovimentacao,
      ]),
    ])
  }

  return (
    <div className="flex flex-col gap-5">
      <PageTitle
        titulo="Histórico de movimentações"
        descricao="Consultas mantidas para rastreabilidade. Os registros não podem ser editados ou apagados."
        acoes={
          <Button onClick={exportar} disabled={movimentacoes.length === 0}>
            Exportar CSV
          </Button>
        }
      />

      <Card className="p-4">
        <form onSubmit={aplicar} className="flex flex-wrap items-end gap-3">
          <div className="min-w-48 flex-1">
            <Field label="Pastilha">
              <select
                className={inputClass}
                value={form.pastilhaId}
                onChange={(evento) =>
                  setForm({ ...form, pastilhaId: evento.target.value })
                }
              >
                <option value="">Todas</option>
                {pastilhas.map((item) => (
                  <option key={item.id} value={item.id}>
                    {item.codigo} — {item.descricao}
                  </option>
                ))}
              </select>
            </Field>
          </div>
          <div className="min-w-36">
            <Field label="Tipo">
              <select
                className={inputClass}
                value={form.tipo}
                onChange={(evento) =>
                  setForm({ ...form, tipo: evento.target.value })
                }
              >
                <option value="">Todos</option>
                <option value="ENTRADA">Entrada</option>
                <option value="SAIDA">Saída</option>
                <option value="AJUSTE">Ajuste</option>
              </select>
            </Field>
          </div>
          <div className="min-w-44">
            <Field label="De">
              <input
                className={inputClass}
                type="datetime-local"
                value={form.dataInicio}
                onChange={(evento) =>
                  setForm({ ...form, dataInicio: evento.target.value })
                }
              />
            </Field>
          </div>
          <div className="min-w-44">
            <Field label="Até">
              <input
                className={inputClass}
                type="datetime-local"
                value={form.dataFim}
                onChange={(evento) =>
                  setForm({ ...form, dataFim: evento.target.value })
                }
              />
            </Field>
          </div>
          <Button type="submit">Filtrar</Button>
          <Button
            type="button"
            onClick={() => {
              setForm(vazio)
              setAplicado(vazio)
            }}
          >
            Limpar
          </Button>
        </form>
      </Card>

      <Card>
        {movimentacoes.length === 0 ? (
          <div className="p-4">
            <EmptyState mensagem="Nenhuma movimentação encontrada para os filtros informados." />
          </div>
        ) : (
          <Tabela
            cabecalhos={[
              "Data",
              "Pastilha",
              "Tipo",
              "Qtd.",
              "Referência",
              "Ajuste",
              "Saldo após",
            ]}
          >
            {movimentacoes.map((item) => (
              <tr
                key={item.id}
                className="border-b border-border/50 last:border-0 hover:bg-secondary/40"
              >
                <td className="px-4 py-3 font-mono text-[11px] text-muted-foreground whitespace-nowrap">
                  {formatarDataHora(item.dataHora)}
                </td>
                <td className="px-4 py-3 font-mono text-[12px] text-primary">
                  {item.codigoPastilha ?? item.pastilhaId}
                </td>
                <td className="px-4 py-3">
                  <Badge
                    tom={
                      item.tipo === "ENTRADA"
                        ? "sucesso"
                        : item.tipo === "SAIDA"
                          ? "info"
                          : "aviso"
                    }
                  >
                    {rotuloTipo[item.tipo]}
                  </Badge>
                </td>
                <td className="px-4 py-3 font-mono text-[13px] font-semibold text-foreground">
                  {item.quantidade}
                </td>
                <td className="px-4 py-3 text-[12px] text-muted-foreground">
                  {item.motivo ?? "—"}
                </td>
                <td className="px-4 py-3 font-mono text-[11px] text-muted-foreground">
                  {item.motivoAjuste ?? "—"}
                </td>
                <td className="px-4 py-3 font-mono text-[12px] text-foreground">
                  {item.saldoAposMovimentacao ?? "—"}
                </td>
              </tr>
            ))}
          </Tabela>
        )}
      </Card>
    </div>
  )
}
