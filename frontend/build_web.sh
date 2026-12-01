#!/usr/bin/env bash
set -euo pipefail

if ! command -v flutter >/dev/null 2>&1; then
  git clone --depth 1 --branch stable https://github.com/flutter/flutter.git "$HOME/flutter"
  export PATH="$HOME/flutter/bin:$PATH"
fi

cd "$(dirname "$0")"
flutter pub get
flutter build web --release \
  --dart-define="API_BASE_URL=${API_BASE_URL:-https://senox-ott-backend.onrender.com}" \
  --dart-define="IMAGEKIT_URL_ENDPOINT=${IMAGEKIT_URL_ENDPOINT:-https://ik.imagekit.io/senox}"
