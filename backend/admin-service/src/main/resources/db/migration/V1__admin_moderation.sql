-- Таблицы модерации (отдельно от users; схема authdb, ddl в auth — через Flyway admin-service)
CREATE TABLE admin_blocked_messages (
    id UUID PRIMARY KEY,
    chat_id VARCHAR(255) NOT NULL,
    sender_id UUID NOT NULL,
    score DOUBLE PRECISION NOT NULL,
    preview TEXT,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_admin_blocked_messages_created_at ON admin_blocked_messages (created_at DESC);

-- Жалобы MVP: заполняется отдельными флоу/ручками; GET возвращает список из БД
CREATE TABLE admin_complaints_mvp (
    id UUID PRIMARY KEY,
    reporter_id UUID,
    target_user_id UUID,
    reason VARCHAR(64),
    details TEXT,
    status VARCHAR(32) NOT NULL DEFAULT 'OPEN',
    created_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_admin_complaints_mvp_created_at ON admin_complaints_mvp (created_at DESC);
