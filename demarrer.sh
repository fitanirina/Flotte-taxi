#!/usr/bin/env bash
# =====================================================================
# FLOTTA — démarrage en UN SEUL geste, SANS Docker (Linux / macOS)
#   API : http://localhost:8280
#   UI  : http://localhost:4300
# Usage : ./demarrer.sh
# Arrêt  : Ctrl+C dans ce terminal.
# =====================================================================
set -u
ROOT="$(cd "$(dirname "$0")" && pwd)"

echo "=================================================="
echo "   Flotte-taxi — API 8280 + UI 4300 (sans Docker)"
echo "=================================================="

# --- Vérifications minimales ---------------------------------------
if ! command -v java >/dev/null 2>&1; then
    echo "[ERREUR] Java 17+ introuvable."
    echo "         Debian/Ubuntu : sudo apt install openjdk-17-jdk"
    echo "         macOS         : brew install openjdk@17"
    exit 1
fi
if ! command -v node >/dev/null 2>&1; then
    echo "[ERREUR] Node.js 20.19+ (ou 22) introuvable — https://nodejs.org"
    exit 1
fi

# --- Dépendances du frontend (une seule fois) -----------------------
if [ ! -d "$ROOT/frontend/node_modules" ]; then
    echo "Installation des dépendances du frontend (1re fois : ~1 min)…"
    (cd "$ROOT/frontend" && npm install) || exit 1
fi

# --- Fenêtre 1 : API Spring Boot (profil dev, H2 en mémoire) --------
echo "Démarrage de l'API (profil dev — H2 en mémoire, port 8280)…"
(cd "$ROOT/backend" && ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev) &
API_PID=$!

# --- Fenêtre 2 : application Angular (port 4300, proxy /api) --------
echo "Démarrage de l'application (ng serve :4300, proxy /api → 8280)…"
(cd "$ROOT/frontend" && npm start) &
UI_PID=$!

cleanup() {
    echo ""
    echo "Arrêt de FLOTTA…"
    kill "$API_PID" 2>/dev/null
    kill "$UI_PID" 2>/dev/null
    # Les enfants éventuels (java, ng serve) reçoivent aussi TERM
    pkill -TERM -P "$API_PID" 2>/dev/null
    pkill -TERM -P "$UI_PID" 2>/dev/null
}
trap cleanup INT TERM

# --- Ouverture du navigateur quand l'API ET l'UI répondent ----------
# L'API met1-2 min au1er lancement (téléchargement Maven + compilation) :
# ouvrir le navigateur trop tôt donnait « Serveur injoignable » au login.
echo "Attente de l'API (8280) et de l'UI (4300) —1re exécution : plusieurs minutes…"
if command -v curl >/dev/null 2>&1; then
    for _ in $(seq 1 150); do
        api_up=0; ui_up=0
        curl -s -o /dev/null http://localhost:8280/v3/api-docs && api_up=1
        curl -s -o /dev/null http://localhost:4300 && ui_up=1
        [ "$api_up" = 1 ] && [ "$ui_up" = 1 ] && break
        sleep 2
    done
    if [ "$api_up" !=1 ] || [ "$ui_up" !=1 ]; then
        echo "[ATTENTION] L'API n'a pas répondu après ~5 min — lisez le journal du backend ci-dessus."
    fi
fi
(command -v xdg-open >/dev/null 2>&1 && xdg-open http://localhost:4300 >/dev/null 2>&1) ||
    (command -v open >/dev/null 2>&1 && open http://localhost:4300 >/dev/null 2>&1) || true

echo ""
echo "API : http://localhost:8280  (Swagger : /swagger-ui/index.html)"
echo "UI  : http://localhost:4300  — login admin/admin123"
echo "Pour ARRÊTER : Ctrl+C dans ce terminal."
wait
