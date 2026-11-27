import { useState, type FormEvent } from "react"
import { api } from "../api/endpoints"
import { ApiError } from "../api/client"
import type { Perfil, Usuario, UsuarioRequest } from "../api/types"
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

type FormularioUsuario = UsuarioRequest & { id?: number }

const novoUsuario = (): FormularioUsuario => ({
  nome: "",
  email: "",
  senha: "",
  perfil: "OPERADOR",
  ativo: true,
})

export default function UsuariosPage() {
  const { usuario: usuarioLogado } = useAuth()
  const consulta = useAsync(() => api.listarUsuarios(), [])
  const [formulario, setFormulario] = useState<FormularioUsuario | null>(null)
  const [erroForm, setErroForm] = useState<ApiError | null>(null)
  const [salvando, setSalvando] = useState(false)
  const [excluindo, setExcluindo] = useState<Usuario | null>(null)
  const [erroExclusao, setErroExclusao] = useState<ApiError | null>(null)
  const [processando, setProcessando] = useState(false)
  const [aviso, setAviso] = useState("")

  if (consulta.loading) return <Loading mensagem="Carregando usuários…" />
  if (consulta.error)
    return <ErrorState error={consulta.error} onRetry={consulta.recarregar} />

  const usuarios = consulta.data ?? []

  async function salvar(evento: FormEvent) {
    evento.preventDefault()
    if (!formulario) return
    setErroForm(null)
    setSalvando(true)
    try {
      await api.criarUsuario({
        nome: formulario.nome.trim(),
        email: formulario.email.trim(),
        senha: formulario.senha,
        perfil: formulario.perfil,
        ativo: formulario.ativo,
      })
      setFormulario(null)
      setAviso("Usuário criado.")
      consulta.recarregar()
    } catch (erro) {
      setErroForm(
        erro instanceof ApiError
          ? erro
          : new ApiError(0, {
              status: 0,
              erro: "Erro",
              mensagem: "Não foi possível criar o usuário.",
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
      await api.excluirUsuario(excluindo.id)
      setExcluindo(null)
      setAviso("Usuário removido.")
      consulta.recarregar()
    } catch (erro) {
      setErroExclusao(
        erro instanceof ApiError
          ? erro
          : new ApiError(0, {
              status: 0,
              erro: "Erro",
              mensagem: "Não foi possível remover.",
            }),
      )
    } finally {
      setProcessando(false)
    }
  }

  return (
    <div className="flex flex-col gap-5">
      <PageTitle
        titulo="Usuários"
        descricao="Criação de contas e atribuição de perfis. Não existe cadastro público."
        acoes={
          <Button
            variant="primary"
            onClick={() => {
              setErroForm(null)
              setFormulario(novoUsuario())
            }}
          >
            + Novo usuário
          </Button>
        }
      />

      {aviso && (
        <div className="rounded border border-success/40 bg-success/10 p-3 text-[13px] text-success">
          {aviso}
        </div>
      )}

      <div className="rounded border border-warning/40 bg-warning/5 p-3 text-[12px] text-warning">
        A senha é enviada apenas na criação e nunca é exibida ou armazenada pelo
        front-end.
      </div>

      <Card>
        {usuarios.length === 0 ? (
          <div className="p-4">
            <EmptyState mensagem="Nenhum usuário cadastrado." />
          </div>
        ) : (
          <Tabela
            cabecalhos={["Nome", "E-mail", "Perfil", "Situação", "Ações"]}
          >
            {usuarios.map((usuario) => (
              <tr
                key={usuario.id}
                className="border-b border-border/50 last:border-0 hover:bg-secondary/40"
              >
                <td className="px-4 py-3 text-[13px] font-semibold text-foreground">
                  {usuario.nome}
                </td>
                <td className="px-4 py-3 text-[12px] text-muted-foreground">
                  {usuario.email}
                </td>
                <td className="px-4 py-3">
                  <Badge tom={usuario.perfil === "GERENTE" ? "info" : "neutro"}>
                    {usuario.perfil}
                  </Badge>
                </td>
                <td className="px-4 py-3">
                  <Badge tom={usuario.ativo ? "sucesso" : "neutro"}>
                    {usuario.ativo ? "Ativo" : "Inativo"}
                  </Badge>
                </td>
                <td className="px-4 py-3">
                  {usuario.id !== usuarioLogado?.id && (
                    <Button
                      variant="danger"
                      className="px-2 py-1 text-[11px]"
                      onClick={() => setExcluindo(usuario)}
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
        <Modal titulo="Novo usuário" onClose={() => setFormulario(null)}>
          <form onSubmit={salvar} className="space-y-4">
            <Field label="Nome" obrigatorio>
              <input
                className={inputClass}
                value={formulario.nome}
                minLength={3}
                maxLength={120}
                required
                onChange={(evento) =>
                  setFormulario({ ...formulario, nome: evento.target.value })
                }
              />
            </Field>
            <Field label="E-mail" obrigatorio>
              <input
                className={inputClass}
                type="email"
                value={formulario.email}
                required
                onChange={(evento) =>
                  setFormulario({ ...formulario, email: evento.target.value })
                }
              />
            </Field>
            <Field label="Senha" obrigatorio hint="Mínimo de 6 caracteres">
              <input
                className={inputClass}
                type="password"
                value={formulario.senha ?? ""}
                minLength={6}
                required
                autoComplete="new-password"
                onChange={(evento) =>
                  setFormulario({ ...formulario, senha: evento.target.value })
                }
              />
            </Field>
            <Field label="Perfil" obrigatorio>
              <select
                className={inputClass}
                value={formulario.perfil}
                onChange={(evento) =>
                  setFormulario({
                    ...formulario,
                    perfil: evento.target.value as Perfil,
                  })
                }
              >
                <option value="OPERADOR">Operador</option>
                <option value="GERENTE">Gerente</option>
              </select>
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
          titulo="Excluir usuário"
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
