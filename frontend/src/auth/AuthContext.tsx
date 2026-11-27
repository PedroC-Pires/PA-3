import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
  type ReactNode,
} from "react"
import { api } from "../api/endpoints"
import { setAuthToken } from "../api/client"
import type { Usuario } from "../api/types"

type AuthState = {
  token: string | null
  usuario: Usuario | null
}

type AuthContextValue = AuthState & {
  autenticado: boolean
  gerente: boolean
  login: (email: string, senha: string) => Promise<void>
  logout: () => void
}

const AuthContext = createContext<AuthContextValue | null>(null)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [state, setState] = useState<AuthState>({ token: null, usuario: null })

  const logout = useCallback(() => {
    setAuthToken(null)
    setState({ token: null, usuario: null })
  }, [])

  const login = useCallback(async (email: string, senha: string) => {
    const resposta = await api.login({ email, senha })
    setAuthToken(resposta.token)
    setState({ token: resposta.token, usuario: resposta.usuario })
  }, [])

  useEffect(() => {
    const aoDesautorizar = () => logout()
    window.addEventListener("dda:unauthorized", aoDesautorizar)
    return () => window.removeEventListener("dda:unauthorized", aoDesautorizar)
  }, [logout])

  const valor = useMemo<AuthContextValue>(
    () => ({
      ...state,
      autenticado: Boolean(state.token && state.usuario),
      gerente: state.usuario?.perfil === "GERENTE",
      login,
      logout,
    }),
    [state, login, logout],
  )

  return <AuthContext.Provider value={valor}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const contexto = useContext(AuthContext)
  if (!contexto)
    throw new Error("useAuth deve ser usado dentro de AuthProvider")
  return contexto
}
