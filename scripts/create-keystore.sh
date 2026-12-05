#!/usr/bin/env bash
# Creates the RiftSense release keystore once and prints the owner next steps.
# Keep the keystore and its passwords offline; never commit them.
set -euo pipefail

KEYSTORE="${1:-riftsense-release.jks}"
ALIAS="${RIFTSENSE_KEY_ALIAS:-riftsense}"

if [[ -e "$KEYSTORE" ]]; then
  echo "Refusing to overwrite existing $KEYSTORE" >&2
  exit 1
fi

if ! command -v keytool >/dev/null 2>&1; then
  echo "keytool is required (install a JDK 17+)." >&2
  exit 1
fi

keytool -genkeypair \
  -keystore "$KEYSTORE" \
  -alias "$ALIAS" \
  -keyalg RSA \
  -keysize 4096 \
  -validity 10000 \
  -storetype PKCS12 \
  -dname "CN=RiftSense, OU=Release, O=RiftSense, L=Cairo, C=EG"

base64 < "$KEYSTORE" > "$KEYSTORE.base64"

echo
echo "Created $KEYSTORE and $KEYSTORE.base64."
echo "Back both up offline. Then add these GitHub Actions secrets:"
echo "  SIGNING_KEYSTORE_BASE64  <- contents of $KEYSTORE.base64"
echo "  SIGNING_STORE_PASSWORD   <- keystore password"
echo "  SIGNING_KEY_ALIAS        <- $ALIAS"
echo "  SIGNING_KEY_PASSWORD     <- key password"
echo
echo "Example:"
echo "  gh secret set SIGNING_KEYSTORE_BASE64 < $KEYSTORE.base64"
echo "  gh secret set SIGNING_STORE_PASSWORD"
echo "  gh secret set SIGNING_KEY_ALIAS --body $ALIAS"
echo "  gh secret set SIGNING_KEY_PASSWORD"
