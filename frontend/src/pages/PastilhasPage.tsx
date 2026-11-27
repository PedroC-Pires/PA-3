import { useState, type FormEvent } from "react"
import { api } from "../api/endpoints"
import { ApiError } from "../api/client"
import type { Pastilha, PastilhaRequest, SaldoPastilha } from "../api/types"
import { useAuth } from "../auth/AuthContext"
import {
  Badge,
  Button,
  Card,
  ConfirmDialog,
  EmptyState,
  ErrorState,
  Field,
  FormError,
  inputClass,
  LinhaVazia,
  Loading,
  Modal,
  PageTitle,
  Tabela,
} from "../components/ui"
import { useAsync } from "../hooks/useAsync"

type FiltrosAplicados = {
  codigo: string
  fabricanteId: string
  abaixoDoMinimo?: boolean
}

type FormularioPastilha = PastilhaRequest & { id?: number }

const novaPastilha = (): FormularioPastilha => ({
  codigo: "",
  descricao: "",
  fabricanteId: 0,
  aplicacao: "",
  estoqueMinimo: 0,
  ativo: true,
})

function situacao(item: Pastilha) {
  if (!item.ativo) return { texto: "Inativo", tom: "neutro" as const }
  const saldo = item.saldoAtual ?? 0
  if (saldo <= 0) return { texto: "Zerado", tom: "perigo" as const }
  if (saldo <= item.estoqueMinimo)
    return { texto: "Abaixo do mínimo", tom: "aviso" as const }
  return { texto: "Normal", tom: "sucesso" as const }
}

