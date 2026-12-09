-- =========================================================
-- BarrioPulse
-- V1: Initial database schema
-- PostgreSQL 16
-- =========================================================

-- 1. INSTRUCTOR
-- Instructor account and authentication information.
CREATE TABLE instructor (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    organization_name VARCHAR(255),
    role VARCHAR(30) NOT NULL DEFAULT 'INSTRUCTOR'
        CHECK (role IN ('INSTRUCTOR', 'ADMIN')),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);


-- 2. OFFERING
-- Wellness classes offered by instructors.
CREATE TABLE offering (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    instructor_id UUID NOT NULL REFERENCES instructor(id) ON DELETE CASCADE,
    class_type VARCHAR(100) NOT NULL,
    days TEXT[] NOT NULL DEFAULT '{}',
    time_windows TEXT[] NOT NULL DEFAULT '{}',
    price_band VARCHAR(30),
    language VARCHAR(20),
    community_area VARCHAR(100),
    zip VARCHAR(5),
    capacity INTEGER,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);


-- 3. SURVEY
-- Survey definitions created by instructors.
CREATE TABLE survey (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    instructor_id UUID NOT NULL REFERENCES instructor(id) ON DELETE CASCADE,
    title_en VARCHAR(255) NOT NULL,
    title_es VARCHAR(255),
    description_en TEXT,
    description_es TEXT,
    public_token UUID NOT NULL UNIQUE DEFAULT gen_random_uuid(),
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT'
        CHECK (status IN ('DRAFT', 'ACTIVE', 'CLOSED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);


-- 4. QUESTION
-- Shared bilingual question bank and instructor custom questions.
CREATE TABLE question (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    question_code VARCHAR(100) UNIQUE,
    question_text_en TEXT NOT NULL,
    question_text_es TEXT,
    question_type VARCHAR(30) NOT NULL,
    options JSONB,
    is_custom BOOLEAN NOT NULL DEFAULT FALSE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);


-- 5. SURVEY_QUESTION
-- Associates questions with surveys and preserves display order.
CREATE TABLE survey_question (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    survey_id UUID NOT NULL REFERENCES survey(id) ON DELETE CASCADE,
    question_id UUID NOT NULL REFERENCES question(id),
    display_order INTEGER NOT NULL,
    is_required BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_survey_question UNIQUE (survey_id, question_id),
    CONSTRAINT uq_survey_question_order UNIQUE (survey_id, display_order)
);


-- 6. RESPONSE
-- Anonymous canonical survey response.
-- No respondent name, email, phone, or street address.
CREATE TABLE response (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    survey_id UUID NOT NULL REFERENCES survey(id) ON DELETE CASCADE,

    submitted_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    source VARCHAR(20) NOT NULL
        CHECK (source IN ('in_app', 'upload')),

    language VARCHAR(2) NOT NULL
        CHECK (language IN ('en', 'es')),

    age_confirmed BOOLEAN NOT NULL
        CHECK (age_confirmed = TRUE),

    zip VARCHAR(5),
    community_area VARCHAR(100),

    interests TEXT[] NOT NULL DEFAULT '{}',
    preferred_days TEXT[] NOT NULL DEFAULT '{}',
    preferred_windows TEXT[] NOT NULL DEFAULT '{}',

    max_price_band VARCHAR(20)
        CHECK (
            max_price_band IS NULL OR
            max_price_band IN (
                'free_only', '1_5', '6_10',
                '11_15', '16_20', '21_plus'
            )
        ),

    class_language VARCHAR(10)
        CHECK (
            class_language IS NULL OR
            class_language IN ('es', 'en', 'either')
        ),

    travel_mode VARCHAR(20)
        CHECK (
            travel_mode IS NULL OR
            travel_mode IN (
                'walk', 'bus_train', 'drive',
                'rideshare', 'bike', 'other'
            )
        ),

    max_travel_band VARCHAR(20)
        CHECK (
            max_travel_band IS NULL OR
            max_travel_band IN (
                'under_10', '10_20', '21_30', '31_plus'
            )
        ),

    barriers TEXT[] NOT NULL DEFAULT '{}',

    age_band VARCHAR(20)
        CHECK (
            age_band IS NULL OR
            age_band IN (
                '18_24', '25_34', '35_44',
                '45_54', '55_64', '65_plus', 'prefer_not'
            )
        ),

    heard_about VARCHAR(30),

    custom_1 TEXT,
    custom_2 TEXT,
    custom_3 TEXT,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);


-- 7. RESPONSE_ANSWER
-- Stores individual answers associated with survey questions.
CREATE TABLE response_answer (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    response_id UUID NOT NULL REFERENCES response(id) ON DELETE CASCADE,
    question_id UUID NOT NULL REFERENCES question(id),
    answer_value JSONB NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_response_question UNIQUE (response_id, question_id)
);


-- 8. UPLOAD_BATCH
-- Tracks CSV, JSON, and XLSX imports.
CREATE TABLE upload_batch (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    instructor_id UUID NOT NULL REFERENCES instructor(id) ON DELETE CASCADE,
    survey_id UUID REFERENCES survey(id) ON DELETE SET NULL,
    original_filename VARCHAR(255) NOT NULL,
    file_type VARCHAR(20) NOT NULL
        CHECK (file_type IN ('CSV', 'JSON', 'XLSX')),
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING'
        CHECK (
            status IN (
                'PENDING', 'PROCESSING',
                'COMPLETED', 'FAILED'
            )
        ),
    total_rows INTEGER NOT NULL DEFAULT 0,
    accepted_rows INTEGER NOT NULL DEFAULT 0,
    rejected_rows INTEGER NOT NULL DEFAULT 0,
    validation_report JSONB,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);


-- 9. COLUMN_MAPPING
-- Saves reusable upload column mappings per instructor.
CREATE TABLE column_mapping (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    instructor_id UUID NOT NULL REFERENCES instructor(id) ON DELETE CASCADE,
    mapping_name VARCHAR(150) NOT NULL,
    source_columns JSONB NOT NULL,
    target_mapping JSONB NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_instructor_mapping_name
        UNIQUE (instructor_id, mapping_name)
);


-- 10. DATASET_VERSION
-- Tracks normalized dataset versions for reproducible analytics.
CREATE TABLE dataset_version (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    instructor_id UUID NOT NULL REFERENCES instructor(id) ON DELETE CASCADE,
    survey_id UUID REFERENCES survey(id) ON DELETE SET NULL,
    upload_batch_id UUID REFERENCES upload_batch(id) ON DELETE SET NULL,
    version_number INTEGER NOT NULL,
    record_count INTEGER NOT NULL DEFAULT 0,
    normalization_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_dataset_version
        UNIQUE (instructor_id, survey_id, version_number)
);


-- 11. REPORT
-- Stores metadata for generated PDF and CSV reports.
CREATE TABLE report (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    instructor_id UUID NOT NULL REFERENCES instructor(id) ON DELETE CASCADE,
    survey_id UUID REFERENCES survey(id) ON DELETE SET NULL,
    dataset_version_id UUID REFERENCES dataset_version(id) ON DELETE SET NULL,
    report_type VARCHAR(20) NOT NULL
        CHECK (report_type IN ('PDF', 'CSV')),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
        CHECK (status IN ('PENDING', 'GENERATING', 'COMPLETED', 'FAILED')),
    file_name VARCHAR(255),
    file_location TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);


-- =========================================================
-- INDEXES
-- =========================================================

CREATE INDEX idx_offering_instructor
    ON offering(instructor_id);

CREATE INDEX idx_survey_instructor
    ON survey(instructor_id);

CREATE INDEX idx_survey_public_token
    ON survey(public_token);

CREATE INDEX idx_response_survey
    ON response(survey_id);

CREATE INDEX idx_response_zip
    ON response(zip);

CREATE INDEX idx_response_submitted_at
    ON response(submitted_at);

CREATE INDEX idx_response_answer_response
    ON response_answer(response_id);

CREATE INDEX idx_upload_batch_instructor
    ON upload_batch(instructor_id);

CREATE INDEX idx_dataset_version_survey
    ON dataset_version(survey_id);

CREATE INDEX idx_report_instructor
    ON report(instructor_id);

-- =========================================================
-- END OF V1
-- =========================================================