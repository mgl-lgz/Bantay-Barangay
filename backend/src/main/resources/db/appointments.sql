CREATE TABLE IF NOT EXISTS appointment_days (
    appointment_date TEXT PRIMARY KEY NOT NULL,
    is_open INTEGER NOT NULL CHECK (is_open IN (0, 1)),
    official_name TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS document_requirements (
    document_key TEXT NOT NULL,
    position INTEGER NOT NULL,
    item TEXT NOT NULL,
    PRIMARY KEY (document_key, position)
);

CREATE TABLE IF NOT EXISTS bookings (
    booking_id INTEGER PRIMARY KEY AUTOINCREMENT,
    request_id TEXT NOT NULL UNIQUE,
    resident_id INTEGER NOT NULL,
    document_type TEXT,
    document_name TEXT NOT NULL,
    purpose TEXT NOT NULL,
    request_status TEXT NOT NULL CHECK (request_status IN ('SUBMITTED', 'APPROVED', 'COMPLETE', 'DECLINED')),
    decline_reason TEXT CHECK (
        (request_status = 'DECLINED' AND decline_reason IS NOT NULL AND length(trim(decline_reason)) > 0)
        OR (request_status <> 'DECLINED' AND decline_reason IS NULL)
    ),
    appointment_date TEXT NOT NULL REFERENCES appointment_days(appointment_date),
    session TEXT NOT NULL CHECK (session IN ('MORNING', 'AFTERNOON')),
    official_name TEXT NOT NULL,
    booking_year INTEGER NOT NULL
);

CREATE INDEX IF NOT EXISTS bookings_by_session ON bookings(appointment_date, session);
CREATE INDEX IF NOT EXISTS bookings_by_resident ON bookings(resident_id);

CREATE TABLE IF NOT EXISTS booking_requirements (
    booking_id INTEGER NOT NULL REFERENCES bookings(booking_id),
    position INTEGER NOT NULL,
    item TEXT NOT NULL,
    PRIMARY KEY (booking_id, position)
);

-- This also protects inserts made through a second connection.
CREATE TRIGGER IF NOT EXISTS check_session_before_booking
BEFORE INSERT ON bookings
BEGIN
    SELECT RAISE(ABORT, 'Appointment date is closed')
    WHERE NOT EXISTS (
        SELECT 1 FROM appointment_days WHERE appointment_date = NEW.appointment_date AND is_open = 1
    );
    SELECT RAISE(ABORT, 'Session is full')
    WHERE (SELECT count(*) FROM bookings
           WHERE appointment_date = NEW.appointment_date AND session = NEW.session) >= 100;
END;

CREATE TRIGGER IF NOT EXISTS check_session_before_move
BEFORE UPDATE OF appointment_date, session ON bookings
WHEN OLD.appointment_date <> NEW.appointment_date OR OLD.session <> NEW.session
BEGIN
    SELECT RAISE(ABORT, 'Appointment date is closed')
    WHERE NOT EXISTS (
        SELECT 1 FROM appointment_days WHERE appointment_date = NEW.appointment_date AND is_open = 1
    );
    SELECT RAISE(ABORT, 'Session is full')
    WHERE (SELECT count(*) FROM bookings
           WHERE appointment_date = NEW.appointment_date AND session = NEW.session) >= 100;
END;
