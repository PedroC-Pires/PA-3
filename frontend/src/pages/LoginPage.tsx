import { useState, type FormEvent } from "react"
import { useAuth } from "../auth/AuthContext"
import { ApiError } from "../api/client"
import { irPara } from "../routes"
import { Button, Field, FormError, inputClass } from "../components/ui"

export default function LoginPage() {
  const { login } = useAuth()
  const [email, setEmail] = useState("")
  const [senha, setSenha] = useState("")
  const [erro, setErro] = useState<ApiError | null>(null)
  const [enviando, setEnviando] = useState(false)

  async function enviar(evento: FormEvent) {
    evento.preventDefault()
    setErro(null)
    setEnviando(true)
    try {
      await login(email, senha)
      irPara("dashboard")
    } catch (err) {
      setErro(
        err instanceof ApiError
          ? err
          : new ApiError(0, {
              status: 0,
              erro: "Erro inesperado",
              mensagem: "Não foi possível entrar. Tente novamente.",
            }),
      )
    } finally {
      setEnviando(false)
    }
  }

  return (
    <div className="flex min-h-full items-center justify-center bg-background p-4">
      <div className="w-full max-w-md">
        <div className="mb-8 text-center">
          <div className="mx-auto mb-4 flex h-12 w-12 items-center justify-center rounded bg-primary font-mono text-lg font-bold text-white">
            D
          </div>
          <h1 className="m-0 text-xl font-bold text-foreground">
            DDA Metalúrgica
          </h1>
          <p className="mt-1 mb-0 text-[13px] text-muted-foreground">
            Sistema de Gestão de Estoque de Pastilhas
          </p>
        </div>

        <form
          onSubmit={enviar}
          className="rounded border border-border bg-card p-6"
        >
          <h2 className="m-0 mb-5 text-base font-bold text-foreground">
            Acessar o sistema
          </h2>
          <div className="space-y-4">
            <Field label="E-mail" obrigatorio>
              <input
                className={inputClass}
                type="email"
                autoComplete="username"
                value={email}
                onChange={(evento) => setEmail(evento.target.value)}
                placeholder="nome@empresa.com"
                required
              />
            </Field>
            <Field label="Senha" obrigatorio>
              <input
                className={inputClass}
                type="password"
                autoComplete="current-password"
                value={senha}
                onChange={(evento) => setSenha(evento.target.value)}
                placeholder="••••••"
                minLength={6}
                required
              />
            </Field>
            <FormError error={erro} />
            <Button
              type="submit"
              variant="primary"
              className="w-full"
              disabled={enviando}
            >
              {enviando ? "Entrando…" : "Entrar"}
            </Button>
          </div>
          <p className="mb-0 mt-5 text-center text-[11px] text-muted-foreground">
            Contas são criadas apenas pelo Gerente/Administrador.
          </p>
        </form>
      </div>
    </div>
  )
}
