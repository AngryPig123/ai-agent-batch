drop table blog_post;

CREATE TABLE IF NOT EXISTS blog_post
(
    id          BIGSERIAL PRIMARY KEY,
    title       TEXT      NOT NULL,
    description TEXT,
    source_path TEXT      NOT NULL UNIQUE,
    content     TEXT      NOT NULL,
    tags_json   TEXT,
    updated     TIMESTAMP,
    created_at  TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP NOT NULL DEFAULT NOW()
);

select * from blog_post;


drop table blog_post_chunk;

create table blog_post_chunk
(
    id            BIGSERIAL PRIMARY KEY,
    blog_post_id  BIGINT      NOT NULL REFERENCES blog_post (id) ON DELETE CASCADE,
    chunk_index   INT         NOT NULL,
    section_title TEXT,
    title         TEXT        NOT NULL,
    embedding     VECTOR(768) NOT NULL,
    created_at    TIMESTAMP   NOT NULL DEFAULT NOW()
);

select * from blog_post_chunk;

