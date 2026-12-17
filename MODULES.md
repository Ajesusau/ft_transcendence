Major: Use a framework for both the frontend and backend.
Uso: usamos react, sprinboot

Major: Implement real-time features using WebSockets or similar technology.
Uso: usamos websockets para hacer que la web reaccione a tiempo real a las actualizaciones de pagina y para el chat y foro

Major: Allow users to interact with other users.
Uso: los usuarios tienen un chat, pueden ver us perfes y segui a otros usuarios

Minor: Use an ORM for the database.
Uso: usamos una base de datos de este estilo que es postgreSQL

Minor: Custom-made design system with reusable components, including a proper color palette, typography, and icons (minimum: 10 reusable components).
Uso: componentes reutilizables propios con paleta, tipografía e iconos (mínimo 10 componentes)

Minor: Support for multiple languages 
Uso: Ingles, español y árabe, con sus botones superiores para alternar entre ellos

Minor: Right-to-left (RTL) language support.
Uso: soporte RTL completo para árabe con cambio fluido LTR/RTL

Minor: Support for additional browsers.
Uso: usaremos los dos navegadores extra mas compatibles entre ellos para eitar trabajo extra


Major: Standard user management and authentication.
Uso: se incluye con el sistema de usuarios de chat y puntos de los torneos

Minor: Implement remote authentication with OAuth 2.0 (Google, GitHub, 42, etc.).
Uso: 42, gooogle o gitub, el mas facil para el inicio de sesion


Major: Advanced permissions system
Uso: tenemos adinistradores que suben toreneos apuntan las puntuaciones de los torneos y pueden grstionar foros


Minor: Implement a complete 2FA (Two-Factor Authentication) system for the users.
Uso: autenticación en dos pasos con TOTP (código QR y verificación de 6 dígitos)

Major: Implement WAF/ModSecurity (hardened) + HashiCorp Vault for secrets
Uso: en principio lo hace la mayoria ngix 

Major: Backend as microservices.
Uso: separamos el back en microservicios para que se mas facil manejarlo

Minor: GDPR compliance features.
Uso: exportación de datos en JSON + avatar y eliminación de cuenta con confirmación por correo

Minor/Major (Module of choice): Sistema de torneos personalizado.
Uso: gestión de torneos, inscripciones, sorteo automático de brackets y ranking (1 o 2 puntos según alcance final)