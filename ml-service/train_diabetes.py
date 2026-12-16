import json
from pathlib import Path

import joblib
import pandas as pd
from sklearn.ensemble import RandomForestClassifier
from sklearn.linear_model import LogisticRegression
from sklearn.metrics import (
    accuracy_score,
    confusion_matrix,
    f1_score,
    precision_score,
    recall_score,
    roc_auc_score,
)
from sklearn.model_selection import StratifiedKFold, cross_val_score, train_test_split
from sklearn.pipeline import Pipeline
from sklearn.preprocessing import StandardScaler

BASE = Path(__file__).parent
MODELS_DIR = BASE / "models"
MODELS_DIR.mkdir(exist_ok=True)

df = pd.read_csv(BASE / "data" / "diabetes_early_stage.csv")

# Adults only, to match what our API will accept
before = len(df)
df = df[df["age"] >= 18].copy()
print("Rows dropped (under 18):", before - len(df))
print("Rows used:", len(df))

# Yes/No -> 1/0, Male -> 1, Female -> 0
for col in df.columns:
    if col in ("age", "class"):
        continue
    if col == "gender":
        df[col] = (df[col] == "Male").astype(int)
    else:
        df[col] = (df[col] == "Yes").astype(int)

y = (df["class"] == "Positive").astype(int)
FEATURES = [c for c in df.columns if c != "class"]
X = df[FEATURES]

X_train, X_test, y_train, y_test = train_test_split(
    X, y, test_size=0.2, stratify=y, random_state=42
)

models = {
    "Logistic Regression": Pipeline([
        ("scaler", StandardScaler()),
        ("model", LogisticRegression(max_iter=1000)),
    ]),
    "Random Forest": Pipeline([
        ("model", RandomForestClassifier(
            n_estimators=300, max_depth=5, min_samples_leaf=3, random_state=42
        )),
    ]),
}

cv = StratifiedKFold(n_splits=5, shuffle=True, random_state=42)
results = {}

for name, pipe in models.items():
    cv_auc = cross_val_score(pipe, X_train, y_train, cv=cv, scoring="roc_auc")

    pipe.fit(X_train, y_train)
    pred = pipe.predict(X_test)
    proba = pipe.predict_proba(X_test)[:, 1]
    tn, fp, fn, tp = confusion_matrix(y_test, pred).ravel()

    results[name] = {
        "cv_auc_mean": round(float(cv_auc.mean()), 3),
        "cv_auc_std": round(float(cv_auc.std()), 3),
        "test_accuracy": round(float(accuracy_score(y_test, pred)), 3),
        "test_auc": round(float(roc_auc_score(y_test, proba)), 3),
        "test_precision": round(float(precision_score(y_test, pred)), 3),
        "test_recall": round(float(recall_score(y_test, pred)), 3),
        "test_f1": round(float(f1_score(y_test, pred)), 3),
        "true_negative": int(tn),
        "false_positive": int(fp),
        "false_negative": int(fn),
        "true_positive": int(tp),
    }

    print("=" * 50)
    print(name)
    for key, value in results[name].items():
        print(f"  {key}: {value}")

joblib.dump(models["Random Forest"], MODELS_DIR / "diabetes_model.joblib")

with open(MODELS_DIR / "diabetes_metrics.json", "w") as f:
    json.dump(
        {
            "features": FEATURES,
            "train_rows": int(len(X_train)),
            "test_rows": int(len(X_test)),
            "results": results,
        },
        f,
        indent=2,
    )

print("=" * 50)
print("Saved: models/diabetes_model.joblib and models/diabetes_metrics.json")