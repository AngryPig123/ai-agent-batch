CREATE TABLE IF NOT EXISTS blog_post (
    id VARCHAR(50) PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    source_path TEXT NOT NULL,
    content TEXT NOT NULL,
    date_text VARCHAR(50),
    tags_json TEXT,
    updated TIMESTAMP NOT NULL DEFAULT NOW(),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);