#!/usr/bin/env bash
set -euo pipefail

# =============================================================================
# Load Test Script for TP 27 - Test de charge et Observabilité
# =============================================================================
# Ce script envoie des requêtes d'emprunt en parallèle sur plusieurs instances
# du book-service et analyse les résultats.
#
# Usage: ./loadtest.sh [BOOK_ID] [REQUESTS]
#   BOOK_ID : ID du livre à tester (défaut: 1)
#   REQUESTS: Nombre de requêtes parallèles (défaut: 50)
#
# Exemple: ./loadtest.sh 1 50
# =============================================================================

BOOK_ID="${1:-1}"
REQUESTS="${2:-50}"

# Ports des instances book-service
PORTS=(8081 8083 8084)

echo "=============================================="
echo "       LOAD TEST - TP 27"
echo "=============================================="
echo "Book ID   : $BOOK_ID"
echo "Requests  : $REQUESTS"
echo "Ports     : ${PORTS[*]}"
echo "=============================================="
echo ""

# Répertoire temporaire pour les résultats
tmpdir="$(mktemp -d)"
echo "Répertoire temporaire: $tmpdir"
echo ""

# Fichiers de résultats
success_file="$tmpdir/success.txt"
conflict_file="$tmpdir/conflict.txt"
other_file="$tmpdir/other.txt"

touch "$success_file" "$conflict_file" "$other_file"

# Fonction pour exécuter une requête
run_one() {
  local i="$1"
  local port="${PORTS[$((i % 3))]}"
  local url="http://localhost:${port}/api/books/${BOOK_ID}/borrow-sync"

  # -s: silent, -o: body in file, -w: status code
  local body_file="$tmpdir/body_$i.json"
  local status
  
  status="$(curl -s -o "$body_file" -w "%{http_code}" -X POST "$url" 2>/dev/null || echo "000")"

  if [[ "$status" == "200" ]]; then
    echo "$port $status $(cat "$body_file" 2>/dev/null || echo '{}')" >> "$success_file"
  elif [[ "$status" == "409" ]]; then
    echo "$port $status $(cat "$body_file" 2>/dev/null || echo '{}')" >> "$conflict_file"
  else
    echo "$port $status $(cat "$body_file" 2>/dev/null || echo 'Erreur de connexion')" >> "$other_file"
  fi
}

echo "Exécution de $REQUESTS requêtes en parallèle..."
echo ""

# Exécution parallèle des requêtes
pids=()
for i in $(seq 1 "$REQUESTS"); do
  run_one "$i" &
  pids+=($!)
done

# Attente de la fin de toutes les requêtes
for p in "${pids[@]}"; do
  wait "$p" || true
done

echo ""
echo "=============================================="
echo "           RÉSULTATS DU TEST"
echo "=============================================="

# Comptage des résultats
success_count=$(wc -l < "$success_file")
conflict_count=$(wc -l < "$conflict_file")
other_count=$(wc -l < "$other_file")

echo "Succès (200)   : $success_count"
echo "Conflit (409)  : $conflict_count"
echo "Erreurs (Other): $other_count"
echo "Total          : $((success_count + conflict_count + other_count))"
echo ""

# Analyse détaillée
if [[ -s "$success_file" ]]; then
  echo "--- Exemples de succès (premiers 3) ---"
  head -n 3 "$success_file" | while read -r line; do
    echo "  $line"
  done
  echo ""
fi

if [[ -s "$conflict_file" ]]; then
  echo "--- Exemples de conflits (premiers 3) ---"
  head -n 3 "$conflict_file" | while read -r line; do
    echo "  $line"
  done
  echo ""
fi

if [[ -s "$other_file" ]]; then
  echo "--- Exemples d'erreurs (tous) ---"
  cat "$other_file"
  echo ""
fi

echo "=============================================="
echo "         FICHIERS DÉTAILS"
echo "=============================================="
echo "Répertoire: $tmpdir"
echo "  - success.txt  : $success_count appels réussis"
echo "  - conflict.txt : $conflict_count stocks épuisés"
echo "  - other.txt    : $other_count erreurs"
echo ""
echo "Pour consulter les détails:"
echo "  cat $success_file"
echo "  cat $conflict_file"
echo "  cat $other_file"
echo ""
echo "Nettoyer: rm -rf $tmpdir"
echo "=============================================="

# Codes de sortie
if [[ $other_count -gt 0 ]]; then
  exit 2  # Des erreurs sont survenues
fi
exit 0

