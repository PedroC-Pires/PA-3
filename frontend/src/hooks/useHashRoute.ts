import { useEffect, useState } from "react"
import { ROTA_PADRAO, ehRota, type Rota } from "../routes"

export type RotaAtual = {
  rota: Rota
  params: Record<string, string>
}

function lerHash(): RotaAtual {
  const bruto = window.location.hash.replace(/^#\/?/, "")
  const [caminho, consulta = ""] = bruto.split("?")
  const params = Object.fromEntries(new URLSearchParams(consulta).entries())
  return {
    rota: ehRota(caminho) ? caminho : ROTA_PADRAO,
    params,
  }
}

export function useHashRoute() {
  const [atual, setAtual] = useState<RotaAtual>(lerHash)

  useEffect(() => {
    const aoMudar = () => setAtual(lerHash())
    window.addEventListener("hashchange", aoMudar)
    if (!window.location.hash) window.location.hash = `#/${ROTA_PADRAO}`
    return () => window.removeEventListener("hashchange", aoMudar)
  }, [])

  return atual
}
