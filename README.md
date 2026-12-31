# Projet de départ du TP 07 B (noté) — demo-data-access

L'état du projet à la fin du TP 07 : `FournisseurDaoJpa` substituée à la version JDBC, ses tests
verts, `Article` mappée sans sa colonne `id_fou`. Partez de ce dossier si votre projet ne compile
pas : tout le monde commence l'évaluation au même point.

## Contenu

| Paquet     | Classes                                                                        |
| ---------- | ------------------------------------------------------------------------------ |
| `infra`    | `Env`, `Db` (pool HikariCP), `Jpa` (fabrique en `validate`, trois entités)     |
| `domain`   | `Fournisseur`, `Adresse`, `Article`, `Bon`, `Statut`                           |
| `dao`      | `FournisseurDao`, `ArticleDao`, `PersistenceFailure`                           |
| `dao.jdbc` | `Tx`, `FournisseurDaoJdbc`, `ArticleDaoJdbc`, `BonDaoJdbc`                     |
| `dao.jpa`  | `FournisseurDaoJpa`                                                            |
| `app`      | les programmes d'essai des TP 01 à 07, dont `EssaiArticles`, encore branché sur `ArticleDaoJdbc` |
| tests      | `IdentiteTest` (TP 06), `SubstitutionTest` et `EtatsTest` (TP 07)              |

## Mise en route

1. Copiez le contenu de ce dossier dans votre dépôt `demo-data-access`, à la place de vos
   sources. Gardez votre `NOTES.md`.
2. `mvn -q test-compile` passe.
3. Base démarrée (`env/`, `docker compose up -d`). Depuis un terminal (bash, WSL, Git Bash) :
   ```bash
   DB_URL='jdbc:mariadb://localhost:3306/compta?useServerPrepStmts=true&connectionTimeZone=SERVER' DB_USER=app DB_PASSWORD=app mvn test
   ```
   Les tests passent au vert, et la base garde ses 4 fournisseurs et 12 articles.
4. Un commit : « Reprendre le projet de départ du TP 07 B ».
