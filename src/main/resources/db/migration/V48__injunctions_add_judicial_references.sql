ALTER TABLE injunctions
    ADD COLUMN district_id UUID REFERENCES districts(id),
    ADD COLUMN court_id UUID REFERENCES courts(id),
    ADD COLUMN judge_id UUID REFERENCES judges(id);

CREATE INDEX idx_injunctions_district_id ON injunctions (district_id);
CREATE INDEX idx_injunctions_court_id ON injunctions (court_id);
CREATE INDEX idx_injunctions_judge_id ON injunctions (judge_id);
