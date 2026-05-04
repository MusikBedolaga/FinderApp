#!/bin/sh
set -e
if [ ! -f /app/models/toxic_model.joblib ] && [ -f /app/data/labeled.csv ]; then
  echo "Модель отсутствует, обучаем (TRAIN_MAX_ROWS=${TRAIN_MAX_ROWS:-20000})..."
  (cd /app && python -c "from app.model import train_from_csv; import sys; r=train_from_csv(); sys.exit(0 if r['ok'] else 1)") || \
    echo "Предупреждение: авто-обучение не удалось, сервис поднимается; используйте POST /train" >&2
fi
exec uvicorn app.main:app --host 0.0.0.0 --port "${PORT:-8000}"
