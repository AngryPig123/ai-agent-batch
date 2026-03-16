drop table blog_post;

CREATE TABLE IF NOT EXISTS blog_post (
                                         id BIGSERIAL PRIMARY KEY,
                                         title TEXT NOT NULL,
                                         description TEXT,
                                         source_path TEXT NOT NULL UNIQUE,
                                         content TEXT NOT NULL,
                                         tags_json TEXT,
                                         updated TIMESTAMP ,
                                         created_at TIMESTAMP NOT NULL DEFAULT NOW(),
                                         updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

select * from blog_post where updated is not null;

select * from blog_post;


