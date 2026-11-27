import { useEffect, useState, type DependencyList } from "react"
import { ApiError } from "../api/client"

type Estado<T,> = {
  data?: T
  error?: ApiError
  loading: boolean
}

export function useAsync<T>(factory: () => Promise<T>, deps: DependencyList) {
  const [estado, setEstado] = useState<Estado<T>>({ loading: true })
  const [versao, setVersao] = useState(0)

  useEffect(() => {
    let ativo = true
    setEstado({ loading: true })

    factory()
      .then((data) => {
        if (ativo) setEstado({ data, loading: false })
      })
      .catch((erro: unknown) => {
        if (!ativo) return
        const apiError =
          erro instanceof ApiError
            ? erro
            : new ApiError(0, {
                status: 0,
                erro: "Erro inesperado",
                mensagem:
                  erro instanceof Error ? erro.message : "Erro inesperado.",
              })
        setEstado({ error: apiError, loading: false })
      })

    return () => {
      ativo = false
    }
  }, [...deps, versao])

  return {
    ...estado,
    recarregar: () => setVersao((v) => v + 1),
    definirDados: (data: T | undefined) =>
      setEstado((anterior) => ({ ...anterior, data })),
  }
}
