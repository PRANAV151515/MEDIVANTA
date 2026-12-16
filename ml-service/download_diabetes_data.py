from pathlib import Path

from ucimlrepo import fetch_ucirepo

DATA_DIR = Path(__file__).parent / "data"
DATA_DIR.mkdir(exist_ok=True)

# UCI Early Stage Diabetes Risk Prediction dataset (id=529), license: CC BY 4.0
data = fetch_ucirepo(id=529)

df = data.data.features.copy()
df["class"] = data.data.targets["class"]

df.to_csv(DATA_DIR / "diabetes_early_stage.csv", index=False)

print("Rows:", len(df))
print("Columns:", list(df.columns))

missing = df.isna().sum()
print("Missing values:")
print(missing[missing > 0] if (missing > 0).any() else "none")

print("Class counts:")
print(df["class"].value_counts())

print("Unique values per column:")
for col in df.columns:
    print(f"  {col}: {sorted(df[col].astype(str).unique())[:6]}")