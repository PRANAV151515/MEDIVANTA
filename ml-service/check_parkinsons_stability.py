from pathlib import Path

import pandas as pd
from sklearn.ensemble import RandomForestClassifier
from sklearn.metrics import balanced_accuracy_score, confusion_matrix, roc_auc_score
from sklearn.model_selection import StratifiedGroupKFold, cross_val_predict

BASE = Path(__file__).parent
df = pd.read_csv(BASE / "data" / "parkinsons.csv")

subjects = df["name"].str.extract(r"_S(\d+)_")[0]
y = df["status"]
X = df.drop(columns=["status", "name"])

aucs, bals, specs = [], [], []

for seed in range(5):
    cv = StratifiedGroupKFold(n_splits=4, shuffle=True, random_state=seed)
    splits = list(cv.split(X, y, subjects))

    model = RandomForestClassifier(
        n_estimators=300, max_depth=5, min_samples_leaf=3, random_state=42
    )
    proba = cross_val_predict(model, X, y, cv=splits, method="predict_proba")[:, 1]
    pred = (proba >= 0.5).astype(int)
    tn, fp, fn, tp = confusion_matrix(y, pred).ravel()

    auc = roc_auc_score(y, proba)
    bal = balanced_accuracy_score(y, pred)
    spec = tn / (tn + fp)

    aucs.append(auc)
    bals.append(bal)
    specs.append(spec)

    print(f"seed {seed}: auc={auc:.3f}  balanced_accuracy={bal:.3f}  specificity_healthy={spec:.3f}")

print()
print(f"AUC range:               {min(aucs):.3f} to {max(aucs):.3f}")
print(f"Balanced accuracy range: {min(bals):.3f} to {max(bals):.3f}")
print(f"Specificity range:       {min(specs):.3f} to {max(specs):.3f}")


import json

metrics_path = BASE / "models" / "parkinsons_metrics.json"
metrics = json.loads(metrics_path.read_text())

metrics["group_split_stability"] = {
    "repeats": 5,
    "auc_min": round(min(aucs), 3),
    "auc_max": round(max(aucs), 3),
    "auc_mean": round(sum(aucs) / len(aucs), 3),
    "balanced_accuracy_min": round(min(bals), 3),
    "balanced_accuracy_max": round(max(bals), 3),
    "balanced_accuracy_mean": round(sum(bals) / len(bals), 3),
    "specificity_min": round(min(specs), 3),
    "specificity_max": round(max(specs), 3),
    "specificity_mean": round(sum(specs) / len(specs), 3),
}

metrics_path.write_text(json.dumps(metrics, indent=2))
print("Saved stability ranges into models/parkinsons_metrics.json")