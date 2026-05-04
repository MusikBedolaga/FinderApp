from pydantic import BaseModel, Field


class PredictRequest(BaseModel):
    text: str = Field(min_length=1, max_length=8000, description="Текст для проверки токсичности")


class PredictResponse(BaseModel):
    score: float
    ban: bool


class TrainResponse(BaseModel):
    ok: bool
    message: str
    classification_report: str
    n_train: int
    n_test: int
    model_path: str
    test_accuracy: float
