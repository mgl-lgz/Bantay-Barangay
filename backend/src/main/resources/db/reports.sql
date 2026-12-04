CREATE TABLE IF NOT EXISTS reports (
    report_id INTEGER PRIMARY KEY,
    resident_id INTEGER NOT NULL REFERENCES accounts(account_id),
    category TEXT NOT NULL,
    severity TEXT NOT NULL,
    description TEXT NOT NULL,
    location TEXT NOT NULL,
    filed_at TEXT NOT NULL,
    status TEXT NOT NULL CHECK (status IN ('SUBMITTED', 'ACKNOWLEDGED', 'IN_PROGRESS', 'RESOLVED')),
    media_type TEXT NOT NULL CHECK (media_type IN ('PHOTO', 'VIDEO')),
    file_reference TEXT NOT NULL UNIQUE
);

CREATE INDEX IF NOT EXISTS reports_by_resident ON reports(resident_id, report_id DESC);

CREATE TABLE IF NOT EXISTS report_submissions (
    resident_id INTEGER NOT NULL REFERENCES accounts(account_id),
    submission_key TEXT NOT NULL,
    report_id INTEGER NOT NULL REFERENCES reports(report_id),
    PRIMARY KEY(resident_id, submission_key)
);
