import type { ButtonHTMLAttributes, ReactNode } from "react"
import type { ApiError } from "../api/client"

export function PageTitle({
  titulo,
  descricao,
  acoes,
}: {
  titulo: string
  descricao?: string
  acoes?: ReactNode
}) {
  return (
    <div className="mb-6 flex flex-wrap items-start justify-between gap-4">
      <div>
        <h1 className="m-0 text-lg font-bold text-foreground">{titulo}</h1>
        {descricao && (
          <p className="mt-1 mb-0 text-[13px] text-muted-foreground">
            {descricao}
          </p>
        )}
      </div>
      {acoes && <div className="flex flex-wrap gap-2">{acoes}</div>}
    </div>
  )
}

export function Card({
  children,
  className = "",
}: {
  children: ReactNode
  className?: string
}) {
  return (
    <div className={`rounded border border-border bg-card ${className}`}>
      {children}
    </div>
  )
}

type ButtonProps = ButtonHTMLAttributes<HTMLButtonElement> & {
  variant?: "primary" | "secondary" | "danger" | "ghost"
}

const variantes: Record<NonNullable<ButtonProps["variant"]>, string> = {
  primary: "border border-primary bg-primary text-white hover:opacity-90",
  secondary:
    "border border-border bg-transparent text-foreground hover:bg-secondary",
  danger: "border border-danger bg-transparent text-danger hover:bg-danger/10",
  ghost:
    "border border-transparent bg-transparent text-muted-foreground hover:bg-secondary hover:text-foreground",
}

export function Button({
  variant = "secondary",
  className = "",
  ...props
}: ButtonProps) {
  return (
    <button
      {...props}
      className={`inline-flex items-center justify-center gap-2 rounded px-4 py-2 text-[13px] font-semibold transition-colors disabled:cursor-not-allowed disabled:opacity-50 ${variantes[variant]} ${className}`}
    />
  )
}

type Tom = "neutro" | "sucesso" | "aviso" | "perigo" | "info"

const tons: Record<Tom, string> = {
  neutro: "border-border bg-secondary text-muted-foreground",
  sucesso: "border-success/40 bg-success/10 text-success",
  aviso: "border-warning/40 bg-warning/10 text-warning",
  perigo: "border-danger/40 bg-danger/10 text-danger",
  info: "border-primary/40 bg-primary/10 text-primary",
}

export function Badge({
  children,
  tom = "neutro",
}: {
  children: ReactNode
  tom?: Tom
}) {
  return (
    <span
      className={`inline-block whitespace-nowrap rounded border px-2 py-1 font-mono text-[10px] font-semibold uppercase tracking-wide ${tons[tom]}`}
    >
      {children}
    </span>
  )
}

export function Loading({ mensagem = "Carregando…" }: { mensagem?: string }) {
  return (
    <div className="flex items-center justify-center gap-3 rounded border border-border bg-card p-10 text-[13px] text-muted-foreground">
      <span className="h-3 w-3 animate-pulse rounded-full bg-primary" />
      {mensagem}
    </div>
  )
}

export function EmptyState({ mensagem }: { mensagem: string }) {
  return (
    <div className="rounded border border-dashed border-border bg-card p-10 text-center text-[13px] text-muted-foreground">
      {mensagem}
    </div>
  )
}

export function ErrorState({
  error,
  onRetry,
}: {
  error: ApiError
  onRetry?: () => void
}) {
  return (
    <div className="rounded border border-danger/40 bg-danger/5 p-5 text-[13px]">
      <p className="m-0 font-semibold text-danger">
        Não foi possível carregar os dados
      </p>
      <p className="mb-0 mt-2 text-foreground">{error.message}</p>
      {error.validacoes.length > 0 && (
        <ul className="mt-2 list-inside list-disc text-muted-foreground">
          {error.validacoes.map((validacao, indice) => (
            <li key={`${validacao.campo ?? "campo"}-${indice}`}>
              {validacao.campo ? `${validacao.campo}: ` : ""}
              {validacao.mensagem}
            </li>
          ))}
        </ul>
      )}
      {onRetry && (
        <Button className="mt-4" onClick={onRetry}>
          Tentar novamente
        </Button>
      )}
    </div>
  )
}

