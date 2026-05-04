#!/usr/bin/env bash
# Génération des clés RSA pour la signature JWT (Linux / macOS / Git Bash)
# Prérequis : openssl installé
# Exécuter UNE SEULE FOIS

set -e

KEYS_DIR="keys"
mkdir -p "$KEYS_DIR"

echo "🔑 Génération de la paire de clés RSA 2048 bits..."

# Génère la clé privée PKCS#8 (requis par JJWT)
openssl genpkey -algorithm RSA -out "$KEYS_DIR/private.pem" -pkeyopt rsa_keygen_bits:2048

# Extrait la clé publique X.509
openssl rsa -pubout -in "$KEYS_DIR/private.pem" -out "$KEYS_DIR/public.pem"

chmod 600 "$KEYS_DIR/private.pem"
chmod 644 "$KEYS_DIR/public.pem"

echo ""
echo "✅ Clés générées avec succès !"
echo "   Clé privée  : $KEYS_DIR/private.pem"
echo "   Clé publique: $KEYS_DIR/public.pem"
echo ""
echo "⚠️  IMPORTANT :"
echo "   - Le dossier 'keys/' est dans .gitignore → ne sera JAMAIS commité"
echo "   - En production : montez ces fichiers via un Docker volume ou un secret manager"
echo "   - Ne partagez JAMAIS private.pem"
