# Infirmerie Scolaire

Application web de gestion des rendez-vous medicaux dans une infirmerie scolaire.
Elle gere quatre profils : etudiant, secretaire, infirmier et administration.

## Fonctionnalites

- Etudiant : creation de compte, demande de rendez-vous, suivi de la file d'attente, telechargement de l'ordonnance.
- Secretaire : gestion des reservations et attribution des numeros de passage.
- Infirmier : consultation des patients et redaction des ordonnances (PDF).
- Administration : statistiques et rapports.

## Technologies

- Java 17
- Jakarta EE 10 (Servlet, JSP, JSTL)
- Maven (packaging `war`)
- MySQL 8
- Tomcat 11
- Bootstrap 5 (CDN)

## Prerequis

- JDK 17 ou plus recent
- Maven 3.8 ou plus recent
- MySQL 8 en service
- Tomcat 11 (ou un serveur compatible Jakarta Servlet 6.0)

## Installation

1. Clonez le depot :

   ```bash
   git clone <URL_DU_DEPOT>
   cd infirmerie-scolaire
   ```

2. Creez la base de donnees et les tables :

   ```sql
   CREATE DATABASE infirmerie_scolaire CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

   Les tables utilisees par le code sont : `utilisateur`, `etudiant`, `reservation`, `consultation`.

3. Copiez le fichier d'exemple et renseignez vos valeurs :

   ```bash
   cp .env.example .env
   ```

4. Compilez le projet :

   ```bash
   mvn clean package
   ```

   Le fichier `target/infirmerie-scolaire.war` est genere.

## Execution

1. Definissez les variables d'environnement (ou les proprietes `-D`) :

   ```bash
   export DB_URL="jdbc:mysql://localhost:3306/infirmerie_scolaire?useSSL=false&serverTimezone=UTC"
   export DB_USER="root"
   export DB_PASSWORD="votre_mot_de_passe"
   ```

2. Deployez le fichier WAR dans Tomcat :

   ```bash
   cp target/infirmerie-scolaire.war "$CATALINA_HOME/webapps/"
   "$CATALINA_HOME/bin/startup.sh"
   ```

3. Ouvrez `http://localhost:8080/infirmerie-scolaire/`.

Pour verifier la connexion a la base, lancez `mr.iscae.infirmerie.test.TestDB`.

## Variables d'environnement

| Variable      | Obligatoire | Description                                                        |
|---------------|-------------|--------------------------------------------------------------------|
| `DB_URL`      | Non         | URL JDBC MySQL. Defaut : `jdbc:mysql://localhost:3307/infirmerie_scolaire?useSSL=false&serverTimezone=UTC` |
| `DB_USER`     | Non         | Utilisateur MySQL. Defaut : `root`                                 |
| `DB_PASSWORD` | Non         | Mot de passe MySQL. Defaut : vide                                  |

Si une variable est absente, l'application utilise la valeur par defaut indiquee.
Ne commitez jamais de mot de passe reel : seul `.env.example` est versionne.

## Structure du projet

```
src/main/java/mr/iscae/infirmerie/
  controller/   Servlets (login, etudiant, secretaire, infirmier, admin)
  filter/       Filtre d'authentification et de role
  model/        Entites
  repository/   Acces a la base MySQL
  service/      Logique metier
  util/         Connexion a la base et hachage des mots de passe
src/main/webapp/
  WEB-INF/views/ Pages JSP par role
  WEB-INF/web.xml
  index.jsp     Page d'accueil
```

## Remarque de securite

Les mots de passe sont hashes en MD5 (`PasswordUtil`). Pour un usage reel, utilisez
un algorithme adapte comme BCrypt ou Argon2.

## Licence

MIT. Voir le fichier [LICENSE](LICENSE).
