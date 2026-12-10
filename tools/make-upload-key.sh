#!/usr/bin/env bash
# Create the Blackshield Play UPLOAD key (once) and the creds file that app/build.gradle reads.
# Run this yourself on the machine that will build release AABs. It prompts for the passwords,
# so nothing secret is passed on a command line or written to shell history.
#
#   ~/.keystores/blackshield-upload.jks    the keystore   (chmod 600)
#   ~/.keystores/blackshield-upload.creds  storeFile/keyAlias/storePassword/keyPassword (chmod 600)
#
# This is only the UPLOAD key. With Play App Signing, Google holds the real app signing key and can
# reset the upload key if you lose it. Back up both files somewhere safe and private.
set -euo pipefail
umask 077
DIR="${HOME}/.keystores"
JKS="${DIR}/blackshield-upload.jks"
CREDS="${DIR}/blackshield-upload.creds"
ALIAS="blackshield-upload"
mkdir -p "$DIR"; chmod 700 "$DIR"
if [ -e "$JKS" ] || [ -e "$CREDS" ]; then echo "Refusing to overwrite existing files in $DIR" >&2; exit 1; fi
read -r -s -p "Keystore password (min 6 chars): " SP; echo
read -r -s -p "Repeat: " SP2; echo
[ "$SP" = "$SP2" ] || { echo "Passwords differ" >&2; exit 1; }
keytool -genkeypair -v -keystore "$JKS" -alias "$ALIAS" -keyalg RSA -keysize 4096 -validity 10950 \
  -storepass "$SP" -keypass "$SP" -dname "CN=Blackshield Company LLC, O=Blackshield Company LLC, C=US"
{
  echo "storeFile=$JKS"
  echo "keyAlias=$ALIAS"
  echo "storePassword=$SP"
  echo "keyPassword=$SP"
} > "$CREDS"
chmod 600 "$JKS" "$CREDS"
echo "Created $JKS and $CREDS. Fingerprint (safe to share):"
keytool -list -keystore "$JKS" -alias "$ALIAS" -storepass "$SP" | tail -2
