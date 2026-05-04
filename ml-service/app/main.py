import os

from fastapi import FastAPI, HTTPException

from app.model import DATA_PATH, model_exists, predict_toxicity, train_from_csv
from app.schemas import PredictRequest, PredictResponse, TrainResponse

app = FastAPI(
    title="Finder ML (токсичность)",
    version="1.0.0",
    description="TF-IDF + LogisticRegression. Порог бана: TOXIC_THRESHOLD (по умолчанию 0.65).",
)


@app.get("/health")
def health():
    return {
        "status": "ok",
        "model_ready": model_exists(),
    }


@app.post("/train", response_model=TrainResponse)
def train():
    if not DATA_PATH.is_file():
        raise HTTPException(
            status_code=400,
            detail="Нет файла data/labeled.csv. Нужны колонки comment и toxic.",
        )
    result = train_from_csv()
    if not result["ok"]:
        raise HTTPException(status_code=400, detail=result["message"])
    return TrainResponse(
        ok=True,
        message=result["message"],
        classification_report=result["classification_report"],
        n_train=result["n_train"],
        n_test=result["n_test"],
        model_path=result["model_path"],
        test_accuracy=result["test_accuracy"],
    )


@app.post("/predict", response_model=PredictResponse)
def predict(body: PredictRequest):
    t = (body.text or "").strip()
    if not t:
        raise HTTPException(status_code=400, detail="Пустой текст")
    try:
        score, ban = predict_toxicity(t)
    except FileNotFoundError as e:
        raise HTTPException(status_code=503, detail=str(e)) from e
    return PredictResponse(score=round(score, 4), ban=ban)


if __name__ == "__main__":
    import uvicorn

    port = int(os.environ.get("PORT", "8000"))
    uvicorn.run("app.main:app", host="0.0.0.0", port=port, reload=False)
