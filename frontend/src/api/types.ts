export type Perfil = "GERENTE" | "OPERADOR"
export type TipoMovimentacao = "ENTRADA" | "SAIDA" | "AJUSTE"
export type MotivoAjuste = "AVARIA" | "PERDA" | "ERRO_DE_CONTAGEM" | "OUTRO"
export type SentidoAjuste = "CREDITO" | "DEBITO"
export type SituacaoSaldo = "OK" | "ABAIXO_DO_MINIMO" | "ZERADO"
export type SituacaoAlerta = "ABAIXO_DO_MINIMO" | "ZERADO"

export interface ValidacaoCampo {
  campo?: string
  mensagem?: string
}

export interface ErroApi {
  timestamp?: string
  status?: number
  erro?: string
  mensagem: string
  validacoes?: ValidacaoCampo[]
}

export interface UsuarioResponse {
  id: number
  nome: string
  email: string
  perfil: Perfil
  ativo: boolean
}

export interface UsuarioRequest {
  nome: string
  email: string
  senha: string
  perfil: Perfil
  ativo?: boolean
}

export type Usuario = UsuarioResponse

export interface LoginRequest {
  email: string
  senha: string
}

export interface LoginResponse {
  token: string
  tipo?: string
  /** Segundos até a expiração do token. */
  expiraEm?: number
  usuario: UsuarioResponse
}

export interface FabricanteRequest {
  nome: string
  cnpj?: string
  email?: string
  telefone?: string
  ativo?: boolean
}

export interface FabricanteResponse extends FabricanteRequest {
  id: number
  ativo: boolean
}

export type Fabricante = FabricanteResponse

export interface FornecedorRequest {
  nome: string
  cnpj?: string
  email?: string
  telefone?: string
  endereco?: string
  ativo?: boolean
}

export interface FornecedorResponse extends FornecedorRequest {
  id: number
  ativo: boolean
}

export type Fornecedor = FornecedorResponse

export interface PastilhaRequest {
  codigo: string
  descricao: string
  fabricanteId: number
  aplicacao?: string
  estoqueMinimo: number
  ativo?: boolean
}

export interface PastilhaResponse extends PastilhaRequest {
  id: number
  saldoAtual?: number
  ativo: boolean
}

export type Pastilha = PastilhaResponse

export interface EstoqueMinimoRequest {
  estoqueMinimo: number
}

export interface SaldoPastilha {
  pastilhaId: number
  codigo?: string
  descricao?: string
  saldoAtual: number
  situacao: SituacaoSaldo
}

export interface MovimentacaoRequest {
  pastilhaId: number
  tipo: TipoMovimentacao
  quantidade: number
  motivo?: string
  motivoAjuste?: MotivoAjuste
  sentido?: SentidoAjuste
  fornecedorId?: number
}

export interface MovimentacaoResponse {
  id: number
  pastilhaId: number
  codigoPastilha?: string
  tipo: TipoMovimentacao
  quantidade: number
  motivo?: string
  motivoAjuste?: MotivoAjuste
  sentido?: SentidoAjuste
  fornecedorId?: number
  saldoAposMovimentacao?: number
  dataHora?: string
  usuarioId?: number
  nomeUsuario?: string
}

export type Movimentacao = MovimentacaoResponse

export interface AlertaEstoque {
  pastilhaId: number
  codigo: string
  descricao?: string
  saldoAtual: number
  estoqueMinimo: number
  quantidadeFaltante?: number
  situacao: SituacaoAlerta
}

export interface RelatorioConsumo {
  pastilhaId: number
  codigo?: string
  descricao?: string
  quantidadeConsumida: number
  dataInicio?: string
  dataFim?: string
}

export interface RelatorioReposicao {
  pastilhaId: number
  codigo?: string
  descricao?: string
  saldoAtual: number
  estoqueMinimo: number
  quantidadeReposicao: number
}

export interface Auditoria {
  id?: number
  dataHora: string
  usuarioId: number
  nomeUsuario?: string
  acao: "CRIAR" | "ALTERAR" | "EXCLUIR"
  recurso: string
  detalhes?: string
}

export type FiltrosPastilha = {
  codigo?: string
  fabricanteId?: number
  abaixoDoMinimo?: boolean
}

export type FiltrosMovimentacao = {
  pastilhaId?: number
  tipo?: TipoMovimentacao
  dataInicio?: string
  dataFim?: string
}
