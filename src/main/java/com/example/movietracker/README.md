# Movie Tracker Backend (DB-enabled)

This Spring Boot project includes:
- Google OAuth login (Spring Security + OAuth2)
- PostgreSQL persistence (Spring Data JPA)
- Group, Movie, User models with endpoints for group creation, invites, joining, adding movies, voting, and reviews.

## Quick start

1. Create PostgreSQL database `movie_tracker` and update credentials in `src/main/resources/application.yml`.
2. Configure Google OAuth client id & secret in `application.yml`.
3. Run:
   mvn spring-boot:run

APIs are under `/api/groups/**` and require login via Google (open `/api/groups/create` in browser to trigger login flow).
