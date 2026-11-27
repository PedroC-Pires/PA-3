import { useState, type FormEvent } from "react"
import { api } from "../api/endpoints"
import { ApiError } from "../api/client"
import type { Fabricante, FabricanteRequest } from "../api/types"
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
  Loading,
  Modal,
  PageTitle,
  Tabela,
} from "../components/ui"
import { useAsync } from "../hooks/useAsync"
import { formatarCnpj } from "../lib/format"

type FormularioFabricante = FabricanteRequest & { id?: number }

const novoFabricante = (): FormularioFabricante => ({
  nome: "",
  cnpj: "",
  email: "",
  telefone: "",
  ativo: true,
})

export default function FabricantesPage() {
  const { gerente } = useAuth()
  const consulta = useAsync(() => api.listarFabricantes(), [])
  const [formulario, setFormulario] = useState<FormularioFabricante | null>(null)
  const [erroForm, setErroForm] = useState<ApiError | null>(null)
  const [salvando, setSalvando] = useState(false)
  const [excluindo, setExcluindo] = useState<Fabricante | null>(null)
  const [erroExclusao, setErroExclusao] = useState<ApiError | null>(null)
  const [processando, setProcessando] = useState(false)
  const [aviso, setAviso] = useState("")

  if (consulta.loading) return <Loading mensagem="Carregando fabricantes…" />
  if (consulta.error)
    return <ErrorState error={consulta.error} onRetry={consulta.recarregar} />

  const fabricantes = consulta.data ?? []

  async function salvar(evento: FormEvent) {
    evento.preventDefault()
    if (!formulario) return
    setErroForm(null)
    setSalvando(true)
    try {
      const corpo: FabricanteRequest = {
        nome: formulario.nome.trim(),
        cnpj: formulario.cnpj?.trim() || undefined,
        email: formulario.email?.trim() || undefined,
        telefone: formulario.telefone?.trim() || undefined,
        ativo: formulario.ativo,
      }
      if (formulario.id) await api.atualizarFabricante(formulario.id, corpo)
      else await api.criarFabricante(corpo)
      setFormulario(null)
      setAviso("Fabricante salvo.")
      consulta.recarregar()
    } catch (erro) {
      setErroForm(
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

  async function confirmarExclusao() {
    if (!excluindo?.id) return
    setProcessando(true)
    setErroExclusao(null)
    try {
      await api.excluirFabricante(excluindo.id)
      setExcluindo(null)
      setAviso("Fabricante removido.")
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
      setProcessando(false)
    }
  }

  return (
    <div className="flex flex-col gap-5">
      <PageTitle
        titulo="Fabricantes"
        descricao="Cadastro dos fabricantes dos insertos industriais."
        acoes={
          gerente ? (
            <Button
              variant="primary"
              onClick={() => {
                setErroForm(null)
                setFormulario(novoFabricante())
              }}
            >
              + Novo fabricante
            </Button>
          ) : undefined
        }
      />

      {aviso && (
        <div className="rounded border border-success/40 bg-success/10 p-3 text-[13px] text-success">
          {aviso}
        </div>
      )}

      <Card>
        {fabricantes.length === 0 ? (
          <div className="p-4">
            <EmptyState mensagem="Nenhum fabricante cadastrado." />
          </div>
        ) : (
          <Tabela
            cabecalhos={[
              "Nome",
              "CNPJ",
              "E-mail",
              "Telefone",
              "Situação",
              "Ações",
            ]}
          >
            {fabricantes.map((fabricante) => (
              <tr
                key={fabricante.id}
                className="border-b border-border/50 last:border-0 hover:bg-secondary/40"
              >
                <td className="px-4 py-3 text-[13px] font-semibold text-foreground">
                  {fabricante.nome}
                </td>
                <td className="px-4 py-3 font-mono text-[12px] text-muted-foreground">
                  {fabricante.cnpj ?? "—"}
                </td>
                <td className="px-4 py-3 text-[12px] text-muted-foreground">
                  {fabricante.email ?? "—"}
                </td>
                <td className="px-4 py-3 font-mono text-[12px] text-muted-foreground">
                  {fabricante.telefone ?? "—"}
                </td>
                <td className="px-4 py-3">
                  <Badge tom={fabricante.ativo ? "sucesso" : "neutro"}>
                    {fabricante.ativo ? "Ativo" : "Inativo"}
                  </Badge>
                </td>
                <td className="px-4 py-3">
                  {gerente && (
                    <div className="flex gap-1.5">
                      <Button
                        className="px-2 py-1 text-[11px]"
                        onClick={() => {
                          setErroForm(null)
                          setFormulario({ ...fabricante })
                        }}
                      >
                        Editar
                      </Button>
                      <Button
                        variant="danger"
                        className="px-2 py-1 text-[11px]"
                        onClick={() => setExcluindo(fabricante)}
                      >
                        Excluir
                      </Button>
                    </div>
                  )}
                </td>
              </tr>
            ))}
          </Tabela>
        )}
      </Card>

      {formulario && (
        <Modal
          titulo={formulario.id ? "Editar fabricante" : "Novo fabricante"}
          onClose={() => setFormulario(null)}
        >
          <form onSubmit={salvar} className="space-y-4">
            <Field label="Nome" obrigatorio>
              <input
                className={inputClass}
                value={formulario.nome}
                minLength={2}
                maxLength={120}
                required
                onChange={(evento) =>
                  setFormulario({ ...formulario, nome: evento.target.value })
                }
              />
            </Field>
            <Field label="CNPJ" hint="Formato 00.000.000/0000-00">
              <input
                className={inputClass}
                value={formulario.cnpj ?? ""}
                maxLength={18}
                placeholder="00.000.000/0000-00"
                pattern="\d{2}\.\d{3}\.\d{3}/\d{4}-\d{2}"
                onChange={(evento) =>
                  setFormulario({
                    ...formulario,
                    cnpj: formatarCnpj(evento.target.value),
                  })
                }
              />
            </Field>
            <Field label="E-mail">
              <input
                className={inputClass}
                type="email"
                value={formulario.email ?? ""}
                onChange={(evento) =>
                  setFormulario({ ...formulario, email: evento.target.value })
                }
              />
            </Field>
            <Field label="Telefone">
              <input
                className={inputClass}
                value={formulario.telefone ?? ""}
                maxLength={20}
                onChange={(evento) =>
                  setFormulario({
                    ...formulario,
                    telefone: evento.target.value,
                  })
                }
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
              Ativo
            </label>
            <FormError error={erroForm} />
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

      {excluindo && (
        <ConfirmDialog
          titulo="Excluir fabricante"
          mensagem={`Confirma a exclusão de ${excluindo.nome}?`}
          onCancelar={() => setExcluindo(null)}
          onConfirmar={confirmarExclusao}
          carregando={processando}
        />
      )}
      {excluindo && erroExclusao && (
        <div className="fixed right-4 bottom-4 z-[60] max-w-sm">
          <ErrorState error={erroExclusao} />
        </div>
      )}
    </div>
  )
}
