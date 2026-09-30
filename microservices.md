Servicio de Identidad y Usuarios (Auth/Profile): Tu puerta de entrada. Gestiona el inicio de sesión
, el registro, la seguridad (tokens JWT), la recuperación de contraseñas y toda la información de los 
perfiles (avatares, información personal, roles de administrador o jugador).

Servicio de Comunicación (Chat): Exclusivo para la mensajería en tiempo real.
Al requerir conexiones bidireccionales y constantes (habitualmente mediante WebSockets), 
separarlo evita consumir la memoria y los recursos de red que necesitan los demás servicios 
basados en peticiones HTTP tradicionales.

Servicio de Torneos (Bracket Manager): El motor lógico de tu idea principal. Se encarga de la creación 
del evento, el control de cupos de inscripción, el algoritmo de emparejamiento automático (generando 
el árbol exacto de octavos, cuartos, semifinal y final) y la actualización del estado del cuadro cuando 
los jugadores introducen el resultado de su partido físico.

Servicio de Comunidad (Tablón/Foro): Un módulo más sencillo y estructurado (tipo foro o blog). 
Gestiona exclusivamente las publicaciones de eventos, los hilos de anuncios y los comentarios o 
interacciones de los usuarios en esos tablones.

1. Servicio de Identidad y Autenticación (auth-service / user-service)Qué hace: Es la puerta de entrada para la seguridad y las 
credenciales.Módulos del subject que cubre:Standard user management and authentication (contraseñas, hashes, sesiones).   Implement 
remote authentication with OAuth 2.0 (inicio de sesión con 42, Google, GitHub).   Implement a complete 2FA system (verificación en dos
pasos por correo, si se decide implementar).

2. Servicio Social, Perfiles y Comunidad (social-service / community-service)Qué hace: Agrupa todo el ecosistema de interacción entre 
usuarios, relaciones y mensajería.Módulos del subject que cubre:Advanced permissions system & Organization system 
(roles de usuario, moderadores, administradores y gestión de permisos).   Allow users to interact with other users (perfiles públicos, 
visualización de información de usuario, sistema de amigos, seguidores y seguidos).   Advanced chat features (chats en tiempo real
mediante WebSockets, historial de mensajes, invitaciones a partidas y notificaciones directas)

3. Servicio de Torneos y Gestión de Datos (tournament-service)Qué hace: El motor lógico para las competiciones y la manipulación de
archivos.Módulos del subject que cubre:Implement a tournament system (creación de eventos, cupos, generación automática de
brackets/emparejamientos de octavos, cuartos, semifinales y final).   Data export and import functionality (subida y bajada de tablas
de puntuaciones y rankings mediante archivos CSV).

4. Servicio de Analíticas y Estadísticas (analytics-service)Qué hace: Procesa y visualiza el rendimiento histórico de los usuarios y de
la plataforma.Módulos del subject que cubre:Game statistics and match history (historial de partidas, victorias, derrotas, niveles y 
tablas de clasificación).   User activity analytics and insights dashboard / Advanced analytics dashboard with data visualization (paneles
con gráficos interactivos y métricas de actividad).
