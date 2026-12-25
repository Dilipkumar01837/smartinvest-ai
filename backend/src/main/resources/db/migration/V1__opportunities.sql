CREATE TABLE opportunities (
  id VARCHAR(16) PRIMARY KEY,
  name VARCHAR(160) NOT NULL,
  unit_price INTEGER NOT NULL CHECK (unit_price > 0),
  units_left INTEGER NOT NULL CHECK (units_left >= 0),
  return_min INTEGER NOT NULL,
  return_max INTEGER NOT NULL CHECK (return_max >= return_min),
  risk VARCHAR(12) NOT NULL CHECK (risk IN ('LOW','MEDIUM','HIGH')),
  lock_months INTEGER NOT NULL CHECK (lock_months > 0),
  exit_terms VARCHAR(500) NOT NULL
);
INSERT INTO opportunities VALUES
('OPP-101', 'Bengaluru Cold Storage Fund', 25000, 40, 9, 11, 'LOW', 24, 'Units can be sold back only after the lock-in, subject to buyer availability.'),
('OPP-102', 'Vintage Whisky Cask Pool', 50000, 3, 12, 16, 'MEDIUM', 60, 'No early exit.'),
('OPP-103', 'Indie Film Slate 2027', 10000, 500, 0, 30, 'HIGH', 36, 'Returns depend on box office and capital can be lost.');
