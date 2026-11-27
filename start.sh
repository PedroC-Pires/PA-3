#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"

if [[ "${1:-}" == "backend" ]]; then
  cd "$ROOT/backend"
  exec bash ./mvnw spring-boot:run
fi

if [[ "${1:-}" == "frontend" ]]; then
  cd "$ROOT/frontend"
  exec npm run dev
fi

if [[ $# -gt 0 ]]; then
  echo "Uso: $0" >&2
  exit 1
fi

if [[ ! -f "$ROOT/backend/mvnw" ]]; then
  echo "Maven Wrapper nao encontrado em: $ROOT/backend" >&2
  exit 1
fi

if [[ ! -f "$ROOT/frontend/package.json" ]]; then
  echo "package.json nao encontrado em: $ROOT/frontend" >&2
  exit 1
fi

cmd_backend="cd $(printf '%q' "$ROOT/backend") && bash $(printf '%q' "$ROOT/start.sh") backend; exec bash"
cmd_frontend="cd $(printf '%q' "$ROOT/frontend") && bash $(printf '%q' "$ROOT/start.sh") frontend; exec bash"

launch_gnome() {
  gnome-terminal --title="$1" -- bash -lc "$2"
}

launch_konsole() {
  konsole --new-tab -p tabtitle="$1" -e bash -lc "$2"
}

launch_xfce() {
  xfce4-terminal --title="$1" -x bash -lc "$2"
}

launch_mate() {
  mate-terminal --title="$1" -x bash -lc "$2"
}

launch_tilix() {
  tilix --title="$1" -e bash -lc "$2"
}

launch_terminator() {
  terminator --title="$1" -e bash -lc "$2"
}

launch_kitty() {
  kitty --title="$1" bash -lc "$2"
}

launch_alacritty() {
  alacritty --title "$1" -e bash -lc "$2"
}

launch_xterm() {
  xterm -title "$1" -e bash -lc "$2"
}

launchers=(
  "gnome-terminal:launch_gnome"
  "konsole:launch_konsole"
  "xfce4-terminal:launch_xfce"
  "mate-terminal:launch_mate"
  "tilix:launch_tilix"
  "terminator:launch_terminator"
  "kitty:launch_kitty"
  "alacritty:launch_alacritty"
  "xterm:launch_xterm"
)

for entry in "${launchers[@]}"; do
  terminal="${entry%%:*}"
  funcao="${entry##*:}"

  if command -v "$terminal" >/dev/null 2>&1; then
    "$funcao" "DDA Backend" "$cmd_backend"
    "$funcao" "DDA Frontend" "$cmd_frontend"
    exit 0
  fi
done

cat >&2 <<EOF
Nenhum emulador de terminal suportado foi encontrado.
Abra dois terminais manualmente:

  cd "$ROOT/backend" && bash ./mvnw spring-boot:run
  cd "$ROOT/frontend" && npm run dev
EOF
exit 1
