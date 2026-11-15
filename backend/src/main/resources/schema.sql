CREATE TABLE IF NOT EXISTS students (
id TEXT PRIMARY KEY NOT NULL,
name TEXT NOT NULL,
email TEXT NOT NULL UNIQUE,
department TEXT NOT NULL,
status TEXT NOT NULL,
usn TEXT NOT NULL UNIQUE,
year INTEGER NOT NULL
);@@
CREATE TABLE IF NOT EXISTS faculty (
id TEXT PRIMARY KEY NOT NULL,
name TEXT NOT NULL,
email TEXT NOT NULL UNIQUE,
department TEXT NOT NULL,
status TEXT NOT NULL,
designation TEXT NOT NULL
);@@
CREATE TABLE IF NOT EXISTS courses (
id TEXT PRIMARY KEY NOT NULL,
title TEXT NOT NULL,
code TEXT NOT NULL UNIQUE,
department TEXT NOT NULL,
facultyId TEXT NOT NULL REFERENCES faculty(id) ON DELETE RESTRICT,
semester INTEGER NOT NULL,
credits INTEGER NOT NULL,
seats INTEGER NOT NULL,
enrolled INTEGER NOT NULL,
CHECK(enrolled >= 0 AND seats >= enrolled)
);@@
CREATE TABLE IF NOT EXISTS resources (
id TEXT PRIMARY KEY NOT NULL,
name TEXT NOT NULL,
type TEXT NOT NULL,
building TEXT NOT NULL,
capacity INTEGER NOT NULL,
status TEXT NOT NULL
);@@
CREATE TABLE IF NOT EXISTS activities (
id TEXT PRIMARY KEY NOT NULL,
title TEXT NOT NULL,
category TEXT NOT NULL,
date TEXT NOT NULL,
venue TEXT NOT NULL,
organizer TEXT NOT NULL,
status TEXT NOT NULL
);@@
CREATE TABLE IF NOT EXISTS bookings (
id TEXT PRIMARY KEY NOT NULL,
resourceId TEXT NOT NULL REFERENCES resources(id) ON DELETE RESTRICT,
date TEXT NOT NULL,
start INTEGER NOT NULL,
end INTEGER NOT NULL,
purpose TEXT NOT NULL,
bookedBy TEXT NOT NULL,
CHECK(start >= 8 AND end <= 18 AND end > start)
);@@
CREATE INDEX IF NOT EXISTS booking_lookup ON bookings(resourceId,date,start,end);@@
CREATE TRIGGER IF NOT EXISTS booking_overlap_insert BEFORE INSERT ON bookings
WHEN EXISTS(SELECT 1 FROM bookings WHERE resourceId=NEW.resourceId AND date=NEW.date AND id != NEW.id AND NEW.start < end AND NEW.end > start)
BEGIN SELECT RAISE(ABORT,'Booking overlaps an existing reservation'); END;@@
CREATE TRIGGER IF NOT EXISTS booking_unavailable_insert BEFORE INSERT ON bookings
WHEN NOT EXISTS(SELECT 1 FROM resources WHERE id=NEW.resourceId AND status='Available')
BEGIN SELECT RAISE(ABORT,'Resource unavailable'); END;@@
CREATE TRIGGER IF NOT EXISTS booking_overlap_update BEFORE UPDATE ON bookings
WHEN EXISTS(SELECT 1 FROM bookings WHERE resourceId=NEW.resourceId AND date=NEW.date AND id != NEW.id AND NEW.start < end AND NEW.end > start)
BEGIN SELECT RAISE(ABORT,'Booking overlaps an existing reservation'); END;@@
CREATE TRIGGER IF NOT EXISTS booking_unavailable_update BEFORE UPDATE ON bookings
WHEN NOT EXISTS(SELECT 1 FROM resources WHERE id=NEW.resourceId AND status='Available')
BEGIN SELECT RAISE(ABORT,'Resource unavailable'); END;@@

CREATE TABLE IF NOT EXISTS app_meta (key TEXT PRIMARY KEY);@@
CREATE TABLE IF NOT EXISTS user_accounts (
uid TEXT PRIMARY KEY, email TEXT NOT NULL, name TEXT NOT NULL,
status TEXT NOT NULL CHECK(status IN ('PENDING','APPROVED','REJECTED')),
createdAt TEXT NOT NULL, reviewedAt TEXT, reviewedBy TEXT
);@@
CREATE TABLE IF NOT EXISTS resource_requests (
id TEXT PRIMARY KEY, userId TEXT NOT NULL REFERENCES user_accounts(uid), email TEXT NOT NULL,
resourceId TEXT NOT NULL REFERENCES resources(id) ON DELETE RESTRICT,
date TEXT NOT NULL, start INTEGER NOT NULL, end INTEGER NOT NULL, purpose TEXT NOT NULL,
status TEXT NOT NULL CHECK(status IN ('PENDING','APPROVED','REJECTED')),
createdAt TEXT NOT NULL, reviewedAt TEXT, reviewedBy TEXT, reviewNote TEXT, bookingId TEXT,
CHECK(start >= 8 AND end <= 18 AND end > start)
);@@
CREATE INDEX IF NOT EXISTS request_owner ON resource_requests(userId,createdAt);@@
