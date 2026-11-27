import type { ErroApi } from "./types"

const BASE_URL = (import.meta.env.VITE_API_BASE_URL || "/api/v1").replace(
  /\/$/,
  "",
)

let authToken: string | null = null

export function setAuthToken(token: string | null) {
  authToken = token
}

export class ApiError extends Error {
  readonly status: number
  readonly payload: ErroApi

  constructor(status: number, payload: ErroApi) {
    super(payload.mensagem)
    this.name = "ApiError"
    this.status = status
    this.payload = payload
  }

  get validacoes() {
    return this.payload.validacoes ?? []
  }
}

type RequestOptions = {
  method?: "GET" | "POST" | "PUT" | "PATCH" | "DELETE"
  body?: unknown
  params?: Record<string, string | number | boolean | undefined | null>
  auth?: boolean
}

function buildUrl(path: string, params?: RequestOptions["params"]) {
  const url = new URL(`${BASE_URL}${path}`, window.location.origin)

  if (params) {
    for (const [key, value] of Object.entries(params)) {
      if (value === undefined || value === null || value === "") continue
      url.searchParams.set(key, String(value))
    }
  }

  return url.toString()
}

export async function request<T>(
  path: string,
  options: RequestOptions = {},
): Promise<T> {
  const headers: Record<string, string> = { Accept: "application/json" }

  if (options.body !== undefined) {
    headers["Content-Type"] = "application/json"
  }

  if (options.auth !== false && authToken) {
    headers.Authorization = `Bearer ${authToken}`
  }

  let response: Response
  try {
    response = await fetch(buildUrl(path, options.params), {
      method: options.method ?? "GET",
      headers,
      body:
        options.body === undefined ? undefined : JSON.stringify(options.body),
    })
  } catch {
    throw new ApiError(0, {
      status: 0,
      erro: "Erro de conexão",
      mensagem:
        "Não foi possível conectar à API. Verifique se o servidor está disponível.",
    })
  }

  const text = await response.text()
  let payload: unknown = null
  if (text) {
    try {
      payload = JSON.parse(text)
    } catch {
      payload = null
    }
  }

  if (!response.ok) {
    const body = (payload ?? {}) as Partial<ErroApi>
    const fallback: ErroApi = {
      status: response.status,
      erro: response.statusText || "Erro na requisição",
      mensagem:
        response.status === 401
          ? "Sessão expirada ou credenciais inválidas."
          : response.status === 403
            ? "Você não tem permissão para realizar esta operação."
            : "Não foi possível concluir a operação.",
      validacoes: body.validacoes,
    }

    const error = new ApiError(response.status, {
      ...fallback,
      ...body,
      status: response.status,
    })
    if (response.status === 401 && options.auth !== false) {
      window.dispatchEvent(new CustomEvent("dda:unauthorized"))
    }
    throw error
  }

  if (response.status === 204) {
    return undefined as T
  }

  return payload as T
}
