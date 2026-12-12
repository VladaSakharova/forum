DROP TABLE IF EXISTS posts;
DROP TABLE IF EXISTS topics;

CREATE TABLE topics (
                        id BIGSERIAL PRIMARY KEY,
                        title VARCHAR(150) NOT NULL,
                        content VARCHAR(1000),
                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE posts (
                       id BIGSERIAL PRIMARY KEY,
                       topic_id BIGINT NOT NULL REFERENCES topics(id) ON DELETE CASCADE,
                       author VARCHAR(100) NOT NULL,
                       message VARCHAR(2000) NOT NULL,
                       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);