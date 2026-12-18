import json
from pathlib import Path
from typing import Literal, Optional

import joblib
import numpy as np
import pandas as pd
import shap
from fastapi import FastAPI
from pydantic import BaseModel, Field

BASE = Path(__file__).parent
MODEL_PATH = BASE / "models" / "heart_model.joblib"
METRICS_PATH = BASE / "models" / "heart_metrics.json"

pipe = joblib.load(MODEL_PATH)
metrics = json.loads(METRICS_PATH.read_text())

FEATURES = metrics["features"]
imputer = pipe.named_steps["imputer"]
forest = pipe.named_steps["model"]
explainer = shap.TreeExplainer(forest)

LABELS = {
    "age": "Age",
    "sex": "Sex",
    "cp": "Chest pain type",
    "trestbps": "Resting blood pressure",
    "chol": "Serum cholesterol",
    "fbs": "Fasting blood sugar > 120 mg/dl",
    "restecg": "Resting ECG result",
    "thalach": "Maximum heart rate achieved",
    "exang": "Exercise-induced angina",
    "oldpeak": "ST depression (exercise vs rest)",
    "slope": "Slope of peak exercise ST segment",
    "ca": "Major vessels coloured by fluoroscopy",
    "thal": "Thallium stress test result",
}

DISCLAIMER = (
    "For research and education only. This is not a medical diagnosis. "
    "The model learned from a small public dataset of patients who had "
    "cardiac tests, so the estimate is not a calibrated risk for the "
    "general population. "
    "Please consult a doctor."
)


class HeartInput(BaseModel):
    age: int = Field(ge=18, le=100)
    sex: Literal[0, 1]
    cp: Literal[1, 2, 3, 4]
    trestbps: float = Field(ge=60, le=250)
    chol: float = Field(ge=80, le=700)
    fbs: Literal[0, 1]
    restecg: Literal[0, 1, 2]
    thalach: float = Field(ge=50, le=230)
    exang: Literal[0, 1]
    oldpeak: float = Field(ge=0, le=10)
    slope: Literal[1, 2, 3]
    ca: Optional[Literal[0, 1, 2, 3]] = None
    thal: Optional[Literal[3, 6, 7]] = None


def risk_class_values(values):
    """SHAP ka output alag versions mein alag shape ka aata hai.
    Hamein sirf 'rukavat hai' (class 1) wale hisse chahiye."""
    if isinstance(values, list):
        return np.array(values[1])
    values = np.array(values)
    if values.ndim == 3:
        return values[:, :, 1]
    return values


def base_value() -> float:
    ev = np.array(explainer.expected_value).ravel()
    return float(ev[1]) if len(ev) > 1 else float(ev[0])


app = FastAPI(title="MEDIVANTA ML service", version="0.1.0")
from diabetes_api import router as diabetes_router

app.include_router(diabetes_router)

from parkinsons_api import router as parkinsons_router

app.include_router(parkinsons_router)


@app.get("/health")
def health():
    return {"status": "ok", "model": "heart", "features": FEATURES}


@app.get("/model/heart/metrics")
def heart_metrics():
    return metrics


@app.post("/predict/heart")
def predict_heart(data: HeartInput):
    row = {}
    for name in FEATURES:
        value = getattr(data, name)
        row[name] = np.nan if value is None else float(value)

    frame = pd.DataFrame([row], columns=FEATURES)

    probability = float(pipe.predict_proba(frame)[0, 1])

    filled = pd.DataFrame(imputer.transform(frame), columns=FEATURES)
    contributions = risk_class_values(explainer.shap_values(filled))[0]

    ranked = sorted(
        zip(FEATURES, contributions),
        key=lambda pair: abs(pair[1]),
        reverse=True,
    )

    top_factors = [
        {
            "feature": name,
            "label": LABELS.get(name, name),
            "value": None if np.isnan(row[name]) else row[name],
            "effect": "raises estimate" if contribution > 0 else "lowers estimate",
            "shap_value": round(float(contribution), 4),
        }
        for name, contribution in ranked[:6]
    ]

    return {
        "estimate": round(probability, 3),
        "baseline": round(base_value(), 3),
        "top_factors": top_factors,
        "model_info": {
            "type": "RandomForest",
            "trained_on_rows": metrics["train_rows"],
            "cv_auc": metrics["results"]["Random Forest"]["cv_auc_mean"],
        },
        "disclaimer": DISCLAIMER,
    }