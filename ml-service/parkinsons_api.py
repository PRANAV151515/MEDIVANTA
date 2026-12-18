import json
from pathlib import Path
from typing import Annotated

import joblib
import numpy as np
import pandas as pd
import shap
from fastapi import APIRouter, HTTPException
from pydantic import BaseModel, Field

BASE = Path(__file__).parent
pipe = joblib.load(BASE / "models" / "parkinsons_model.joblib")
metrics = json.loads((BASE / "models" / "parkinsons_metrics.json").read_text())

FEATURES = metrics["features"]
stability = metrics["group_split_stability"]
forest = pipe.named_steps["model"]
explainer = shap.TreeExplainer(forest)

LABELS = {
    "MDVP:Fo": "Average vocal pitch (Hz)",
    "MDVP:Fhi": "Highest vocal pitch (Hz)",
    "MDVP:Flo": "Lowest vocal pitch (Hz)",
    "NHR": "Noise-to-harmonics ratio",
    "HNR": "Harmonics-to-noise ratio",
    "RPDE": "Voice complexity measure (RPDE)",
    "DFA": "Signal fractal scaling (DFA)",
    "PPE": "Pitch period entropy (PPE)",
}

DISCLAIMER = (
    "Research demo only. This is not a medical diagnosis. The model learned from "
    "a tiny public dataset of voice recordings from a few dozen people, and only "
    "a handful of them were healthy. When people were kept strictly separate "
    f"between training and testing, AUC ranged from {stability['auc_min']} to "
    f"{stability['auc_max']}, and healthy recordings were correctly recognised "
    f"only {stability['specificity_min']} to {stability['specificity_max']} of "
    "the time (1.0 would be perfect), so false alarms are common. "
    "Parkinson's disease is diagnosed by a neurologist. Please consult a doctor."
)

Measurement = Annotated[float, Field(allow_inf_nan=False)]


class ParkinsonsInput(BaseModel):
    measurements: dict[str, Measurement]


def risk_class_values(values):
    """SHAP ka output alag versions mein alag shape ka aata hai.
    Hamein sirf 'Parkinson's' (class 1) wale hisse chahiye."""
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


@router.get("/model/parkinsons/metrics")
def parkinsons_metrics():
    return metrics


@router.post("/predict/parkinsons")
def predict_parkinsons(data: ParkinsonsInput):
    given = set(data.measurements)
    missing = sorted(set(FEATURES) - given)
    unknown = sorted(given - set(FEATURES))

    if missing or unknown:
        raise HTTPException(
            status_code=422,
            detail={"missing": missing, "unknown": unknown},
        )

    row = {name: float(data.measurements[name]) for name in FEATURES}
    frame = pd.DataFrame([row], columns=FEATURES)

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
            "value": row[name],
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
            "trained_on_rows": metrics["n_recordings"],
            "cv_auc": stability["auc_mean"],
        },
        "disclaimer": DISCLAIMER,
    }