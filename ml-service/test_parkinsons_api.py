import json
import urllib.error
import urllib.request
from pathlib import Path

import pandas as pd

BASE = Path(__file__).parent
URL = "http://127.0.0.1:8000/predict/parkinsons"

features = json.loads(
    (BASE / "models" / "parkinsons_metrics.json").read_text()
)["features"]

df = pd.read_csv(BASE / "data" / "parkinsons.csv").rename(columns={
    "MDVP:Jitter": "MDVP:Jitter(%)",
    "MDVP:Jitter.1": "MDVP:Jitter(Abs)",
    "MDVP:Shimmer.1": "MDVP:Shimmer(dB)",
})


def call(measurements):
    body = json.dumps({"measurements": measurements}).encode()
    request = urllib.request.Request(
        URL, data=body, headers={"Content-Type": "application/json"}
    )
    try:
        with urllib.request.urlopen(request) as response:
            return response.status, json.loads(response.read())
    except urllib.error.HTTPError as error:
        return error.code, json.loads(error.read())


healthy = df[df["status"] == 0].iloc[0][features].to_dict()
parkinsons = df[df["status"] == 1].iloc[0][features].to_dict()

for label, row in (("healthy row", healthy), ("Parkinson's row", parkinsons)):
    status, result = call(row)
    print(label, "->", status, "| estimate:", result["estimate"],
          "| top factor:", result["top_factors"][0]["label"])

missing_one = dict(parkinsons)
missing_one.pop(features[0])
status, result = call(missing_one)
print("one number missing ->", status, result["detail"])

extra = dict(parkinsons)
extra["not_a_real_feature"] = 1.0
status, result = call(extra)
print("unknown name added ->", status, result["detail"])

status, result = call(parkinsons)
print()
print("Disclaimer:", result["disclaimer"])