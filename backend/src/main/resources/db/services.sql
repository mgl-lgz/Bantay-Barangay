CREATE TABLE IF NOT EXISTS service_requests (
    request_id TEXT PRIMARY KEY,
    resident_id INTEGER NOT NULL REFERENCES accounts(account_id),
    category TEXT NOT NULL CHECK (category IN ('MEDICAL_ASSISTANCE','BARANGAY_FACILITIES','TRANSPORTATION_ASSISTANCE')),
    details TEXT NOT NULL,
    status TEXT NOT NULL CHECK (status IN ('SUBMITTED','APPROVED','COMPLETE','DECLINED')),
    decline_reason TEXT,
    submitted_at TEXT NOT NULL DEFAULT (datetime('now','+8 hours')),
    CHECK ((status='DECLINED' AND length(trim(decline_reason))>0 AND decline_reason IS NOT NULL)
        OR (status<>'DECLINED' AND decline_reason IS NULL))
);
CREATE INDEX IF NOT EXISTS service_requests_by_resident ON service_requests(resident_id,submitted_at);
