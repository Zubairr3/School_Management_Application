ALTER TABLE admission_enquiries
    ADD COLUMN IF NOT EXISTS reference_code VARCHAR(16);

CREATE UNIQUE INDEX IF NOT EXISTS idx_admission_enquiries_reference_code
    ON admission_enquiries (reference_code);
