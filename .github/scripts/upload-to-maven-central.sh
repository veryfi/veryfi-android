#!/usr/bin/env bash
# Uploads a signed bundle to Maven Central and waits until Sonatype has validated it.
# Usage: upload-to-maven-central.sh <bundle.zip> <deployment name>
# API docs: https://central.sonatype.org/publish/publish-portal-api/
set -euo pipefail

bundle="$1"
name="$2"
api="https://central.sonatype.com/api/v1/publisher"
: "${MAVEN_CENTRAL_USERNAME:?is not set}" "${MAVEN_CENTRAL_TOKEN:?is not set}"
auth="Authorization: Bearer $(printf '%s:%s' "$MAVEN_CENTRAL_USERNAME" "$MAVEN_CENTRAL_TOKEN" | base64 | tr -d '\n')"

# AUTOMATIC publishes the bundle as soon as it passes validation.
id="$(curl -sS --fail-with-body -X POST -H "$auth" -F "bundle=@$bundle" \
  "$api/upload?publishingType=AUTOMATIC&name=$(jq -rn --arg n "$name" '$n|@uri')")" || {
  echo "Upload failed: $id" >&2
  exit 1
}
echo "Uploaded as deployment $id"

for _ in $(seq 60); do
  sleep "${POLL_SECONDS:-10}"
  # A failed status request isn't a failed deployment, so try again.
  status="$(curl -sS --fail-with-body -X POST -H "$auth" "$api/status?id=$id")" || continue
  state="$(jq -r .deploymentState <<<"$status")" || continue
  echo "State: $state"
  case "$state" in
    PUBLISHING | PUBLISHED)
      echo "Passed validation. It can take an hour or so to appear on Maven Central."
      exit 0
      ;;
    FAILED)
      jq .errors <<<"$status" >&2
      exit 1
      ;;
  esac
done

echo "Still not validated after 10 minutes. Don't re-run this job; check deployment $id at https://central.sonatype.com/publishing/deployments" >&2
exit 1
