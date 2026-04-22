INSERT INTO roles (name)
VALUES ('ADMIN'),
       ('GUIDE'),
       ('GUEST');

INSERT INTO users (username, api_key, enabled)
VALUES ('admin', 'ADMIN-KEY-123', TRUE),
       ('guide', 'GUIDE-KEY-123', TRUE),
       ('guest', 'GUEST-KEY-123', TRUE);

INSERT INTO user_roles (user_id, role_id)
VALUES (1, 1),
       (2, 2),
       (3, 3);