export default function PastilhasPage() {
  const { gerente } = useAuth()
  const [codigo, setCodigo] = useState("")
  const [fabricanteId, setFabricanteId] = useState("")
  const [abaixoDoMinimo, setAbaixoDoMinimo] = useState(false)
  const [aplicados, setAplicados] = useState<FiltrosAplicados>({
    codigo: "",
    fabricanteId: "",
  })

  const consulta = useAsync(
    () =>
      Promise.all([
        api.listarPastilhas({
          codigo: aplicados.codigo || undefined,
          fabricanteId: aplicados.fabricanteId
            ? Number(aplicados.fabricanteId)
            : undefined,
          abaixoDoMinimo: aplicados.abaixoDoMinimo || undefined,
        }),
        api.listarFabricantes(),
      ]),
    [aplicados.codigo, aplicados.fabricanteId, aplicados.abaixoDoMinimo],
  )

  const [formulario, setFormulario] = useState<FormularioPastilha | null>(null)
  const [erroFormulario, setErroFormulario] = useState<ApiError | null>(null)
  const [salvando, setSalvando] = useState(false)

  const [itemMinimo, setItemMinimo] = useState<Pastilha | null>(null)
  const [valorMinimo, setValorMinimo] = useState("")
  const [erroMinimo, setErroMinimo] = useState<ApiError | null>(null)

  const [saldo, setSaldo] = useState<SaldoPastilha | null>(null)
  const [carregandoSaldo, setCarregandoSaldo] = useState(false)
  const [erroSaldo, setErroSaldo] = useState<ApiError | null>(null)

  const [excluindo, setExcluindo] = useState<Pastilha | null>(null)
  const [erroExclusao, setErroExclusao] = useState<ApiError | null>(null)
  const [processandoExclusao, setProcessandoExclusao] = useState(false)

  const [aviso, setAviso] = useState("")

  if (consulta.loading)
    return <Loading mensagem="Carregando catálogo de pastilhas…" />
  if (consulta.error)
    return <ErrorState error={consulta.error} onRetry={consulta.recarregar} />

  const [pastilhas, fabricantes] = consulta.data ?? [[], []]
  const nomesFabricantes = new Map(
    fabricantes.map((fabricante) => [fabricante.id, fabricante.nome]),
  )

  function aplicarFiltros(evento: FormEvent) {
    evento.preventDefault()
    setAplicados({ codigo, fabricanteId, abaixoDoMinimo })
  }

  function abrirFormulario(item?: Pastilha) {
    setErroFormulario(null)
    setAviso("")
    setFormulario(item ? { ...item } : novaPastilha())
  }

  async function salvar(evento: FormEvent) {
    evento.preventDefault()
    if (!formulario) return
    setErroFormulario(null)
    setSalvando(true)
    try {
      const corpo: PastilhaRequest = {
        codigo: formulario.codigo.trim(),
        descricao: formulario.descricao.trim(),
        fabricanteId: Number(formulario.fabricanteId),
        aplicacao: formulario.aplicacao?.trim() || undefined,
        estoqueMinimo: Number(formulario.estoqueMinimo),
        ativo: formulario.ativo,
      }
      if (formulario.id) {
        await api.atualizarPastilha(formulario.id, corpo)
        setAviso("Pastilha atualizada.")
      } else {
        await api.criarPastilha(corpo)
        setAviso("Pastilha cadastrada.")
      }
      setFormulario(null)
      consulta.recarregar()
    } catch (erro) {
      setErroFormulario(
        erro instanceof ApiError
          ? erro
          : new ApiError(0, {
              status: 0,
              erro: "Erro",
              mensagem: "Não foi possível salvar.",
            }),
      )
    } finally {
      setSalvando(false)
    }
  }

  async function salvarMinimo(evento: FormEvent) {
    evento.preventDefault()
    if (!itemMinimo?.id) return
    setErroMinimo(null)
    try {
      await api.alterarEstoqueMinimo(itemMinimo.id, {
        estoqueMinimo: Number(valorMinimo),
      })
      setItemMinimo(null)
      setAviso("Estoque mínimo atualizado.")
      consulta.recarregar()
    } catch (erro) {
      setErroMinimo(
        erro instanceof ApiError
          ? erro
          : new ApiError(0, {
              status: 0,
              erro: "Erro",
              mensagem: "Não foi possível atualizar.",
            }),
      )
    }
  }

  async function abrirSaldo(item: Pastilha) {
    if (!item.id) return
    setSaldo(null)
    setErroSaldo(null)
    setCarregandoSaldo(true)
    try {
      setSaldo(await api.consultarSaldo(item.id))
    } catch (erro) {
      setErroSaldo(
        erro instanceof ApiError
          ? erro
          : new ApiError(0, {
              status: 0,
              erro: "Erro",
              mensagem: "Não foi possível consultar o saldo.",
            }),
      )
    } finally {
      setCarregandoSaldo(false)
    }
  }

  async function confirmarExclusao() {
    if (!excluindo?.id) return
    setProcessandoExclusao(true)
    setErroExclusao(null)
    try {
      await api.excluirPastilha(excluindo.id)
      setExcluindo(null)
      setAviso("Pastilha inativada.")
      consulta.recarregar()
    } catch (erro) {
      setErroExclusao(
        erro instanceof ApiError
          ? erro
          : new ApiError(0, {
              status: 0,
              erro: "Erro",
              mensagem: "Não foi possível excluir.",
            }),
      )
    } finally {
      setProcessandoExclusao(false)
    }
  }

  return (
    <div className="flex flex-col gap-5">
      <PageTitle
        titulo="Pastilhas"
        descricao="Catálogo de insertos industriais e consulta de saldo em tempo real."
        acoes={
          gerente ? (
            <Button variant="primary" onClick={() => abrirFormulario()}>
              + Nova pastilha
            </Button>
          ) : undefined
        }
      />

      {aviso && (
        <div className="rounded border border-success/40 bg-success/10 p-3 text-[13px] text-success">
          {aviso}
        </div>
      )}

      <Card className="p-4">
        <form
          onSubmit={aplicarFiltros}
          className="flex flex-wrap items-end gap-3"
        >
          <div className="min-w-48 flex-1">
            <Field label="Código">
              <input
                className={inputClass}
                value={codigo}
                onChange={(evento) => setCodigo(evento.target.value)}
                placeholder="Busca parcial pelo código"
              />
            </Field>
          </div>
          <div className="min-w-48 flex-1">
            <Field label="Fabricante">
              <select
                className={inputClass}
                value={fabricanteId}
                onChange={(evento) => setFabricanteId(evento.target.value)}
              >
                <option value="">Todos</option>
                {fabricantes.map((fabricante) => (
                  <option key={fabricante.id} value={fabricante.id}>
                    {fabricante.nome}
                  </option>
                ))}
              </select>
            </Field>
          </div>
          <label className="flex items-center gap-2 pb-2 text-[12px] text-muted-foreground">
            <input
              type="checkbox"
              checked={abaixoDoMinimo}
              onChange={(evento) => setAbaixoDoMinimo(evento.target.checked)}
            />
            Abaixo do mínimo
          </label>
          <Button type="submit">Filtrar</Button>
        </form>
      </Card>

      <Card>
        {pastilhas.length === 0 ? (
          <div className="p-4">
            <EmptyState mensagem="Nenhuma pastilha encontrada para os filtros informados." />
          </div>
        ) : (
          <Tabela
            cabecalhos={[
              "Código",
              "Descrição",
              "Fabricante",
              "Saldo",
              "Mínimo",
              "Situação",
              "Ações",
            ]}
          >
            {pastilhas.length === 0 ? (
              <LinhaVazia colunas={7} mensagem="Nenhuma pastilha encontrada." />
            ) : (
              pastilhas.map((item) => {
                const estado = situacao(item)
                return (
                  <tr
                    key={item.id ?? item.codigo}
                    className="border-b border-border/50 last:border-0 hover:bg-secondary/40"
                  >
                    <td className="px-4 py-3 font-mono text-[12px] text-primary">
                      {item.codigo}
                    </td>
                    <td className="px-4 py-3 text-[13px] text-foreground">
                      {item.descricao}
                    </td>
                    <td className="px-4 py-3 text-[12px] text-muted-foreground">
                      {nomesFabricantes.get(item.fabricanteId) ??
                        `ID ${item.fabricanteId}`}
                    </td>
                    <td className="px-4 py-3 font-mono text-[13px] font-semibold text-foreground">
                      {item.saldoAtual ?? "—"}
                    </td>
                    <td className="px-4 py-3 font-mono text-[12px] text-muted-foreground">
                      {item.estoqueMinimo}
                    </td>
                    <td className="px-4 py-3">
                      <Badge tom={estado.tom}>{estado.texto}</Badge>
                    </td>
                    <td className="px-4 py-3">
                      <div className="flex flex-wrap gap-1.5">
                        <Button
                          className="px-2 py-1 text-[11px]"
                          onClick={() => abrirSaldo(item)}
                        >
                          Saldo
                        </Button>
                        {gerente && item.id && (
                          <>
                            <Button
                              className="px-2 py-1 text-[11px]"
                              onClick={() => {
                                setItemMinimo(item)
                                setValorMinimo(String(item.estoqueMinimo))
                                setErroMinimo(null)
                              }}
                            >
                              Mínimo
                            </Button>
                            <Button
                              className="px-2 py-1 text-[11px]"
                              onClick={() => abrirFormulario(item)}
                            >
                              Editar
                            </Button>
                            <Button
                              variant="danger"
                              className="px-2 py-1 text-[11px]"
                              onClick={() => setExcluindo(item)}
                            >
                              Excluir
                            </Button>
                          </>
                        )}
                      </div>
                    </td>
                  </tr>
                )
              })
            )}
          </Tabela>
        )}
      </Card>

      {formulario && (
        <Modal
          titulo={formulario.id ? "Editar pastilha" : "Nova pastilha"}
          onClose={() => setFormulario(null)}
        >
          <form onSubmit={salvar} className="space-y-4">
            <Field
              label="Código"
              obrigatorio
              hint="3 a 30 caracteres: letras, números, _ ou -"
            >
              <input
                className={inputClass}
                value={formulario.codigo}
                onChange={(evento) =>
                  setFormulario({ ...formulario, codigo: evento.target.value })
                }
                pattern="[A-Za-z0-9_\-]{3,30}"
                required
              />
            </Field>
            <Field label="Descrição" obrigatorio>
              <input
                className={inputClass}
                value={formulario.descricao}
                onChange={(evento) =>
                  setFormulario({
                    ...formulario,
                    descricao: evento.target.value,
                  })
                }
                minLength={3}
                maxLength={120}
                required
              />
            </Field>
            <Field label="Fabricante" obrigatorio>
              <select
                className={inputClass}
                value={formulario.fabricanteId || ""}
                onChange={(evento) =>
                  setFormulario({
                    ...formulario,
                    fabricanteId: Number(evento.target.value),
                  })
                }
                required
              >
                <option value="">Selecione…</option>
                {fabricantes
                  .filter((fabricante) => fabricante.ativo)
                  .map((fabricante) => (
                    <option key={fabricante.id} value={fabricante.id}>
                      {fabricante.nome}
                    </option>
                  ))}
              </select>
            </Field>
            <Field label="Aplicação">
              <input
                className={inputClass}
                value={formulario.aplicacao ?? ""}
                onChange={(evento) =>
                  setFormulario({
                    ...formulario,
                    aplicacao: evento.target.value,
                  })
                }
                maxLength={120}
              />
            </Field>
            <Field label="Estoque mínimo" obrigatorio>
              <input
                className={inputClass}
                type="number"
                min={0}
                value={formulario.estoqueMinimo}
                onChange={(evento) =>
                  setFormulario({
                    ...formulario,
                    estoqueMinimo: Number(evento.target.value),
                  })
                }
                required
              />
            </Field>
            <label className="flex items-center gap-2 text-[12px] text-muted-foreground">
              <input
                type="checkbox"
                checked={formulario.ativo}
                onChange={(evento) =>
                  setFormulario({ ...formulario, ativo: evento.target.checked })
                }
              />
              Item ativo
            </label>
            <FormError error={erroFormulario} />
            <div className="flex justify-end gap-2 pt-2">
              <Button type="button" onClick={() => setFormulario(null)}>
                Cancelar
              </Button>
              <Button type="submit" variant="primary" disabled={salvando}>
                {salvando ? "Salvando…" : "Salvar"}
              </Button>
            </div>
          </form>
        </Modal>
      )}

      {itemMinimo && (
        <Modal
          titulo={`Estoque mínimo — ${itemMinimo.codigo}`}
          onClose={() => setItemMinimo(null)}
          largura="max-w-sm"
        >
          <form onSubmit={salvarMinimo} className="space-y-4">
            <Field label="Nova quantidade mínima" obrigatorio>
              <input
                className={inputClass}
                type="number"
                min={0}
                value={valorMinimo}
                onChange={(evento) => setValorMinimo(evento.target.value)}
                required
              />
            </Field>
            <FormError error={erroMinimo} />
            <div className="flex justify-end gap-2">
              <Button type="button" onClick={() => setItemMinimo(null)}>
                Cancelar
              </Button>
              <Button type="submit" variant="primary">
                Atualizar
              </Button>
            </div>
          </form>
        </Modal>
      )}

      {(carregandoSaldo || saldo || erroSaldo) && (
        <Modal
          titulo="Saldo em tempo real"
          onClose={() => setSaldo(null)}
          largura="max-w-sm"
        >
          {carregandoSaldo && <Loading mensagem="Consultando saldo…" />}
          {erroSaldo && <ErrorState error={erroSaldo} />}
          {saldo && (
            <div className="space-y-2 text-[13px]">
              <p className="m-0 font-mono text-primary">
                {saldo.codigo ?? "—"}
              </p>
              <p className="m-0 text-foreground">{saldo.descricao ?? "—"}</p>
              <div className="mt-4 flex items-baseline gap-3">
                <span className="font-mono text-3xl font-bold text-foreground">
                  {saldo.saldoAtual}
                </span>
                <Badge
                  tom={
                    saldo.situacao === "OK"
                      ? "sucesso"
                      : saldo.situacao === "ZERADO"
                        ? "perigo"
                        : "aviso"
                  }
                >
                  {saldo.situacao}
                </Badge>
              </div>
            </div>
          )}
        </Modal>
      )}

      {excluindo && (
        <ConfirmDialog
          titulo="Inativar pastilha"
          mensagem={`Confirma a inativação de ${excluindo.codigo}? O histórico de movimentações será preservado.`}
          onCancelar={() => setExcluindo(null)}
          onConfirmar={confirmarExclusao}
          carregando={processandoExclusao}
        />
      )}
      {excluindo && erroExclusao && (
        <div className="fixed bottom-4 right-4 z-60 max-w-sm">
          <ErrorState error={erroExclusao} />
        </div>
      )}
    </div>
  )
}
