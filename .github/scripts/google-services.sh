#!/bin/sh
# Cria app/google-services.json no GitHub Actions.
# Com o segredo GOOGLE_SERVICES_JSON usa a configuração real do Firebase;
# sem ele escreve um ficheiro de exemplo, só para a app compilar.
set -e
if [ -n "$GOOGLE_SERVICES_JSON" ]; then
  printf '%s' "$GOOGLE_SERVICES_JSON" > app/google-services.json
  echo "google-services.json: segredo do repositório"
else
  cat > app/google-services.json <<'EOF'
{
  "project_info": {
    "project_number": "000000000000",
    "project_id": "ulscare-exemplo",
    "storage_bucket": "ulscare-exemplo.appspot.com"
  },
  "client": [
    {
      "client_info": {
        "mobilesdk_app_id": "1:000000000000:android:0000000000000000",
        "android_client_info": { "package_name": "ipca.healthcode.ulscare" }
      },
      "oauth_client": [],
      "api_key": [ { "current_key": "exemplo" } ],
      "services": { "appinvite_service": { "other_platform_oauth_client": [] } }
    }
  ],
  "configuration_version": "1"
}
EOF
  echo "google-services.json: ficheiro de exemplo (sem o segredo GOOGLE_SERVICES_JSON)"
fi
