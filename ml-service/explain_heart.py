from pathlib import Path

import joblib
import numpy as np
import pandas as pd
import shap

BASE = Path(__file__).parent
pipe = joblib.load(BASE / "models" / "heart_model.joblib")
df = pd.read_csv(BASE / "data" / "heart_disease.csv")

FEATURES = [c for c in df.columns if c != "num"]
imputer = pipe.named_steps["imputer"]
forest = pipe.named_steps["model"]

explainer = shap.TreeExplainer(forest)


def risk_class_values(values):
    """SHAP ka output alag versions mein alag shape ka aata hai.
    Hamein sirf 'rukavat hai' (class 1) wale hisse chahiye."""
    if isinstance(values, list):
        return np.array(values[1])
    values = np.array(values)
    if values.ndim == 3:
        return values[:, :, 1]
    return values


def base_value():
    ev = np.array(explainer.expected_value).ravel()
    return float(ev[1]) if len(ev) > 1 else float(ev[0])


# --- 1. Poore data par: kaun si cheezein sabse zyada maayne rakhti hain ---
X_all = pd.DataFrame(imputer.transform(df[FEATURES]), columns=FEATURES)
sv_all = risk_class_values(explainer.shap_values(X_all))

importance = pd.Series(np.abs(sv_all).mean(axis=0), index=FEATURES)
print("Sabse zyada maayne rakhne wali cheezein (average asar):")
print(importance.sort_values(ascending=False).round(3).to_string())

# --- 2. Ek nakli patient (numbers khud banaye hain) ---
patient = pd.DataFrame([{
    "age": 58, "sex": 1, "cp": 4, "trestbps": 140, "chol": 260,
    "fbs": 0, "restecg": 0, "thalach": 120, "exang": 1,
    "oldpeak": 2.0, "slope": 2, "ca": 1, "thal": 7,
}])[FEATURES]

probability = float(pipe.predict_proba(patient)[0, 1])

X_patient = pd.DataFrame(imputer.transform(patient), columns=FEATURES)
sv_patient = risk_class_values(explainer.shap_values(X_patient))[0]

print()
print("Nakli patient ka estimate:", round(probability, 3))
print("Model ka average (kuch pata na ho tab):", round(base_value(), 3))
print("Jod (average + saare asar):", round(base_value() + float(sv_patient.sum()), 3))
print()

contrib = pd.Series(sv_patient, index=FEATURES)
for name in contrib.abs().sort_values(ascending=False).index[:6]:
    direction = "risk badhaya" if contrib[name] > 0 else "risk ghataya"
    value = patient.iloc[0][name]
    print(f"  {name} = {value}: {direction} ({contrib[name]:+.3f})")

print()
print("Yeh sirf research aur education ke liye hai, diagnosis nahi.")