CREATE
EXTENSION IF NOT EXISTS "pgcrypto";

CREATE
OR REPLACE FUNCTION fn_set_updated_date()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_date
= NOW();
RETURN NEW;
END;
$$
LANGUAGE plpgsql;

CREATE TABLE users
(
    id           BIGSERIAL PRIMARY KEY,
    username     VARCHAR(150) NOT NULL UNIQUE,
    email        VARCHAR(254) NOT NULL UNIQUE,
    password     VARCHAR(128) NOT NULL,
    active       BOOLEAN               DEFAULT TRUE,
    first_name   VARCHAR(150) NOT NULL DEFAULT '',
    last_name    VARCHAR(150) NOT NULL DEFAULT '',
    avatar       VARCHAR(255) NULL,
    role         VARCHAR(20)  NOT NULL DEFAULT 'STUDENT' CHECK (role IN ('ADMIN', 'INSTRUCTOR', 'STUDENT')),
    is_verified  BOOLEAN      NOT NULL DEFAULT FALSE,
    verified_at  TIMESTAMP NULL,
    verified_by  BIGINT NULL REFERENCES users(id) ON DELETE SET NULL,
    created_date TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_date TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TRIGGER trg_users_updated_date
    BEFORE UPDATE
    ON users
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_date();

CREATE INDEX idx_users_role ON users (role);
CREATE INDEX idx_users_is_verified ON users (is_verified);

CREATE TABLE authentication
(
    id            BIGSERIAL PRIMARY KEY,
    user_id       BIGINT       NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    provider      VARCHAR(50)  NOT NULL,
    uid           VARCHAR(255) NOT NULL,
    access_token  TEXT         NOT NULL,
    refresh_token TEXT NULL,
    expires_at    TIMESTAMP NULL,
    active        BOOLEAN      NOT NULL DEFAULT TRUE,
    created_date  TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_date  TIMESTAMP    NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_authentication_provider_uid UNIQUE (provider, uid)
);

CREATE TRIGGER trg_authentication_updated_date
    BEFORE UPDATE
    ON authentication
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_date();

CREATE INDEX idx_authentication_user_id ON authentication (user_id);

CREATE TABLE category
(
    id           BIGSERIAL PRIMARY KEY,
    name         VARCHAR(50) NOT NULL UNIQUE,
    active       BOOLEAN     NOT NULL DEFAULT TRUE,
    created_date TIMESTAMP   NOT NULL DEFAULT NOW(),
    updated_date TIMESTAMP   NOT NULL DEFAULT NOW()
);

CREATE TRIGGER trg_category_updated_date
    BEFORE UPDATE
    ON category
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_date();

CREATE TABLE tag
(
    id           BIGSERIAL PRIMARY KEY,
    name         VARCHAR(50) NOT NULL UNIQUE,
    active       BOOLEAN     NOT NULL DEFAULT TRUE,
    created_date TIMESTAMP   NOT NULL DEFAULT NOW(),
    updated_date TIMESTAMP   NOT NULL DEFAULT NOW()
);

CREATE TRIGGER trg_tag_updated_date
    BEFORE UPDATE
    ON tag
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_date();

CREATE TABLE course
(
    id            BIGSERIAL PRIMARY KEY,
    instructor_id BIGINT         NOT NULL REFERENCES users (id) ON DELETE RESTRICT,
    category_id   BIGINT         NOT NULL REFERENCES category (id) ON DELETE RESTRICT,
    subject       VARCHAR(255)   NOT NULL,
    description   TEXT           NOT NULL,
    image         VARCHAR(255) NULL,
    video         VARCHAR(500) NULL,
    duration      INTEGER        NOT NULL DEFAULT 0,
    price         DECIMAL(10, 2) NOT NULL DEFAULT 0,
    active        BOOLEAN        NOT NULL DEFAULT TRUE,
    created_date  TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_date  TIMESTAMP      NOT NULL DEFAULT NOW()
);

CREATE TRIGGER trg_course_updated_date
    BEFORE UPDATE
    ON course
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_date();

CREATE INDEX idx_course_instructor_id ON course (instructor_id);
CREATE INDEX idx_course_category_id ON course (category_id);
CREATE INDEX idx_course_price ON course (price);
CREATE INDEX idx_course_subject ON course (subject);

CREATE TABLE lesson
(
    id           BIGSERIAL PRIMARY KEY,
    course_id    BIGINT       NOT NULL REFERENCES course (id) ON DELETE CASCADE,
    subject      VARCHAR(255) NOT NULL,
    content      TEXT         NOT NULL,
    image        VARCHAR(255) NULL,
    video        VARCHAR(500) NULL,
    "order"      INTEGER      NOT NULL DEFAULT 0,
    active       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_date TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_date TIMESTAMP    NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_lesson_course_order UNIQUE (course_id, "order")
);

CREATE TRIGGER trg_lesson_updated_date
    BEFORE UPDATE
    ON lesson
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_date();

CREATE INDEX idx_lesson_course_id ON lesson (course_id);

CREATE TABLE lesson_tag
(
    lesson_id BIGINT NOT NULL REFERENCES lesson (id) ON DELETE CASCADE,
    tag_id    BIGINT NOT NULL REFERENCES tag (id) ON DELETE CASCADE,
    PRIMARY KEY (lesson_id, tag_id)
);

CREATE TABLE manage_course
(
    id           BIGSERIAL PRIMARY KEY,
    student_id   BIGINT      NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    course_id    BIGINT      NOT NULL REFERENCES course (id) ON DELETE CASCADE,
    status       VARCHAR(20) NOT NULL DEFAULT 'UNENROLLED'
        CHECK (status IN ('UNENROLLED', 'ENROLLED', 'COMPLETED')),
    active       BOOLEAN     NOT NULL DEFAULT TRUE,
    created_date TIMESTAMP   NOT NULL DEFAULT NOW(),
    updated_date TIMESTAMP   NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_manage_course_student_course UNIQUE (student_id, course_id)
);

CREATE TRIGGER trg_manage_course_updated_date
    BEFORE UPDATE
    ON manage_course
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_date();

CREATE INDEX idx_manage_course_student_id ON manage_course (student_id);
CREATE INDEX idx_manage_course_course_id ON manage_course (course_id);

CREATE TABLE lesson_progress
(
    id           BIGSERIAL PRIMARY KEY,
    student_id   BIGINT      NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    lesson_id    BIGINT      NOT NULL REFERENCES lesson (id) ON DELETE CASCADE,
    status       VARCHAR(20) NOT NULL DEFAULT 'NOT_STARTED'
        CHECK (status IN ('NOT_STARTED', 'IN_PROGRESS', 'COMPLETED')),
    active       BOOLEAN     NOT NULL DEFAULT TRUE,
    created_date TIMESTAMP   NOT NULL DEFAULT NOW(),
    updated_date TIMESTAMP   NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_lesson_progress_student_lesson UNIQUE (student_id, lesson_id)
);

CREATE TRIGGER trg_lesson_progress_updated_date
    BEFORE UPDATE
    ON lesson_progress
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_date();

CREATE INDEX idx_lesson_progress_student_id ON lesson_progress (student_id);
CREATE INDEX idx_lesson_progress_lesson_id ON lesson_progress (lesson_id);

CREATE TABLE comment
(
    id           BIGSERIAL PRIMARY KEY,
    user_id      BIGINT    NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    lesson_id    BIGINT    NOT NULL REFERENCES lesson (id) ON DELETE CASCADE,
    content      TEXT      NOT NULL,
    active       BOOLEAN   NOT NULL DEFAULT TRUE,
    created_date TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_date TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TRIGGER trg_comment_updated_date
    BEFORE UPDATE
    ON comment
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_date();

CREATE INDEX idx_comment_lesson_id ON comment (lesson_id);
CREATE INDEX idx_comment_user_id ON comment (user_id);

CREATE TABLE emotion
(
    id           BIGSERIAL PRIMARY KEY,
    user_id      BIGINT      NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    content_type VARCHAR(50) NOT NULL
        CHECK (content_type IN ('comment', 'lesson')),
    object_id    BIGINT      NOT NULL,
    type         SMALLINT    NOT NULL
        CHECK (type IN (1, 2, 3, 4)),
    active       BOOLEAN     NOT NULL DEFAULT TRUE,
    created_date TIMESTAMP   NOT NULL DEFAULT NOW(),
    updated_date TIMESTAMP   NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_emotion_user_target UNIQUE (user_id, content_type, object_id)
);

CREATE TRIGGER trg_emotion_updated_date
    BEFORE UPDATE
    ON emotion
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_date();

CREATE INDEX idx_emotion_target ON emotion (content_type, object_id);
CREATE INDEX idx_emotion_user_id ON emotion (user_id);

CREATE TABLE transaction
(
    id                      BIGSERIAL PRIMARY KEY,
    user_id                 BIGINT         NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    order_code              VARCHAR(100) UNIQUE NULL,
    total_amount            DECIMAL(10, 2) NOT NULL DEFAULT 0,
    currency                VARCHAR(10)    NOT NULL,
    status                  SMALLINT       NOT NULL DEFAULT 1
        CHECK (status IN (1, 2, 3)),
    provider                VARCHAR(20)    NOT NULL,
    provider_transaction_id VARCHAR(100) UNIQUE NULL,
    active                  BOOLEAN        NOT NULL DEFAULT TRUE,
    created_date            TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_date            TIMESTAMP      NOT NULL DEFAULT NOW()
);

CREATE TRIGGER trg_transaction_updated_date
    BEFORE UPDATE
    ON transaction
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_date();

CREATE INDEX idx_transaction_user_id ON transaction (user_id);
CREATE INDEX idx_transaction_status ON transaction (status);
CREATE INDEX idx_transaction_created_date ON transaction (created_date);

CREATE TABLE transaction_detail
(
    id                BIGSERIAL PRIMARY KEY,
    transaction_id    BIGINT         NOT NULL REFERENCES transaction (id) ON DELETE CASCADE,
    course_id         BIGINT NULL REFERENCES course(id) ON DELETE SET NULL,
    price_at_purchase DECIMAL(10, 2) NOT NULL,
    active            BOOLEAN        NOT NULL DEFAULT TRUE,
    created_date      TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_date      TIMESTAMP      NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_transaction_detail_transaction_course UNIQUE (transaction_id, course_id)
);

CREATE TRIGGER trg_transaction_detail_updated_date
    BEFORE UPDATE
    ON transaction_detail
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_date();

CREATE INDEX idx_transaction_detail_transaction_id ON transaction_detail (transaction_id);
CREATE INDEX idx_transaction_detail_course_id ON transaction_detail (course_id);