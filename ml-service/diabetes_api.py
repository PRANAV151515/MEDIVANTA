import json
from pathlib import Path
from typing import Literal

import joblib
import numpy as np
import pandas as pd
import shap
from fastapi import APIRouter
from pydantic import BaseModel, Field

BASE = Path(__file__).parent
pipe = joblib.load(BASE / "models" / "diabetes_model.joblib")
metrics = json.loads((BASE / "models" / "diabetes_metrics.json").read_text())

FEATURES = metrics["features"]
forest = pipe.named_steps["model"]
explainer = shap.TreeExplainer(forest)

LABELS = {
    "age": "Age",
    "gender": "Sex (1 = male, 0 = female)",
    "polyuria": "Passing urine very often",
    "polydipsia": "Excessive thirst",
    "sudden_weight_loss": "Sudden weight loss",
    "weakness": "General weakness",
    "polyphagia": "Excessive hunger",
    "genital_thrush": "Genital thrush",
    "visual_blurring": "Blurred vision",
    "itching": "Itching",
    "irritability": "Irritability",
    "delayed_healing": "Delayed healing of wounds",
    "partial_paresis": "Partial muscle weakness",
    "muscle_stiffness": "Muscle stiffness",
    "alopecia": "Hair loss",
    "obesity": "Obesity",
}

DISCLAIMER = (
    "For research and education only. This is not a medical diagnosis. "
    "The model learned from a small public questionnaire dataset collected at "
    "one diabetes hospital, so the estimate is not a calibrated risk for the "
    "general population. Diabetes is confirmed only by blood tests. "
    "Please consult a doctor."
)

Flag = Literal[0, 1]


class DiabetesInput(BaseModel):
    age: int = Field(ge=18, le=100)
    gender: Flag
    polyuria: Flag
    polydipsia: Flag
    sudden_weight_loss: Flag
    weakness: Flag
    polyphagia: Flag
    genital_thrush: Flag
    visual_blurring: Flag
    itching: Flag
    irritability: Flag
    delayed_healing: Flag
    partial_paresis: Flag
    muscle_stiffness: Flag
    alopecia: Flag
    obesity: Flag


def risk_class_values(values):
    """SHAP ka output alag versions mein alag shape ka aata hai.
    Hamein sirf 'positive' (class 1) wale hisse chahiye."""
    if isinstance(values, list):
        return np.array(values[1])
    values = np.array(values)
    if values.ndim == 3:
        return values[:, :, 1]
    return values


def base_value() -> float:
    ev = np.array(explainer.expected_value).ravel()
    return float(ev[1]) if len(ev) > 1 else float(ev[0])


router = APIRouter()


@router.get("/model/diabetes/metrics")
def diabetes_metrics():
    return metrics


@router.post("/predict/diabetes")
def predict_diabetes(data: DiabetesInput):
    row = data.model_dump()
    frame = pd.DataFrame([row], columns=FEATURES).astype(float)

    probability = float(pipe.predict_proba(frame)[0, 1])
    contributions = risk_class_values(explainer.shap_values(frame))[0]

    ranked = sorted(
        zip(FEATURES, contributions),
        key=lambda pair: abs(pair[1]),
        reverse=True,
    )

    top_factors = [
        {
            "feature": name,
            "label": LABELS.get(name, name),
            "value": float(row[name]),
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