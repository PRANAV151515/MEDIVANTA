# MEDIVANTA

AI-powered healthcare intelligence platform: a Java (Spring Boot) backend with role-based access, medical records, report analysis, and three explainable machine-learning models served from a separate Python service.

> **Disclaimer:** For research and education only. Nothing here is a medical diagnosis. All patient data used during development is synthetic.

## Status

Built and tested:

- JWT authentication, roles (PATIENT, DOCTOR, ADMIN), least-privilege access (admins cannot read medical content)
- Patient profiles, medical records, doctor-patient assignments, doctor dashboard
- PDF lab report upload with real-PDF signature check, text extraction, abnormal-value detection and plain-language explanations (rule-based, no AI)
- Audit log of successful actions (who, what, which patient, when)
- Three ML models (heart, diabetes, Parkinson's) with SHAP explanations, served by a FastAPI service and called from the Java backend
- Admin-only model metrics endpoints
- Appointments: booking with overlap check, confirm, cancel, complete
- Prescriptions written by the assigned doctor, visible to the patient and that doctor only
- Follow-ups created by the assigned doctor, marked done by the patient or doctor
- Health trends: lab values over time per test, for the patient and the assigned doctor
- Admin overview of record counts, with small counts hidden to reduce re-identification risk
- Rate limiting (in-memory): login attempts per IP, failed logins per email with a 15-minute lock, registrations per IP, and per-user limits on ML estimates and report uploads
- Field-level encryption (AES-256-GCM) of six free-text fields: allergies, record notes, prescription instructions, extracted report text, appointment reason, follow-up note
- Admin directory views: doctors, patients, doctor-patient assignments, and a recent-activity view of the audit log (capped at 200 entries)
- CORS restricted to configured frontend origins, and an endpoint for a patient to list their own assigned doctors
- Web frontend (React, TypeScript, Tailwind): design system with light and dark mode, login and registration, session restore, and role-based routing to patient, doctor and admin areas. The feature screens (reports, estimates, appointments and so on) are still being built.

Not built yet: Kafka, Redis, Docker and CI, RAG assistant, multi-agent workflow, OCR for scanned PDFs, automated tests. Docker Desktop could not run on the development machine (WSL 2 virtualization problem), so Kafka and Redis were left out and in-memory equivalents are used instead (rate limiter). These remain future work.

## Architecture

Spring Boot backend (port 8080) with PostgreSQL, and a FastAPI ML service (port 8000). The backend checks the caller's identity and permission first, then calls the ML service, and writes an audit entry.

## Models and honest results

All models are Random Forests with SHAP explanations. They were trained on small public datasets. Numbers come from `ml-service/train_*.py` and are stored in `ml-service/models/*_metrics.json`.

| Model | Data | Honest result | Main caveat |
|---|---|---|---|
| Heart | UCI Heart Disease, 303 patients, label = blockage found or not | 5-fold CV AUC 0.887 (Random Forest) vs 0.896 (Logistic Regression) | Small data, and the difference between the two models is within noise |
| Diabetes | UCI Early Stage Diabetes Risk Prediction, 519 adults, symptom questionnaire | 5-fold CV AUC 0.989 (Random Forest) vs 0.972 (Logistic Regression) | Collected at one diabetes hospital, so it is not representative of the general population |
| Parkinson's | UCI Parkinsons, 195 voice recordings, 32 subject IDs | AUC 0.713 to 0.863 (mean 0.796) when people are kept separate between train and test | Only 8 healthy subjects, healthy recordings recognised only 29% to 48% of the time |

## Known limitations

**General**

- None of these models is a clinical tool or a calibrated risk score. An estimate of 0.98 does not mean a 98% chance of disease.
- The datasets are small, so every number has wide uncertainty.
- "Model monitoring" currently means training-time metrics shown to admins. Drift monitoring on live predictions is not implemented.

**Heart**

- The label is "blockage found during cardiac testing", not 10-year cardiovascular risk. The patients were already being tested, so age, cholesterol and blood pressure showed little influence, while test results dominated.
- Chest pain type 4 raised the estimate, which looks counter-intuitive. SHAP shows what the model learned, not what is medically true.
- The test split has only 61 patients, so test-set numbers are noisy. Cross-validated numbers are more trustworthy.

**Diabetes**

- About 61% of the data is positive, so always answering "positive" would already be right about 61% of the time.
- The model learned that being male lowered the estimate and absence of hair loss raised it. These are likely artefacts of this small sample, not medical facts.
- Diabetes is confirmed only by blood tests.

**Parkinson's**

- Each person has about six recordings. A random split put the same person in both train and test, and gave an inflated AUC of 0.939. Splitting by person gave 0.806 for the same seed, and 0.713 to 0.863 across five repeats.
- The UCI description mentions 31 subjects, while the file contains 32 distinct subject IDs. The reason is unknown, so the 32 in the file are used.
- The 22 inputs are voice measurements produced by acoustic-analysis software. Patients cannot enter them, so only the assigned doctor can request this estimate.

**Appointments, prescriptions and follow-ups**

- Double booking is possible: the overlap check reads first and writes later, so two simultaneous requests can both succeed. A database-level lock or constraint is planned.
- A doctor can mark a future appointment as completed. There is no time check yet.
- Prescriptions are free text written by the doctor. There is no drug database, no interaction or allergy check, and no dose validation.
- Follow-ups have no reminders or notifications yet.
- These features were verified manually through API calls. There are no automated tests yet.

**Analytics**

- Health trends are built from the same rule-based text extraction as the report analysis, with general reference ranges. They show values over time, and "change from first" is just the last value minus the first, not a statistical trend. With one report there is no trend at all.
- The admin overview counts records, not people. Counts from 1 to 4 are shown as "<5". This is a basic safeguard, not full anonymisation. Totals and sub-totals can still be compared to infer a hidden number, and there is no differential privacy.
- These endpoints were checked manually through API calls. There are no automated tests yet.

**Security (rate limiting)**

- The limiter lives in the memory of a single server. A restart resets all counters, and two servers would each keep their own. A Redis-backed version is planned.
- The client IP is taken from the connection address. Behind a proxy or load balancer every user would look like the same IP, so forwarded headers would need trusted handling.
- The 15-minute lock after 5 failed logins can be abused to lock a known email address out of its own account. There is no captcha or alerting.
- Blocked requests (HTTP 403 and 429) and failed logins are not written to the audit log, so brute-force attempts are not visible there yet. Only successful actions are logged.
- Limits cover login, registration, ML estimates and report upload only. Other endpoints are unlimited.
- Blocked requests still count towards the limit.
- Checked manually through API calls. There are no automated tests yet.

**Security (field encryption)**

- Only six free-text fields are encrypted. Everything else is stored in plain text: names, emails, date of birth, gender, blood group, phone, medication name, dosage, frequency, record titles and types, report file names and status, and all timestamps. Medication names can themselves reveal a condition.
- The key sits in an environment variable on the same machine as the database. This protects against someone reading a database copy, not against someone with access to the server. A real deployment would use a secret manager or KMS.
- There is no key rotation yet. The `enc:v1:` prefix is there so a `v2` can be added later.
- Rows written before encryption was added stay in plain text until they are saved again, and a one-time re-encryption script has not been written.
- Encrypted fields cannot be searched or filtered in SQL.
- Lab report text is decrypted every time reports or trends are listed, which is fine for now but would need caching at scale.
- Checked manually by reading the stored values in PostgreSQL. There are no automated tests yet.

**Admin views and CORS**

- Admins can see patient and doctor names and emails (needed to assign doctors to patients), but no medical content. Names and emails are still personal data.
- The audit log view shows only the most recent entries (up to 200), with no search or filter. Viewing the log is itself written to the log.
- CORS only controls what browsers allow. It does not stop other clients such as curl, so authentication and role checks remain the real protection.
- Checked manually through API calls. There are no automated tests yet.

**Frontend**

- The login token is kept in `sessionStorage`. It disappears when the tab closes, but any cross-site scripting flaw could read it. An httpOnly cookie would be safer.
- Signing out only removes the token from the browser. The backend cannot revoke a JWT, so a copied token stays valid until it expires (60 minutes).
- Route guards in the browser are a convenience, not security. Every endpoint is checked again by the backend.
- The frontend shows its own plain messages for HTTP errors, because the backend does not return error bodies.
- There are no automated frontend tests yet. Behaviour was checked manually in the browser.

## Data sources and licenses

All datasets are from the UCI Machine Learning Repository under CC BY 4.0. Credit is required.

- Heart Disease: https://archive.ics.uci.edu/dataset/45/heart-disease
- Early Stage Diabetes Risk Prediction: https://archive.ics.uci.edu/dataset/529
- Parkinsons: Little, M. (2007). Parkinsons [Dataset]. UCI Machine Learning Repository. https://doi.org/10.24432/C59C74

Dataset files and trained model files are not committed. Run the `download_*.py` and `train_*.py` scripts in `ml-service` to recreate them.

## Running locally

Backend: set `DB_PASSWORD`, `JWT_SECRET` and `DATA_ENCRYPTION_KEY` as environment variables, then run `.\mvnw spring-boot:run` inside `backend`. `DATA_ENCRYPTION_KEY` must be 32 random bytes, Base64-encoded. Generate it once and keep it safe: if it is lost or changed, previously encrypted fields can no longer be read. The backend refuses to start without it.

ML service: create a virtual environment inside `ml-service`, install `requirements.txt`, run the download and train scripts, then `uvicorn main:app --port 8000`. 

Frontend: inside `frontend`, run `npm install` and then `npm run dev`. It opens on port 5173, which is the only origin the backend allows by default (`app.cors.allowed-origins`). The backend address can be changed with `VITE_API_URL`.