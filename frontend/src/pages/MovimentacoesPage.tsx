import { useState, type FormEvent } from "react"
import { api } from "../api/endpoints"
import { ApiError } from "../api/client"
import type {
  Fornecedor,
  MotivoAjuste,
  Movimentacao,
  Pastilha,
  SentidoAjuste,
  TipoMovimentacao,
} from "../api/types"
import { useAuth } from "../auth/AuthContext"
import {
  Badge,
  Button,
  Card,
  EmptyState,
  ErrorState,
  Field,
  FormError,
  inputClass,
  Loading,
  PageTitle,
  Tabela,
} from "../components/ui"
import { useAsync } from "../hooks/useAsync"
import { formatarDataHora } from "../lib/format"

const tiposValidos: TipoMovimentacao[] = ["ENTRADA", "SAIDA", "AJUSTE"]

function tipoInicialValido(valor?: string): TipoMovimentacao {
  return tiposValidos.includes(valor as TipoMovimentacao)
    ? valor as TipoMovimentacao
    : "ENTRADA"
}

const rotuloTipo: Record<TipoMovimentacao, string> = {
  ENTRADA: "Entrada",
  SAIDA: "Saída",
  AJUSTE: "Ajuste",
}

export default function MovimentacoesPage({
  tipoInicial,
}: {
  tipoInicial?: string
}) {
  const { gerente } = useAuth()
  const solicitado = tipoInicialValido(tipoInicial)
  const [tipo, setTipo] = useState<TipoMovimentacao>(
    solicitado === "AJUSTE" && !gerente ? "SAIDA" : solicitado,
  )
  const [pastilhaId, setPastilhaId] = useState("")
  const [quantidade, setQuantidade] = useState("")
  const [motivo, setMotivo] = useState("")
  const [motivoAjuste, setMotivoAjuste] = useState<MotivoAjuste | "">("")
  const [sentido, setSentido] = useState<SentidoAjuste>("CREDITO")
  const [fornecedorId, setFornecedorId] = useState("")
  const [erro, setErro] = useState<ApiError | null>(null)
  const [aviso, setAviso] = useState("")
  const [enviando, setEnviando] = useState(false)

  const consulta = useAsync(async () => {
    const [pastilhas, fornecedores, movimentacoes] = await Promise.all([
      api.listarPastilhas(),
      api.listarFornecedores(),
      gerente
        ? api.listarMovimentacoes()
        : Promise.resolve([] as Movimentacao[]),
    ])
    return [pastilhas, fornecedores, movimentacoes] as const
  }, [gerente])

  if (consulta.loading) return <Loading mensagem="Carregando movimentações…" />
  if (consulta.error)
    return <ErrorState error={consulta.error} onRetry={consulta.recarregar} />

  const [pastilhas, fornecedores, movimentacoes] = consulta.data ?? [[], [], []]

  async function registrar(evento: FormEvent) {
    evento.preventDefault()
    setErro(null)
    setAviso("")
    setEnviando(true)
    try {
      await api.registrarMovimentacao({
        pastilhaId: Number(pastilhaId),
        tipo,
        quantidade: Number(quantidade),
        motivo: motivo.trim() || undefined,
        ...(tipo === "AJUSTE"
          ? {
              motivoAjuste: motivoAjuste as MotivoAjuste,
              motivo: motivo.trim(),
              sentido,
            }
          : {}),
        ...(tipo === "ENTRADA" && fornecedorId
          ? { fornecedorId: Number(fornecedorId) }
          : {}),
      })
      setAviso("Movimentação registrada com sucesso.")
      setQuantidade("")
      setMotivo("")
      setMotivoAjuste("")
      setFornecedorId("")
      consulta.recarregar()
    } catch (err) {
      setErro(
        err instanceof ApiError
          ? err
          : new ApiError(0, {
              status: 0,
              erro: "Erro",
              mensagem: "Não foi possível registrar a movimentação.",
            }),
      )
    } finally {
      setEnviando(false)
    }
  }

  return (
    <div className="flex flex-col gap-5">
      <PageTitle
        titulo="Movimentações"
        descricao="Entradas por nota fiscal, saídas por ordem de produção e ajustes de inventário."
      />

      {aviso && (
        <div className="rounded border border-success/40 bg-success/10 p-3 text-[13px] text-success">
          {aviso}
        </div>
      )}

      <div className="grid gap-5 xl:grid-cols-[minmax(320px,420px)_1fr]">
        <Card className="p-5">
          <h2 className="m-0 mb-4 text-sm font-bold text-foreground">
            Registrar movimentação
          </h2>
          <form onSubmit={registrar} className="space-y-4">
            <Field label="Tipo" obrigatorio>
              <select
                className={inputClass}
                value={tipo}
                onChange={(evento) => {
                  const novo = evento.target.value as TipoMovimentacao
                  if (novo === "AJUSTE" && !gerente) return
                  setTipo(novo)
                  setErro(null)
                }}
              >
                <option value="ENTRADA">Entrada</option>
                <option value="SAIDA">Saída</option>
                {gerente && (
                  <option value="AJUSTE">Ajuste de inventário</option>
                )}
              </select>
            </Field>
            <Field label="Pastilha" obrigatorio>
              <select
                className={inputClass}
                value={pastilhaId}
                onChange={(evento) => setPastilhaId(evento.target.value)}
                required
              >
                <option value="">Selecione…</option>
                {pastilhas
                  .filter((item) => item.ativo)
                  .map((item: Pastilha) => (
                    <option key={item.id} value={item.id}>
                      {item.codigo} — {item.descricao}
                    </option>
                  ))}
              </select>
            </Field>
            {tipo === "ENTRADA" && (
              <Field label="Fornecedor">
                <select
                  className={inputClass}
                  value={fornecedorId}
                  onChange={(evento) => setFornecedorId(evento.target.value)}
                >
                  <option value="">Não informar</option>
                  {fornecedores
                    .filter((item) => item.ativo)
                    .map((item: Fornecedor) => (
                      <option key={item.id} value={item.id}>
                        {item.nome}
                      </option>
                    ))}
                </select>
              </Field>
            )}
            <Field label="Quantidade" obrigatorio>
              <input
                className={inputClass}
                type="number"
                min={1}
                value={quantidade}
                onChange={(evento) => setQuantidade(evento.target.value)}
                placeholder="0"
                required
              />
            </Field>
            <Field
              label={tipo === "AJUSTE" ? "Justificativa" : "Referência"}
              obrigatorio={tipo === "AJUSTE"}
            >
              <input
                className={inputClass}
                value={motivo}
                onChange={(evento) => setMotivo(evento.target.value)}
                maxLength={120}
                placeholder={
                  tipo === "ENTRADA"
                    ? "NF-0000"
                    : tipo === "SAIDA"
                      ? "OP-0000"
                      : "Motivo do ajuste"
                }
                required={tipo === "AJUSTE"}
              />
            </Field>
            {tipo === "AJUSTE" && (
              <>
                <Field label="Sentido do ajuste" obrigatorio>
                  <select
                    className={inputClass}
                    value={sentido}
                    onChange={(evento) =>
                      setSentido(evento.target.value as SentidoAjuste)
                    }
                    required
                  >
                    <option value="CREDITO">Crédito (aumentar saldo)</option>
                    <option value="DEBITO">Débito (reduzir saldo)</option>
                  </select>
                </Field>
                <Field label="Motivo do ajuste" obrigatorio>
                  <select
                    className={inputClass}
                    value={motivoAjuste}
                    onChange={(evento) =>
                      setMotivoAjuste(evento.target.value as MotivoAjuste)
                    }
                    required
                  >
                    <option value="">Selecione…</option>
                    <option value="AVARIA">Avaria</option>
                    <option value="PERDA">Perda</option>
                    <option value="ERRO_DE_CONTAGEM">Erro de contagem</option>
                    <option value="OUTRO">Outro</option>
                  </select>
                </Field>
              </>
            )}
            <FormError error={erro} />
            <Button
              type="submit"
              variant="primary"
              className="w-full"
              disabled={enviando}
            >
              {enviando ? "Registrando…" : "Registrar movimentação"}
            </Button>
          </form>
        </Card>

        {gerente && (
          <Card>
            <div className="border-b border-border px-5 py-4">
              <span className="text-[13px] font-semibold text-foreground">
                Movimentações recentes
              </span>
            <span className="ml-3 font-mono text-[11px] text-muted-foreground">
              {movimentacoes.length} registros
            </span>
          </div>
          {movimentacoes.length === 0 ? (
            <div className="p-4">
              <EmptyState mensagem="Nenhuma movimentação registrada." />
            </div>
          ) : (
            <Tabela
              cabecalhos={[
                "Data",
                "Pastilha",
                "Tipo",
                "Qtd.",
                "Referência",
                "Saldo após",
              ]}
            >
              {movimentacoes.map((item: Movimentacao) => (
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
                  <td className="px-4 py-3 font-mono text-[12px] text-foreground">
                    {item.saldoAposMovimentacao ?? "—"}
                  </td>
                </tr>
              ))}
            </Tabela>
          )}
          </Card>
        )}
      </div>
    </div>
  )
}
