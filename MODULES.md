# Selected Modules — ft_transcendence

1. **Major:** Use a framework for both the frontend and backend.
   - *Usage:* React for the frontend and Spring Boot for the backend.

2. **Major:** Implement real-time features using WebSockets or similar technology.
   - *Usage:* WebSockets (STOMP) for real-time UI updates, live presence, friendships, tournaments, and chat.

3. **Major:** Allow users to interact with other users.
   - *Usage:* Users can chat in real time, view user profiles, and add/manage friends.

4. **Minor:** Use an ORM for the database.
   - *Usage:* Spring Data JPA (Hibernate) ORM connected to a PostgreSQL database.

5. **Minor:** Support for multiple languages.
   - *Usage:* English, Spanish, and Arabic, with a top navigation switcher to toggle between them.

6. **Minor:** Right-to-left (RTL) language support.
   - *Usage:* Complete RTL layout support for Arabic with seamless LTR/RTL switching.

7. **Minor:** Support for additional browsers.
   - *Usage:* Full compatibility across two additional modern browsers (Mozilla Firefox and Microsoft Edge) alongside Google Chrome.

8. **Major:** Standard user management and authentication.
   - *Usage:* Secure registration/login, profile & avatar management, friends with online status, integrated with chat and tournament points.

9. **Minor:** Implement remote authentication with OAuth 2.0 (Google, GitHub, 42, etc.).
   - *Usage:* Remote sign-in implemented via 42 Intra OAuth 2.0.

10. **Major:** Advanced permissions system.
    - *Usage:* Role-based access (`USER` / `ADMIN`) where administrators manage users, create/manage tournaments, and record tournament scores.

11. **Minor:** Implement a complete 2FA (Two-Factor Authentication) system for the users.
    - *Usage:* TOTP two-factor authentication with QR code setup and 6-digit code verification.

12. **Major:** Implement WAF/ModSecurity (hardened) + HashiCorp Vault for secrets.
    - *Usage:* Handled via Nginx configured with hardened OWASP ModSecurity WAF, paired with HashiCorp Vault for secret isolation.

13. **Major:** Backend as microservices.
    - *Usage:* Backend split into independent microservices (`user-service`, `social-service`, `tournament-service`, `websockets-service`) for modularity and maintainability.

14. **Minor:** GDPR compliance features.
    - *Usage:* Personal data export (JSON + avatar) via email and cascading account deletion with email confirmation.

15. **Minor/Major (Module of choice):** Custom tournament management system.
    - *Usage:* Custom real-world tournament management, inscriptions, automated bracket draw, match scoring, and rankings (1 or 2 points depending on final evaluation scope).
