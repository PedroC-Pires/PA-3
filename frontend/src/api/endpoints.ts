import { request } from "./client"
import type {
  AlertaEstoque,
  Auditoria,
  EstoqueMinimoRequest,
  Fabricante,
  FabricanteRequest,
  FiltrosMovimentacao,
  FiltrosPastilha,
  Fornecedor,
  FornecedorRequest,
  LoginRequest,
  LoginResponse,
  Movimentacao,
  MovimentacaoRequest,
  Pastilha,
  PastilhaRequest,
  RelatorioConsumo,
  RelatorioReposicao,
  SaldoPastilha,
  Usuario,
  UsuarioRequest,
} from "./types"

export const api = {
  login: (body: LoginRequest) =>
    request<LoginResponse>("/auth/login", {
      method: "POST",
      body,
      auth: false,
    }),

  listarUsuarios: () => request<Usuario[]>("/usuarios"),
  criarUsuario: (body: UsuarioRequest) =>
    request<Usuario>("/usuarios", { method: "POST", body }),
  excluirUsuario: (id: number) =>
    request<void>(`/usuarios/${id}`, { method: "DELETE" }),

  listarFabricantes: () => request<Fabricante[]>("/fabricantes"),
  criarFabricante: (body: FabricanteRequest) =>
    request<Fabricante>("/fabricantes", { method: "POST", body }),
  atualizarFabricante: (id: number, body: FabricanteRequest) =>
    request<Fabricante>(`/fabricantes/${id}`, { method: "PUT", body }),
  excluirFabricante: (id: number) =>
    request<void>(`/fabricantes/${id}`, { method: "DELETE" }),

  listarFornecedores: () => request<Fornecedor[]>("/fornecedores"),
  criarFornecedor: (body: FornecedorRequest) =>
    request<Fornecedor>("/fornecedores", { method: "POST", body }),
  excluirFornecedor: (id: number) =>
    request<void>(`/fornecedores/${id}`, { method: "DELETE" }),

  listarPastilhas: (filtros?: FiltrosPastilha) =>
    request<Pastilha[]>("/pastilhas", { params: filtros }),
  buscarPastilha: (id: number) => request<Pastilha>(`/pastilhas/${id}`),
  criarPastilha: (body: PastilhaRequest) =>
    request<Pastilha>("/pastilhas", { method: "POST", body }),
  atualizarPastilha: (id: number, body: PastilhaRequest) =>
    request<Pastilha>(`/pastilhas/${id}`, { method: "PUT", body }),
  excluirPastilha: (id: number) =>
    request<void>(`/pastilhas/${id}`, { method: "DELETE" }),
  consultarSaldo: (id: number) =>
    request<SaldoPastilha>(`/pastilhas/${id}/saldo`),
  alterarEstoqueMinimo: (id: number, body: EstoqueMinimoRequest) =>
    request<Pastilha>(`/pastilhas/${id}/estoque-minimo`, {
      method: "PATCH",
      body,
    }),

  listarMovimentacoes: (filtros?: FiltrosMovimentacao) =>
    request<Movimentacao[]>("/movimentacoes", { params: filtros }),
  registrarMovimentacao: (body: MovimentacaoRequest) =>
    request<Movimentacao>("/movimentacoes", { method: "POST", body }),

  listarAlertas: () => request<AlertaEstoque[]>("/alertas"),

  relatorioConsumo: (dataInicio: string, dataFim: string) =>
    request<RelatorioConsumo[]>("/relatorios/consumo", {
      params: { dataInicio, dataFim },
    }),
  relatorioReposicao: () =>
    request<RelatorioReposicao[]>("/relatorios/reposicao"),
  relatorioMovimentacoes: (
    dataInicio: string,
    dataFim: string,
    pastilhaId?: number,
  ) =>
    request<Movimentacao[]>("/relatorios/movimentacoes", {
      params: { dataInicio, dataFim, pastilhaId },
    }),

  listarAuditorias: () => request<Auditoria[]>("/auditorias"),
}
