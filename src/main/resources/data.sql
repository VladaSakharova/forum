INSERT INTO topics (title, content, created_at) VALUES
                                                    ('Ласкаво просимо на форум', 'Перша тестова тема для обговорення можливостей Spring Framework.', CURRENT_TIMESTAMP),
                                                    ('Робота з PostgreSQL у Spring', 'Обговорення JdbcTemplate, JdbcClient та керування транзакціями.', CURRENT_TIMESTAMP),
                                                    ('Архітектура RESTful API', 'Проєктування ендпоінтів, DTO, валідації та документації OpenAPI.', CURRENT_TIMESTAMP);

INSERT INTO posts (topic_id, author, message, created_at) VALUES
                                                              (1, 'Олена', 'Вітаю всіх учасників! Чудова платформа для обговорення.', CURRENT_TIMESTAMP),
                                                              (1, 'Максим', 'Дякую! Підкажіть, які теми плануєте розглядати далі?', CURRENT_TIMESTAMP),
                                                              (2, 'Влада', 'JdbcClient дуже зручний завдяки fluent API, але JdbcTemplate також корисний для складних маперів.', CURRENT_TIMESTAMP);