"""
TF-IDF + LogisticRegression: обучение, сохранение/загрузка joblib, инференс.
"""
from __future__ import annotations

import os
from io import StringIO
from pathlib import Path
from typing import Any, Tuple

import joblib
import numpy as np
import pandas as pd
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.linear_model import LogisticRegression
from sklearn.metrics import classification_report
from sklearn.model_selection import train_test_split
from sklearn.pipeline import Pipeline

ML_ROOT = Path(__file__).resolve().parent.parent
MODEL_PATH = Path(os.environ.get("MODEL_PATH", str(ML_ROOT / "models" / "toxic_model.joblib")))
DATA_PATH = Path(os.environ.get("LABELED_CSV", str(ML_ROOT / "data" / "labeled.csv")))
MAX_ROWS = int(os.environ.get("TRAIN_MAX_ROWS", "0") or "0")
RANDOM_STATE = 42
DEFAULT_THRESHOLD = 0.65
TOXIC_THRESHOLD = float(os.environ.get("TOXIC_THRESHOLD", str(DEFAULT_THRESHOLD)))


def _pipeline() -> Pipeline:
    return Pipeline(
        [
            (
                "tfidf",
                TfidfVectorizer(
                    max_features=20_000,
                    ngram_range=(1, 2),
                    min_df=2,
                    sublinear_tf=True,
                ),
            ),
            (
                "clf",
                LogisticRegression(
                    class_weight="balanced",
                    max_iter=2000,
                    n_jobs=-1,
                    random_state=RANDOM_STATE,
                ),
            ),
        ]
    )


def model_exists() -> bool:
    return MODEL_PATH.is_file()


def load_model() -> Pipeline:
    if not model_exists():
        raise FileNotFoundError(
            f"Модель не обучена (нет {MODEL_PATH}). "
            f"Положите {DATA_PATH} и вызовите POST /train, либо смонтируйте готовый joblib в models/."
        )
    m: Pipeline = joblib.load(MODEL_PATH)
    return m


def train_from_csv() -> dict[str, Any]:
    """
    Читает labeled.csv, train/test 80/20, classification_report, сохраняет pipeline в MODEL_PATH.
    """
    if not DATA_PATH.is_file():
        return {
            "ok": False,
            "message": f"Нет датасета: {DATA_PATH}. Положите CSV с колонками comment, toxic.",
            "classification_report": "",
            "n_train": 0,
            "n_test": 0,
            "model_path": str(MODEL_PATH),
            "test_accuracy": 0.0,
        }
    df = pd.read_csv(DATA_PATH)
    if MAX_ROWS and MAX_ROWS > 0:
        df = df.head(MAX_ROWS)
    if "comment" not in df.columns or "toxic" not in df.columns:
        return {
            "ok": False,
            "message": "В CSV ожидаются колонки: comment, toxic",
            "classification_report": "",
            "n_train": 0,
            "n_test": 0,
            "model_path": str(MODEL_PATH),
            "test_accuracy": 0.0,
        }
    x = df["comment"].astype(str).fillna("")
    y = (df["toxic"].astype(float) >= 0.5).astype(int)
    n = len(x)
    if n < 20:
        return {
            "ok": False,
            "message": f"Слишком мало образцов ({n}). Нужно не меньше 20.",
            "classification_report": "",
            "n_train": 0,
            "n_test": 0,
            "model_path": str(MODEL_PATH),
            "test_accuracy": 0.0,
        }
    classes_ok = y.nunique() >= 2
    strat = y if classes_ok else None
    x_train, x_test, y_train, y_test = train_test_split(
        x, y, test_size=0.2, random_state=RANDOM_STATE, stratify=strat
    )
    pipeline = _pipeline()
    pipeline.fit(x_train, y_train)
    y_pred = pipeline.predict(x_test)
    acc = float((y_pred == y_test).mean()) if len(y_test) else 0.0
    buf = StringIO()
    # labels для отчёта, если оба класса присутствуют
    if y.nunique() >= 2:
        target_names = ["non_toxic", "toxic"]
        print(
            classification_report(
                y_test, y_pred, target_names=target_names, digits=3, zero_division=0
            ),
            file=buf,
        )
    else:
        print(
            classification_report(
                y_test, y_pred, digits=3, zero_division=0
            ),
            file=buf,
        )
    report = buf.getvalue()
    MODEL_PATH.parent.mkdir(parents=True, exist_ok=True)
    joblib.dump(pipeline, MODEL_PATH)
    return {
        "ok": True,
        "message": f"Модель сохранена: {MODEL_PATH}",
        "classification_report": report,
        "n_train": int(len(x_train)),
        "n_test": int(len(x_test)),
        "model_path": str(MODEL_PATH),
        "test_accuracy": acc,
    }


def predict_toxicity(text: str) -> Tuple[float, bool]:
    """
    Возвращает (score=вероятность класса 1, ban по порогу TOXIC_THRESHOLD).
    """
    t = (text or "").strip()
    if not t:
        raise ValueError("empty text")
    model = load_model()
    proba = model.predict_proba([t])[0]
    # класс 1 = toxic при бинарной классификации
    if proba.shape[0] > 1:
        p_toxic = float(proba[1])
    else:
        p_toxic = float(np.max(proba))
    ban = p_toxic >= TOXIC_THRESHOLD
    return p_toxic, ban
