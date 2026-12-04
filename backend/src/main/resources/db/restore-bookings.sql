-- Runs inside the upgrade transaction. Historical appointments may be on closed dates.
DROP TRIGGER IF EXISTS check_session_before_booking;
DROP TRIGGER IF EXISTS check_session_before_move;

INSERT INTO bookings (booking_id, request_id, resident_id, document_type, document_name,
                      purpose, request_status, appointment_date, session, official_name, booking_year)
SELECT booking_id, request_id, resident_id, document_type, document_name,
       purpose, request_status, appointment_date, session, official_name, booking_year
FROM previous_bookings;

INSERT INTO booking_requirements (booking_id, position, item)
SELECT booking_id, position, item FROM previous_booking_requirements;

-- Preserve the last issued reference even if its booking was previously removed.
DELETE FROM sqlite_sequence WHERE name = 'bookings';
INSERT INTO sqlite_sequence (name, seq)
SELECT 'bookings', seq FROM sqlite_sequence WHERE name = 'previous_bookings';

DROP TABLE previous_booking_requirements;
DROP TABLE previous_bookings;
