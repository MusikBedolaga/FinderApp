#!/usr/bin/env bash
# Быстрая проверка health (порты маппятся в docker-compose)
set -e
check() {
  local url=$1
  local code
  code=$(curl -s -o /dev/null -w "%{http_code}" "$url" || echo "000")
  echo " $url -> $code"
  if [[ "$code" != "200" ]]; then
    return 1
  fi
  return 0
}
f=0
check "http://127.0.0.1:8080/actuator/health" || f=1
check "http://127.0.0.1:8081/actuator/health" || f=1
check "http://127.0.0.1:8082/actuator/health" || f=1
check "http://127.0.0.1:8083/actuator/health" || f=1
check "http://127.0.0.1:8084/actuator/health" || f=1
check "http://127.0.0.1:8085/actuator/health" || f=1
check "http://127.0.0.1:8086/actuator/health" || f=1
check "http://127.0.0.1:8000/health" || f=1
if [[ $f -ne 0 ]]; then
  echo "Some health checks failed (ML can be slow on first start)" >&2
  exit 1
fi
echo "All health checks returned 200"
