CREATE TABLE IF NOT EXISTS bonds (
    bond_id VARCHAR(50) PRIMARY KEY,
    face_value DECIMAL(19, 4) NOT NULL,
    coupon_rate DECIMAL(12, 8) NOT NULL,
    frequency VARCHAR(20) NOT NULL,
    issue_date DATE NOT NULL,
    maturity_date DATE NOT NULL,

    CONSTRAINT chk_bond_face_value
        CHECK (face_value > 0),

    CONSTRAINT chk_bond_coupon_rate
        CHECK (coupon_rate >= 0),

    CONSTRAINT chk_bond_dates
        CHECK (maturity_date > issue_date)
);