import { api } from "../api/endpoints"
import {
  Badge,
  Card,
  EmptyState,
  ErrorState,
  Loading,
  PageTitle,
  Tabela,
} from "../components/ui"
import { useAsync } from "../hooks/useAsync"
import { formatarDataHora } from "../lib/format"

const tomAcao = {
  CRIAR: "sucesso",
  ALTERAR: "aviso",
  EXCLUIR: "perigo",
} as const

export default function AuditoriaPage() {
  const consulta = useAsync(() => api.listarAuditorias(), [])

  if (consulta.loading)
    return <Loading mensagem="Carregando log de auditoria…" />
  if (consulta.error)
    return <ErrorState error={consulta.error} onRetry={consulta.recarregar} />

  const registros = consulta.data ?? []

  return (
    <div className="flex flex-col gap-5">
      <PageTitle
        titulo="Log de auditoria"
        descricao="Registros automáticos de inclusão, alteração e exclusão. O histórico é somente leitura."
      />
      <Card>
        {registros.length === 0 ? (
          <div className="p-4">
            <EmptyState mensagem="Nenhum registro de auditoria." />
          </div>
        ) : (
          <Tabela
            cabecalhos={[
              "Data e hora",
              "Usuário",
              "Ação",
              "Recurso",
              "Detalhes",
            ]}
          >
            {registros.map((registro) => (
              <tr
                key={registro.id}
                className="border-b border-border/50 last:border-0 hover:bg-secondary/40"
              >
                <td className="px-4 py-3 font-mono text-[11px] text-muted-foreground whitespace-nowrap">
                  {formatarDataHora(registro.dataHora)}
                </td>
                <td className="px-4 py-3 text-[13px] text-foreground">
                  {registro.nomeUsuario ?? `ID ${registro.usuarioId}`}
                </td>
                <td className="px-4 py-3">
                  <Badge tom={tomAcao[registro.acao]}>{registro.acao}</Badge>
                </td>
                <td className="px-4 py-3 font-mono text-[12px] text-primary">
                  {registro.recurso}
                </td>
                <td className="px-4 py-3 text-[12px] text-muted-foreground">
                  {registro.detalhes ?? "—"}
                </td>
              </tr>
            ))}
          </Tabela>
        )}
      </Card>
    </div>
  )
}
