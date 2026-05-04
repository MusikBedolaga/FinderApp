FROM python:3.11-slim
WORKDIR /app

ENV PYTHONDONTWRITEBYTECODE=1
ENV PYTHONUNBUFFERED=1

COPY ml-service/requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

COPY ml-service/app/ /app/app/
COPY ml-service/entrypoint.sh /app/entrypoint.sh
RUN chmod +x /app/entrypoint.sh

RUN mkdir -p /app/data /app/models

# Датасет для POST /train и авто-обучения в entrypoint (при пустом models/)
COPY ml-service/data/labeled.csv /app/data/labeled.csv

EXPOSE 8000
ENV PORT=8000
ENV TRAIN_MAX_ROWS=20000
ENV MODEL_PATH=/app/models/toxic_model.joblib
ENV LABELED_CSV=/app/data/labeled.csv
ENV TOXIC_THRESHOLD=0.65

ENTRYPOINT ["/app/entrypoint.sh"]
