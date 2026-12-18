import json
from pathlib import Path

import joblib
import pandas as pd
from sklearn.ensemble import RandomForestClassifier
from sklearn.linear_model import LogisticRegression
from sklearn.metrics import (
    balanced_accuracy_score,
    confusion_matrix,
    precision_score,
    recall_score,
    roc_auc_score,
)
from sklearn.model_selection import (
    StratifiedGroupKFold,
    StratifiedKFold,
    cross_val_predict,
)
from sklearn.pipeline import Pipeline
from sklearn.preprocessing import StandardScaler

BASE = Path(__file__).parent
MODELS_DIR = BASE / "models"
MODELS_DIR.mkdir(exist_ok=True)

df = pd.read_csv(BASE / "data" / "parkinsons.csv")

# Duplicate column names were mangled by pandas; restore them using UCI's column order
df = df.rename(columns={
    "MDVP:Jitter": "MDVP:Jitter(%)",
    "MDVP:Jitter.1": "MDVP:Jitter(Abs)",
    "MDVP:Shimmer.1": "MDVP:Shimmer(dB)",
})

subjects = df["name"].str.extract(r"_S(\d+)_")[0]
y = df["status"]
FEATURES = [c for c in df.columns if c not in ("status", "name")]
X = df[FEATURES]

print("Recordings:", len(df), "| Subjects:", subjects.nunique())
print("Majority-class baseline accuracy:", round(float(y.value_counts(normalize=True).max()), 3))

models = {
    "Logistic Regression": Pipeline([
        ("scaler", StandardScaler()),
        ("model", LogisticRegression(max_iter=2000)),
    ]),
    "Random Forest": Pipeline([
        ("model", RandomForestClassifier(
            n_estimators=300, max_depth=5, min_samples_leaf=3, random_state=42
        )),
    ]),
}


def evaluate(pipe, splits):
    proba = cross_val_predict(pipe, X, y, cv=splits, method="predict_proba")[:, 1]
    pred = (proba >= 0.5).astype(int)
    tn, fp, fn, tp = confusion_matrix(y, pred).ravel()
    return {
        "auc": round(float(roc_auc_score(y, proba)), 3),
        "balanced_accuracy": round(float(balanced_accuracy_score(y, pred)), 3),
        "recall_parkinsons": round(float(recall_score(y, pred)), 3),
        "specificity_healthy": round(float(tn / (tn + fp)), 3),
        "precision": round(float(precision_score(y, pred)), 3),
        "true_negative": int(tn),
        "false_positive": int(fp),
        "false_negative": int(fn),
        "true_positive": int(tp),
    }


random_splits = list(
    StratifiedKFold(n_splits=4, shuffle=True, random_state=42).split(X, y)
)
group_splits = list(
    StratifiedGroupKFold(n_splits=4, shuffle=True, random_state=42).split(X, y, subjects)
)

results = {}
for name, pipe in models.items():
    results[name] = {
        "random_split_leaky": evaluate(pipe, random_splits),
        "group_split_honest": evaluate(pipe, group_splits),
    }

    print("=" * 50)
    print(name)
    for kind, scores in results[name].items():
        print(" ", kind)
        for key, value in scores.items():
            print(f"    {key}: {value}")

final_model = models["Random Forest"].fit(X, y)
joblib.dump(final_model, MODELS_DIR / "parkinsons_model.joblib")

with open(MODELS_DIR / "parkinsons_metrics.json", "w") as f:
    json.dump(
        {
            "features": FEATURES,
            "n_recordings": int(len(df)),
            "n_subjects": int(subjects.nunique()),
            "results": results,
        },
        f,
        indent=2,
    )

print("=" * 50)
print("Saved: models/parkinsons_model.joblib and models/parkinsons_metrics.json")