export function Field({
  label,
  children,
  obrigatorio,
  hint,
  erro,
}: {
  label: string
  children: ReactNode
  obrigatorio?: boolean
  hint?: string
  erro?: string
}) {
  return (
    <label className="block">
      <span className="mb-1.5 block text-[11px] font-semibold tracking-wide text-muted-foreground uppercase">
        {label}
        {obrigatorio && <span className="ml-1 text-danger">*</span>}
      </span>
      {children}
      {erro && (
        <span className="mt-1 block text-[11px] text-danger">{erro}</span>
      )}
      {!erro && hint && (
        <span className="mt-1 block text-[11px] text-muted-foreground">
          {hint}
        </span>
      )}
    </label>
  )
}

export const inputClass =
  "w-full rounded border border-border bg-secondary px-3 py-2 font-mono text-[13px] text-foreground outline-none placeholder:text-muted-foreground/60 focus:border-primary focus:ring-1 focus:ring-primary"

export function Modal({
  titulo,
  onClose,
  children,
  largura = "max-w-lg",
}: {
  titulo: string
  onClose: () => void
  children: ReactNode
  largura?: string
}) {
  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/70 p-4"
      onClick={onClose}
    >
      <div
        role="dialog"
        aria-modal="true"
        aria-label={titulo}
        className={`w-full ${largura} max-h-[90vh] overflow-auto rounded border border-border bg-card p-6`}
        onClick={(evento) => evento.stopPropagation()}
      >
        <div className="mb-5 flex items-center justify-between gap-4">
          <h2 className="m-0 text-base font-bold text-foreground">{titulo}</h2>
          <Button
            variant="ghost"
            className="px-2 py-1"
            onClick={onClose}
            aria-label="Fechar"
          >
            ✕
          </Button>
        </div>
        {children}
      </div>
    </div>
  )
}

export function ConfirmDialog({
  titulo,
  mensagem,
  onConfirmar,
  onCancelar,
  carregando,
}: {
  titulo: string
  mensagem: string
  onConfirmar: () => void
  onCancelar: () => void
  carregando?: boolean
}) {
  return (
    <Modal titulo={titulo} onClose={onCancelar} largura="max-w-md">
      <p className="m-0 text-[13px] text-foreground">{mensagem}</p>
      <div className="mt-6 flex justify-end gap-2">
        <Button onClick={onCancelar}>Cancelar</Button>
        <Button variant="danger" onClick={onConfirmar} disabled={carregando}>
          {carregando ? "Excluindo…" : "Confirmar exclusão"}
        </Button>
      </div>
    </Modal>
  )
}

export function FormError({ error }: { error?: ApiError | null }) {
  if (!error) return null
  return (
    <div className="rounded border border-danger/40 bg-danger/10 p-3 text-[12px] text-danger">
      <p className="m-0 font-semibold">{error.message}</p>
      {error.validacoes.length > 0 && (
        <ul className="mb-0 mt-2 list-inside list-disc">
          {error.validacoes.map((validacao, indice) => (
            <li key={`${validacao.campo ?? "campo"}-${indice}`}>
              {validacao.campo ? `${validacao.campo}: ` : ""}
              {validacao.mensagem}
            </li>
          ))}
        </ul>
      )}
    </div>
  )
}

export function Tabela({
  cabecalhos,
  children,
}: {
  cabecalhos: string[]
  children: ReactNode
}) {
  return (
    <div className="overflow-x-auto">
      <table className="w-full border-collapse text-left">
        <thead>
          <tr className="bg-secondary/50">
            {cabecalhos.map((cabecalho) => (
              <th
                key={cabecalho}
                className="border-b border-border px-4 py-2.5 font-mono text-[10px] font-semibold tracking-wide text-muted-foreground uppercase whitespace-nowrap"
              >
                {cabecalho}
              </th>
            ))}
          </tr>
        </thead>
        <tbody>{children}</tbody>
      </table>
    </div>
  )
}

export function LinhaVazia({
  colunas,
  mensagem,
}: {
  colunas: number
  mensagem: string
}) {
  return (
    <tr>
      <td
        colSpan={colunas}
        className="px-4 py-10 text-center text-[13px] text-muted-foreground"
      >
        {mensagem}
      </td>
    </tr>
  )
}
