export function formatarCnpj(valor: string) {
  const digitos = valor.replace(/\D/g, "").slice(0, 14)
  return digitos
    .replace(/^(\d{2})(\d)/, "$1.$2")
    .replace(/^(\d{2})\.(\d{3})(\d)/, "$1.$2.$3")
    .replace(/\.(\d{3})(\d)/, ".$1/$2")
    .replace(/(\d{4})(\d)/, "$1-$2")
}

export function formatarDataHora(valor?: string) {
  if (!valor) return "—"
  const data = new Date(valor)
  if (Number.isNaN(data.getTime())) return valor
  return data.toLocaleString("pt-BR", {
    day: "2-digit",
    month: "2-digit",
    year: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  })
}

export function dataLocalParaIso(valor: string) {
  if (!valor) return undefined
  const data = new Date(valor)
  return Number.isNaN(data.getTime()) ? undefined : data.toISOString()
}

export function hojeIso() {
  const agora = new Date()
  const inicio = new Date(agora)
  inicio.setHours(0, 0, 0, 0)
  return { inicio: inicio.toISOString(), fim: agora.toISOString() }
}

export function baixarCsv(
  nomeArquivo: string,
  linhas: (string | number | undefined)[][],
) {
  const conteudo = linhas
    .map((linha) =>
      linha
        .map((celula) => {
          const texto =
            celula === undefined || celula === null ? "" : String(celula)
          return `"${texto.replace(/"/g, '""')}"`
        })
        .join(";"),
    )
    .join("\r\n")

  const blob = new Blob([`\uFEFF${conteudo}`], {
    type: "text/csv;charset=utf-8;",
  })
  const url = URL.createObjectURL(blob)
  const link = document.createElement("a")
  link.href = url
  link.download = nomeArquivo
  link.click()
  URL.revokeObjectURL(url)
}
