import { useState, type FormEvent } from "react"
import { api } from "../api/endpoints"
import { ApiError } from "../api/client"
import type { Fornecedor, FornecedorRequest } from "../api/types"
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

type FormularioFornecedor = FornecedorRequest & { id?: number }

const novoFornecedor = (): FormularioFornecedor => ({
  nome: "",
  cnpj: "",
  email: "",
  telefone: "",
  endereco: "",
  ativo: true,
})

export default function FornecedoresPage() {
  const { gerente } = useAuth()
  const consulta = useAsync(() => api.listarFornecedores(), [])
  const [formulario, setFormulario] = useState<FormularioFornecedor | null>(null)
  const [erroForm, setErroForm] = useState<ApiError | null>(null)
  const [salvando, setSalvando] = useState(false)
  const [excluindo, setExcluindo] = useState<Fornecedor | null>(null)
  const [erroExclusao, setErroExclusao] = useState<ApiError | null>(null)
  const [processando, setProcessando] = useState(false)
  const [aviso, setAviso] = useState("")

  if (consulta.loading) return <Loading mensagem="Carregando fornecedores…" />
  if (consulta.error)
    return <ErrorState error={consulta.error} onRetry={consulta.recarregar} />

  const fornecedores = consulta.data ?? []

  async function salvar(evento: FormEvent) {
    evento.preventDefault()
    if (!formulario) return
    setErroForm(null)
    setSalvando(true)
    try {
      await api.criarFornecedor({
        nome: formulario.nome.trim(),
        cnpj: formulario.cnpj?.trim() || undefined,
        email: formulario.email?.trim() || undefined,
        telefone: formulario.telefone?.trim() || undefined,
        endereco: formulario.endereco?.trim() || undefined,
        ativo: formulario.ativo,
      })
      setFormulario(null)
      setAviso("Fornecedor cadastrado.")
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
      await api.excluirFornecedor(excluindo.id)
      setExcluindo(null)
      setAviso("Fornecedor removido.")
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
        titulo="Fornecedores"
        descricao="Cadastro dos fornecedores. O contrato da API não prevê edição, apenas inclusão e exclusão."
        acoes={
          gerente ? (
            <Button
              variant="primary"
              onClick={() => {
                setErroForm(null)
                setFormulario(novoFornecedor())
              }}
            >
              + Novo fornecedor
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
        {fornecedores.length === 0 ? (
          <div className="p-4">
            <EmptyState mensagem="Nenhum fornecedor cadastrado." />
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
            {fornecedores.map((fornecedor) => (
              <tr
                key={fornecedor.id}
                className="border-b border-border/50 last:border-0 hover:bg-secondary/40"
              >
                <td className="px-4 py-3 text-[13px] font-semibold text-foreground">
                  {fornecedor.nome}
                </td>
                <td className="px-4 py-3 font-mono text-[12px] text-muted-foreground">
                  {fornecedor.cnpj ?? "—"}
                </td>
                <td className="px-4 py-3 text-[12px] text-muted-foreground">
                  {fornecedor.email ?? "—"}
                </td>
                <td className="px-4 py-3 font-mono text-[12px] text-muted-foreground">
                  {fornecedor.telefone ?? "—"}
                </td>
                <td className="px-4 py-3">
                  <Badge tom={fornecedor.ativo ? "sucesso" : "neutro"}>
                    {fornecedor.ativo ? "Ativo" : "Inativo"}
                  </Badge>
                </td>
                <td className="px-4 py-3">
                  {gerente && (
                    <Button
                      variant="danger"
                      className="px-2 py-1 text-[11px]"
                      onClick={() => setExcluindo(fornecedor)}
                    >
                      Excluir
                    </Button>
                  )}
                </td>
              </tr>
            ))}
          </Tabela>
        )}
      </Card>

      {formulario && (
        <Modal titulo="Novo fornecedor" onClose={() => setFormulario(null)}>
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
            <Field label="Endereço">
              <input
                className={inputClass}
                value={formulario.endereco ?? ""}
                maxLength={255}
                onChange={(evento) =>
                  setFormulario({
                    ...formulario,
                    endereco: evento.target.value,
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
          titulo="Excluir fornecedor"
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
