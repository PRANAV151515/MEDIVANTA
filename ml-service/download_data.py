from pathlib import Path

from ucimlrepo import fetch_ucirepo

DATA_DIR = Path(__file__).parent / "data"
DATA_DIR.mkdir(exist_ok=True)

# UCI Heart Disease dataset (id=45), license: CC BY 4.0
heart = fetch_ucirepo(id=45)

df = heart.data.features.copy()
df["num"] = heart.data.targets["num"]

df.to_csv(DATA_DIR / "heart_disease.csv", index=False)

print("Rows:", len(df))
print("Columns:", list(df.columns))

missing = df.isna().sum()
print("Missing values:")
print(missing[missing > 0])

print("Target (num) counts:")
print(df["num"].value_counts().sort_index())