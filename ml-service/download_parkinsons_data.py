from pathlib import Path

from ucimlrepo import fetch_ucirepo

DATA_DIR = Path(__file__).parent / "data"
DATA_DIR.mkdir(exist_ok=True)

# UCI Parkinsons dataset (id=174), license: CC BY 4.0
data = fetch_ucirepo(id=174)

df = data.data.features.copy()
df["status"] = data.data.targets["status"]
df["name"] = data.data.ids["name"]

df.to_csv(DATA_DIR / "parkinsons.csv", index=False)

# Subject = name without the last "_<recording number>"
df["subject"] = df["name"].str.rsplit("_", n=1).str[0]

print("Rows:", len(df))
print("Columns:", list(df.columns))
print("Sample names:", list(df["name"].head(4)))

missing = df.isna().sum()
print("Missing values:")
print(missing[missing > 0] if (missing > 0).any() else "none")

print("Recordings per status:")
print(df["status"].value_counts())

print("Unique subjects:", df["subject"].nunique())
print("Subjects per status:")
print(df.groupby("status")["subject"].nunique())