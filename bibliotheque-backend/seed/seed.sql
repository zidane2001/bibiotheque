-- Compte administrateur et données de démonstration.
-- Ne s'exécute qu'après que le backend a créé les tables (ddl-auto=update).
-- Les noms de tables sont ceux réellement créés par Hibernate (minuscules).

-- Rôles
INSERT INTO role (role_id, role_name)
VALUES (1, 'Admin'), (2, 'User')
ON CONFLICT (role_id) DO NOTHING;

-- Administrateur : mot de passe admin123 (hachage BCrypt)
INSERT INTO users (user_id, username, name, password)
VALUES (1, 'admin', 'Administrateur', '$2b$10$RN5ij7XXjDpRBALhITW.2uzYGontX4U9c9ZRH5i3e.5l6RvkjZ696')
ON CONFLICT (user_id) DO NOTHING;

INSERT INTO user_role (user_id, role_id)
VALUES (1, 1)
ON CONFLICT DO NOTHING;

-- Quelques livres de démonstration
INSERT INTO books (book_id, book_name, book_author, book_genre, no_of_copies)
VALUES
  (1, 'Le Petit Prince', 'Antoine de Saint-Exupéry', 'Conte', 5),
  (2, 'L''Étranger', 'Albert Camus', 'Roman', 3)
ON CONFLICT (book_id) DO NOTHING;

-- On avance le compteur global des identifiants pour éviter toute collision
-- avec les prochains INSERT passés par l'application.
SELECT setval('hibernate_sequence', 100, true);
