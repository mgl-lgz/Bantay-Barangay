CREATE TABLE IF NOT EXISTS home_announcements (
    id INTEGER PRIMARY KEY, category TEXT NOT NULL, title TEXT NOT NULL, summary TEXT NOT NULL,
    details TEXT NOT NULL, posted_on TEXT NOT NULL, is_sample INTEGER NOT NULL DEFAULT 0 CHECK(is_sample IN (0,1))
);
CREATE TABLE IF NOT EXISTS resident_suggestions (
    id INTEGER PRIMARY KEY, resident_id INTEGER NOT NULL REFERENCES accounts(account_id),
    message TEXT NOT NULL CHECK(length(trim(message)) BETWEEN 1 AND 1000),
    submitted_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS community_posts (
    id INTEGER PRIMARY KEY AUTOINCREMENT, publisher_id INTEGER NOT NULL REFERENCES accounts(account_id),
    kind TEXT NOT NULL CHECK(kind IN ('ACTIVITY','JOB','PROJECT','BUDGET','FINANCE')),
    title TEXT NOT NULL, details TEXT NOT NULL, location TEXT NOT NULL DEFAULT '',
    starts_at TEXT, ends_at TEXT, phase TEXT NOT NULL DEFAULT '', amount TEXT NOT NULL DEFAULT '',
    period TEXT NOT NULL DEFAULT '', is_open INTEGER NOT NULL DEFAULT 1,
    sample_art TEXT NOT NULL DEFAULT '', published_at TEXT NOT NULL DEFAULT (datetime('now','+8 hours'))
);
CREATE TABLE IF NOT EXISTS job_applications (
    job_id INTEGER NOT NULL REFERENCES community_posts(id), resident_id INTEGER NOT NULL REFERENCES accounts(account_id),
    note TEXT NOT NULL, status TEXT NOT NULL DEFAULT 'Received' CHECK(status IN ('Received','Shortlisted','Declined')),
    applied_at TEXT NOT NULL DEFAULT (datetime('now','+8 hours')), PRIMARY KEY(job_id,resident_id)
);
CREATE INDEX IF NOT EXISTS community_posts_kind ON community_posts(kind,published_at);
CREATE TABLE IF NOT EXISTS community_form_keys (
    account_id INTEGER NOT NULL REFERENCES accounts(account_id),
    action TEXT NOT NULL, form_key TEXT NOT NULL, PRIMARY KEY(account_id,action,form_key)
);
