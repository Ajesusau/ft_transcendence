> Resumen
> Este proyecto implica realizar tareas que nunca has hecho antes.
> Recuerda el comienzo de tu recorrido en las ciencias de la computación.
> ¡Mírate ahora; es hora de brillar!

# Preámbulo

Transcendence es un proyecto en grupo (4-5 personas), cuyo objetivo es potenciar tu creatividad, confianza en ti mismo, capacidad de adaptación a nuevas tecnologías y habilidades de trabajo en equipo.

Crearéis en equipo una aplicación web del mundo real que puede tomar muchas direcciones, dependiendo de los módulos que elijáis y de las decisiones que toméis. Aseguraos de pensar bien las cosas juntos como equipo antes de empezar.

El proyecto se divide en dos partes:

- La parte obligatoria, que es el núcleo fijo del proyecto al que todos los miembros del equipo deben contribuir.
- Un conjunto de módulos, que podéis elegir y que cuentan para la nota final.

## Organización del Equipo y Gestión del Proyecto

Como este es un proyecto en grupo, una organización adecuada del equipo es fundamental para el éxito. Debéis establecer funciones y responsabilidades claras desde el principio.

### Funciones Obligatorias del Equipo

Vuestro equipo debe asignar las siguientes funciones (una persona puede desempeñar varias funciones si el equipo tiene 4 miembros):

- Product Owner (PO): Define la visión del producto, prioriza las funcionalidades y garantiza que el proyecto satisfaga las necesidades de los usuarios.
    - Mantiene el backlog del producto.
    - Toma decisiones sobre las funcionalidades y las prioridades.
    - Valida el trabajo completado.
    - Se comunica con las partes interesadas (evaluadores, compañeros).

- Project Manager (PM) / Scrum Master: Facilita la coordinación del equipo y elimina los obstáculos.
    - Organiza las reuniones del equipo y las sesiones de planificación.
    - Supervisa el progreso y los plazos.
    - Garantiza la comunicación del equipo.
    - Gestiona los riesgos y los bloqueos.

- Responsable Técnico / Arquitecto: Supervisa las decisiones técnicas y la arquitectura.
    - Define la arquitectura técnica.
    - Toma decisiones sobre la pila tecnológica.
    - Garantiza la calidad del código y las buenas prácticas.
    - Revisa los cambios críticos del código.

- Desarrolladores (todos los miembros del equipo): Implementan las funcionalidades y los módulos.
    - Escriben el código de las funcionalidades asignadas.
    - Participan en las revisiones de código.
    - Prueban sus implementaciones.
    - Documentan su trabajo.

> [!NOTE]
> Todas las funciones deben estar claramente documentadas en vuestro README.md.

### Prácticas Recomendadas de Gestión de Proyectos

Aunque no son obligatorias, recomendamos encarecidamente implementar algunas prácticas básicas de gestión de proyectos para ayudar a que vuestro equipo tenga éxito:

- Comunicación regular: Reuníos regularmente (semanal o quincenalmente) para sincronizar el progreso y los bloqueos.
- Organización de tareas: Utilizad herramientas sencillas como GitHub Issues, Trello o incluso un documento compartido para hacer un seguimiento de quién hace qué.
- Desglose del trabajo: Dividid el proyecto en tareas más pequeñas y manejables.
- Revisiones de código: Intentad que al menos otro miembro del equipo revise los cambios importantes en el código.
- Documentación: Mantened notas sobre las decisiones importantes y el funcionamiento de las cosas.
- Canal de comunicación: Utilizad Discord, Slack o una herramienta similar para la comunicación rápida del equipo.

> [!WARNING]
> Durante la evaluación, se pedirá al equipo que explique:
> - Cómo se distribuyeron las funciones.
> - Cómo se organizó y dividió el trabajo.
> - Cómo os comunicasteis y coordinasteis como equipo.
> - Cómo contribuyó cada miembro al proyecto.
>
> Todos los miembros del equipo deben ser capaces de explicar el proyecto y sus contribuciones.

# Parte obligatoria

Es un paso adelante respecto a lo que hiciste anteriormente en el Common Core. Debéis pensar en el proyecto como un todo, no solo en las funcionalidades que vais a implementar.

Por supuesto, no tendréis libertad total—hay restricciones—pero la idea es vuestra.

## ¿Qué vamos a hacer?

En primer lugar, tendréis que crear un archivo README.md completo. Los requisitos detallados para el README se especifican en la sección Requisitos del README al final de este documento.

## Requisitos generales

Construir un proyecto completo es complicado y muchas cosas pueden salir mal. Para ayudaros, proporcionaremos una lista de requisitos generales que debéis seguir. Si no los cumplís, vuestro proyecto será rechazado.

Los requisitos son los siguientes:

- El proyecto debe ser una aplicación web y requiere un frontend, un backend y una base de datos.
- Debe utilizarse Git con mensajes de commit claros y significativos. El repositorio debe mostrar:
    - Commits de todos los miembros del equipo.
    - Mensajes de commit claros que describan los cambios.
    - Una distribución adecuada del trabajo entre el equipo.
- El despliegue debe utilizar una solución de contenerización (Docker, Podman o equivalente) y ejecutarse con un único comando.
- Vuestra página web debe ser compatible con la última versión estable de Google Chrome.
- No deben aparecer advertencias ni errores en la consola del navegador.
- El proyecto debe incluir páginas accesibles de Política de Privacidad y Términos del Servicio con contenido relevante.

> [!WARNING]
> Política de Privacidad y Términos del Servicio: Estas páginas serán verificadas durante la evaluación. Deben:
> - Ser fácilmente accesibles desde la aplicación (por ejemplo, mediante enlaces en el pie de página).
> - Contener contenido relevante y apropiado para vuestro proyecto.
> - No ser páginas vacías o de marcador de posición.
>
> La ausencia de una Política de Privacidad o de unos Términos del Servicio, o que estos sean inadecuados, dará lugar al rechazo del proyecto.

> [!WARNING]
> Soporte para múltiples usuarios (Obligatorio): Vuestra página web debe admitir múltiples usuarios simultáneamente. Este es un requisito fundamental del proyecto. Los usuarios deben poder interactuar con la aplicación al mismo tiempo sin conflictos ni problemas de rendimiento. Esto incluye:
> - Varios usuarios pueden iniciar sesión y estar activos al mismo tiempo.
> - Las acciones concurrentes de diferentes usuarios se gestionan correctamente.
> - Las actualizaciones en tiempo real se reflejan en todos los usuarios conectados cuando corresponda.
> - No se producen corrupciones de datos ni condiciones de carrera cuando varios usuarios realizan acciones simultáneamente.

## Requisitos técnicos

Esta sección, al igual que la anterior, es obligatoria. Después podréis elegir los módulos que queráis utilizar en el siguiente capítulo.

- Un frontend que sea claro, adaptable (*responsive*) y accesible en todo tipo de dispositivos.
- Utilizad un framework CSS o una solución de estilos de vuestra elección (por ejemplo, Tailwind CSS, Bootstrap, Material-UI, Styled Components, etc.).
- Almacenad las credenciales (claves API, variables de entorno, etc.) en un archivo local `.env` ignorado por Git, y proporcionad un archivo `.env.example`.
- La base de datos debe tener un esquema claro y relaciones bien definidas.
- Vuestra aplicación debe tener un sistema básico de gestión de usuarios. Los usuarios deben poder registrarse e iniciar sesión de forma segura:
    - Como mínimo: autenticación mediante correo electrónico y contraseña con la seguridad adecuada (contraseñas hasheadas, con *salt*, etc.).
    - Métodos adicionales de autenticación (OAuth, 2FA, etc.) pueden implementarse mediante módulos.
- Todos los formularios y entradas de usuario deben validarse correctamente tanto en el frontend como en el backend.
- Cualquier conexión con el backend, ya sea desde un navegador, un script, una API externa, etc., debe utilizar HTTPS. Las conexiones internas del propio backend (por ejemplo, entre el servidor web y la base de datos, o entre programas dentro de vuestro(s) contenedor(es)) pueden realizarse sin cifrado.

> [!TIP]
> ¿Qué es un framework? Para este proyecto, un framework se define como una herramienta integral que proporciona:
> • Una arquitectura estructurada y convenciones para organizar el código.
> • Funcionalidades integradas para tareas comunes (enrutamiento, gestión del estado, etc.).
> • Un ecosistema completo de herramientas y bibliotecas.
>
> Ejemplos:
> • Frameworks de frontend: React, Vue, Angular, Svelte, Next.js (estos son frameworks).
> • Frameworks de backend: Express, Fastify, NestJS, Django, Flask, Ruby on Rails.
> • No son frameworks: jQuery (biblioteca), Lodash (biblioteca de utilidades), Axios (cliente HTTP).
>
> Nota: React se considera un framework en este contexto debido a su ecosistema y patrones arquitectónicos, aunque técnicamente sea una biblioteca.

# Módulos

Necesitaréis conseguir un total de 14 puntos para completar vuestro proyecto. Cada módulo principal vale 2 puntos y cada módulo secundario vale 1 punto.

Las siguientes categorías están disponibles. Podéis elegir varios módulos de cualquier categoría:

- Web
- Accesibilidad e Internacionalización
- Gestión de Usuarios
- Inteligencia Artificial
- Ciberseguridad
- Juegos y experiencia de usuario
- DevOps
- Datos y Analítica
- Blockchain
- Módulos de libre elección

Recomendamos encarecidamente elegir los módulos solo después de que vuestras ideas estén claras y tengáis una buena comprensión de lo que queréis construir.

Además, intentar conseguir más de 14 puntos en total puede ser una buena idea, especialmente si algunos módulos no son validados durante la evaluación.

> [!WARNING]
> Importante - Dependencias entre módulos y evaluación:
> - Algunos módulos requieren que otros módulos se implementen previamente (marcados con notas informativas).
> - Los módulos relacionados con juegos (Oponente con IA, Torneo, Personalización del juego, Modo espectador, Multijugador para 3 o más jugadores, Añadir otro juego) requieren que primero se implemente al menos un juego.
> - El módulo de Estadísticas del juego requiere que se implemente un juego.
> - Las funciones avanzadas del chat requieren la funcionalidad básica de chat del módulo "Interacción de usuarios".
> - SSR es incompatible con el backend de la blockchain ICP.
> - ¡Planificad cuidadosamente vuestros módulos para aseguraros de que funcionan juntos de forma coherente!
> - Durante la evaluación: Se os pedirá que demostréis cada módulo que afirméis haber implementado. Solo los módulos completamente funcionales y correctamente implementados contarán para vuestra puntuación final. Módulos no funcionales o incompletos = 0 puntos.

## Web

- Principal: Utilizar un framework tanto para el frontend como para el backend.
    - Utilizar un framework de frontend (React, Vue, Angular, Svelte, etc.).
    - Utilizar un framework de backend (Express, NestJS, Django, Flask, Ruby on Rails, etc.).
    - Los frameworks *full-stack* (Next.js, Nuxt.js, SvelteKit) cuentan como ambos si utilizáis tanto sus capacidades de frontend como de backend.

- Secundario: Utilizar un framework de frontend (React, Vue, Angular, Svelte, etc.).

- Secundario: Utilizar un framework de backend (Express, Fastify, NestJS, Django, etc.).

- Principal: Implementar funcionalidades en tiempo real utilizando WebSockets o una tecnología similar.
    - Actualizaciones en tiempo real entre clientes.
    - Gestionar correctamente la conexión y desconexión.
    - Difusión eficiente de mensajes.

- Principal: Permitir que los usuarios interactúen con otros usuarios. Los requisitos mínimos son:
    - Un sistema básico de chat (enviar/recibir mensajes entre usuarios).
    - Un sistema de perfiles (ver información de los usuarios).
    - Un sistema de amigos (añadir/eliminar amigos, ver la lista de amigos).

- Principal: Una API pública para interactuar con la base de datos con una clave API segura, limitación de tasa (*rate limiting*), documentación y al menos 5 *endpoints*:
    - `GET /api/{algo}`
    - `POST /api/{algo}`
    - `PUT /api/{algo}`
    - `DELETE /api/{algo}`

- Secundario: Utilizar un ORM para la base de datos.

- Secundario: Un sistema completo de notificaciones para todas las acciones de creación, actualización y eliminación.

- Secundario: Funcionalidades colaborativas en tiempo real (espacios de trabajo compartidos, edición en vivo, dibujo colaborativo, etc.).

- Secundario: Renderizado del lado del servidor (SSR) para mejorar el rendimiento y el SEO.

- Secundario: Aplicación Web Progresiva (PWA) con soporte sin conexión e instalable.

- Secundario: Sistema de diseño propio con componentes reutilizables, que incluya una paleta de colores, tipografía e iconos adecuados (mínimo: 10 componentes reutilizables).

- Secundario: Implementar una funcionalidad de búsqueda avanzada con filtros, ordenación y paginación.

- Secundario: Sistema de carga y gestión de archivos.
    - Soporte para múltiples tipos de archivos (imágenes, documentos, etc.).
    - Validación tanto en el cliente como en el servidor (tipo, tamaño, formato).
    - Almacenamiento seguro de archivos con un control de acceso adecuado.
    - Funcionalidad de vista previa de archivos cuando corresponda.
    - Indicadores de progreso durante la carga.
    - Posibilidad de eliminar los archivos cargados.

## Accesibilidad e Internacionalización

- Principal: Cumplimiento completo de accesibilidad (WCAG 2.1 AA) con soporte para lectores de pantalla, navegación mediante teclado y tecnologías de asistencia.

- Secundario: Soporte para varios idiomas (al menos 3 idiomas).
    - Implementar un sistema de i18n (internacionalización).
    - Al menos 3 traducciones completas.
    - Selector de idioma en la interfaz.
    - Todo el texto visible para el usuario debe ser traducible.

- Secundario: Soporte para idiomas de derecha a izquierda (RTL).
    - Soporte para al menos un idioma RTL (árabe, hebreo, etc.).
    - Reflejo completo del diseño (no solo la dirección del texto).
    - Ajustes específicos de la interfaz para RTL cuando sea necesario.
    - Cambio fluido entre LTR y RTL.

- Secundario: Soporte para navegadores adicionales.
    - Compatibilidad completa con al menos 2 navegadores adicionales (Firefox, Safari, Edge, etc.).
    - Probar y corregir todas las funcionalidades en cada navegador.
    - Documentar cualquier limitación específica de cada navegador.
    - Experiencia de usuario e interfaz consistentes en todos los navegadores compatibles.

## Gestión de Usuarios

- Principal: Gestión estándar de usuarios y autenticación.
    - Los usuarios pueden actualizar la información de su perfil.
    - Los usuarios pueden subir un avatar (con un avatar predeterminado si no proporcionan uno).
    - Los usuarios pueden añadir a otros usuarios como amigos y ver su estado en línea.
    - Los usuarios disponen de una página de perfil que muestra su información.

- Secundario: Estadísticas del juego e historial de partidas (requiere un módulo de juego).
    - Registrar las estadísticas de juego del usuario (victorias, derrotas, clasificación, nivel, etc.).
    - Mostrar el historial de partidas (juegos 1 contra 1, fechas, resultados, oponentes).
    - Mostrar logros y progresión.
    - Integración con una tabla de clasificación (*leaderboard*).

> [!NOTE]
> Este módulo requiere que hayáis implementado al menos un juego (véase la sección "Juegos y experiencia de usuario"). No podéis reclamar este módulo sin un juego funcional.

- Secundario: Implementar autenticación remota mediante OAuth 2.0 (Google, GitHub, 42, etc.).

- Principal: Sistema avanzado de permisos:
    - Ver, editar y eliminar usuarios (CRUD).
    - Gestión de roles (administrador, usuario, invitado, moderador, etc.).
    - Diferentes vistas y acciones según el rol del usuario.

- Principal: Un sistema de organizaciones:
    - Crear, editar y eliminar organizaciones.
    - Añadir usuarios a organizaciones.
    - Eliminar usuarios de organizaciones.
    - Ver organizaciones y permitir que los usuarios realicen acciones específicas dentro de una organización (como mínimo: crear, leer y actualizar).

- Secundario: Implementar un sistema completo de autenticación de dos factores (2FA) para los usuarios.

- Secundario: Panel de analítica e información sobre la actividad de los usuarios.

## Inteligencia Artificial

- Principal: Incorporar un oponente controlado por IA para los juegos.
    - La IA debe ser desafiante y capaz de ganar ocasionalmente.
    - La IA debe simular un comportamiento similar al humano (no un juego perfecto).
    - Si implementáis opciones de personalización del juego, la IA debe ser capaz de utilizarlas.
    - Debéis ser capaces de explicar la implementación de vuestra IA durante la evaluación.

> [!NOTE]
> Este módulo requiere que hayáis implementado al menos un juego (véase la sección "Juegos y experiencia de usuario"). La IA debe ser capaz de jugar vuestro juego de forma competente.

- Principal: Implementar un sistema completo de RAG (*Retrieval-Augmented Generation*).
    - Interactuar con un gran conjunto de datos.
    - Los usuarios pueden hacer preguntas y obtener respuestas relevantes.
    - Implementar una recuperación de contexto y una generación de respuestas adecuadas.

- Principal: Implementar una interfaz completa para un sistema LLM.
    - Generar texto y/o imágenes a partir de la entrada del usuario.
    - Gestionar correctamente las respuestas en *streaming*.
    - Implementar el manejo de errores y la limitación de tasa (*rate limiting*).

- Principal: Sistema de recomendaciones utilizando aprendizaje automático (*machine learning*).
    - Recomendaciones personalizadas basadas en el comportamiento del usuario.
    - Filtrado colaborativo o filtrado basado en contenido.
    - Mejorar continuamente las recomendaciones con el tiempo.

- Secundario: IA para moderación de contenido (moderación automática, eliminación automática, advertencias automáticas, etc.).

- Secundario: Integración de voz para accesibilidad o interacción.

- Secundario: Análisis de sentimiento para contenido generado por los usuarios.

- Secundario: Sistema de reconocimiento y etiquetado de imágenes.

## Ciberseguridad

- Principal: Implementar WAF/ModSecurity (reforzado) + HashiCorp Vault para la gestión de secretos:
    - Configurar ModSecurity/WAF con una configuración estricta.
    - Gestionar los secretos en Vault (claves API, credenciales, variables de entorno), cifrados y aislados.

## Juegos y experiencia de usuario

- Principal: Implementar un juego web completo en el que los usuarios puedan jugar entre sí.
    - El juego puede ser multijugador en tiempo real (por ejemplo, Pong, Ajedrez, Tres en Raya, juegos de cartas, etc.).
    - Los jugadores deben poder disputar partidas en directo.
    - El juego debe tener reglas claras y condiciones de victoria y derrota.
    - El juego puede ser en 2D o en 3D.

- Principal: Jugadores remotos — Permitir que dos jugadores en ordenadores distintos jueguen al mismo juego en tiempo real.
    - Gestionar correctamente la latencia de la red y las desconexiones.
    - Proporcionar una experiencia de usuario fluida para el juego remoto.
    - Implementar lógica de reconexión.

- Principal: Juego multijugador (más de dos jugadores).
    - Soporte para tres o más jugadores simultáneamente.
    - Mecánicas de juego justas para todos los participantes.
    - Sincronización adecuada entre todos los clientes.

> [!NOTE]
> Este módulo requiere que hayáis implementado al menos un juego (véase la sección "Juegos y experiencia de usuario"). Estáis ampliando vuestro juego para admitir tres o más jugadores.

- Principal: Añadir otro juego con historial de usuario y sistema de emparejamiento (*matchmaking*).
    - Implementar un segundo juego diferente.
    - Registrar el historial y las estadísticas de los usuarios para este juego.
    - Implementar un sistema de emparejamiento.
    - Mantener el rendimiento y la capacidad de respuesta.

> [!NOTE]
> Este módulo requiere que ya hayáis implementado un primer juego (véase el módulo "Implementar un juego web completo" anterior). No podéis reclamar este módulo sin haber implementado un primer juego funcional.

- Principal: Implementar gráficos 3D avanzados utilizando una biblioteca como Three.js o Babylon.js.
    - Crear un entorno 3D inmersivo.
    - Implementar técnicas avanzadas de renderizado.
    - Garantizar un rendimiento fluido y una interacción adecuada con el usuario.

- Secundario: Funcionalidades avanzadas de chat (amplía el chat básico del módulo "Interacción entre usuarios").
    - Posibilidad de bloquear a usuarios para que no puedan enviaros mensajes.
    - Invitar a usuarios a jugar directamente desde el chat.
    - Notificaciones de partidas y torneos en el chat.
    - Acceso a los perfiles de usuario desde la interfaz del chat.
    - Persistencia del historial del chat.
    - Indicadores de escritura y confirmaciones de lectura.

> [!NOTE]
> Este módulo amplía el sistema básico de chat del módulo "Permitir que los usuarios interactúen". No podéis reclamar este módulo sin haber implementado previamente el chat básico.

- Secundario: Implementar un sistema de torneos.
    - Orden claro de enfrentamientos y sistema de cuadros (*brackets*).
    - Registrar quién juega contra quién.
    - Sistema de emparejamiento para los participantes del torneo.
    - Registro y gestión de torneos.

> [!NOTE]
> Este módulo requiere que hayáis implementado al menos un juego (véase la sección "Juegos y experiencia de usuario"). No puede haber torneos sin un juego al que jugar.

- Secundario: Opciones de personalización del juego.
    - Potenciadores (*power-ups*), ataques o habilidades especiales.
    - Diferentes mapas o temáticas.
    - Configuración personalizable del juego.
    - Deben existir opciones predeterminadas.

> [!NOTE]
> Este módulo requiere que hayáis implementado al menos un juego (véase la sección "Juegos y experiencia de usuario"). Estáis añadiendo opciones de personalización a un juego existente.

- Secundario: Un sistema de gamificación para recompensar a los usuarios por sus acciones.
    - Implementar al menos 3 de los siguientes elementos: logros, insignias, tablas de clasificación, sistema de XP/niveles, desafíos diarios, recompensas.
    - El sistema debe ser persistente (almacenado en la base de datos).
    - Retroalimentación visual para los usuarios (notificaciones, barras de progreso, etc.).
    - Reglas claras y mecánicas de progresión.

> [!NOTE]
> Aunque este es un módulo Secundario (1 punto), implementar un sistema completo de gamificación puede ser un trabajo considerable. Centraos en la calidad antes que en la cantidad: tres funcionalidades bien implementadas son mejores que seis mal hechas.

- Secundario: Implementar un modo espectador para los juegos.
    - Permitir que los usuarios vean partidas en curso.
    - Actualizaciones en tiempo real para los espectadores.
    - Opcional: chat para espectadores.

> [!NOTE]
> Este módulo requiere que hayáis implementado al menos un juego (véase la sección "Juegos y experiencia de usuario"). Los espectadores necesitan un juego que puedan observar.

## DevOps

- Principal: Infraestructura para la gestión de registros (*logs*) utilizando ELK (Elasticsearch, Logstash, Kibana).
    - Elasticsearch para almacenar e indexar los registros.
    - Logstash para recopilar y transformar los registros.
    - Kibana para la visualización y los paneles de control.
    - Implementar políticas de retención y archivado de registros.
    - Proteger el acceso a todos los componentes.

- Principal: Sistema de monitorización con Prometheus y Grafana.
    - Configurar Prometheus para recopilar métricas.
    - Configurar *exporters* e integraciones.
    - Crear paneles personalizados en Grafana.
    - Configurar reglas de alertas.
    - Proteger el acceso a Grafana.

- Principal: Backend basado en microservicios.
    - Diseñar servicios débilmente acoplados con interfaces claras.
    - Utilizar APIs REST o colas de mensajes para la comunicación.
    - Cada servicio debe tener una única responsabilidad.

- Secundario: Sistema de comprobación del estado (*health check*) y página de estado con copias de seguridad automáticas y procedimientos de recuperación ante desastres.

## Datos y Analítica

- Principal: Panel avanzado de analítica con visualización de datos.
    - Gráficos interactivos (líneas, barras, sectores, etc.).
    - Actualizaciones de datos en tiempo real.
    - Funcionalidad de exportación (PDF, CSV, etc.).
    - Rangos de fechas y filtros personalizables.

- Secundario: Funcionalidad de exportación e importación de datos.
    - Exportar datos en múltiples formatos (JSON, CSV, XML, etc.).
    - Importar datos con validación.
    - Soporte para operaciones masivas.

- Secundario: Funcionalidades de cumplimiento del RGPD.
    - Permitir que los usuarios soliciten sus datos.
    - Eliminación de datos con confirmación.
    - Exportar los datos del usuario en un formato legible.
    - Correos electrónicos de confirmación para las operaciones sobre datos.

## Blockchain

- Principal: Almacenar las puntuaciones de los torneos en la blockchain.
    - Utilizar Avalanche y contratos inteligentes (*smart contracts*) en Solidity sobre una blockchain de pruebas.
    - Implementar contratos inteligentes para registrar, gestionar y recuperar las puntuaciones de los torneos.
    - Garantizar la integridad e inmutabilidad de los datos.

- Secundario: Utilizar ICP (Internet Computer Protocol) para un backend que se ejecute sobre una blockchain (incompatible con SSR).

## Módulos de libre elección

- Principal: Implementar un módulo personalizado que no figure en la lista anterior.
    - El módulo debe ser sustancial y demostrar complejidad técnica.
    - Debéis proporcionar una justificación adecuada en vuestro `README.md` explicando:
        - Por qué elegisteis este módulo.
        - Qué desafíos técnicos aborda.
        - Cómo aporta valor a vuestro proyecto.
        - Por qué merece ser considerado un módulo Principal (2 puntos).
    - Tomar atajos o implementar funcionalidades triviales dará lugar al rechazo.
    - Sed creativos y pensad de forma original.
    - El módulo debe ser relevante para el contexto de vuestro proyecto.

- Secundario: Igual que el módulo Principal, pero de menor alcance y menos complejo.
    - Aun así, debe demostrar habilidad técnica y creatividad.
    - Debe aportar un valor significativo a vuestro proyecto.
    - Requiere una justificación en el `README.md` (similar a la del módulo Principal, pero para 1 punto).

# Requisitos del README

Debe proporcionarse un archivo `README.md` en la raíz de vuestro repositorio Git. Su propósito es permitir que cualquier persona que no conozca el proyecto (compañeros, personal, reclutadores, etc.) pueda comprender rápidamente de qué trata el proyecto, cómo ejecutarlo y dónde encontrar más información sobre el tema.

El `README.md` debe incluir, como mínimo:

- La primera línea debe estar en cursiva y decir: *This project has been created as part of the 42 curriculum by <login1>[, <login2>[, <login3>[...]]].*
- Una sección **"Description"** que presente claramente el proyecto, incluyendo su objetivo y una breve descripción general.
- Una sección **"Instructions"** que contenga toda la información relevante sobre la compilación, instalación y/o ejecución.
- Una sección **"Resources"** que enumere referencias clásicas relacionadas con el tema (documentación, artículos, tutoriales, etc.), así como una descripción de cómo se utilizó la IA, especificando para qué tareas y en qué partes del proyecto.

➠ Pueden requerirse secciones adicionales dependiendo del proyecto (por ejemplo, ejemplos de uso, lista de funcionalidades, decisiones técnicas, etc.).

Cualquier sección adicional obligatoria se indicará explícitamente a continuación.

- La sección **"Description"** también debe contener un nombre claro para el proyecto y sus funcionalidades principales.
- La sección **"Instructions"** debe mencionar todos los requisitos previos necesarios (software, herramientas, versiones, configuración como la preparación del archivo `.env`, etc.), así como instrucciones paso a paso para ejecutar el proyecto.

## Secciones adicionales obligatorias para esta actividad:

- **Información del equipo:**
    - Para cada miembro del equipo mencionado al principio del `README.md`, debéis proporcionar:
        - Rol(es) asignado(s): PO, PM, Tech Lead, Developers, etc.
        - Breve descripción de sus responsabilidades.

- **Gestión del proyecto:**
    - Cómo organizó el equipo el trabajo (distribución de tareas, reuniones, etc.).
    - Herramientas utilizadas para la gestión del proyecto (GitHub Issues, Trello, etc.).
    - Canales de comunicación utilizados (Discord, Slack, etc.).

- **Pila tecnológica (Technical Stack):**
    - Tecnologías y frameworks utilizados en el frontend.
    - Tecnologías y frameworks utilizados en el backend.
    - Sistema de base de datos utilizado y por qué se eligió.
    - Cualquier otra tecnología o biblioteca relevante.
    - Justificación de las principales decisiones técnicas.

- **Esquema de la base de datos (Database Schema):**
    - Representación visual o descripción de la estructura de la base de datos.
    - Tablas/colecciones y sus relaciones.
    - Campos clave y tipos de datos.

- **Lista de funcionalidades (Features List):**
    - Lista completa de las funcionalidades implementadas.
    - Qué miembro(s) del equipo trabajó(aron) en cada funcionalidad.
    - Breve descripción del funcionamiento de cada funcionalidad.

- **Módulos:**
    - Lista de todos los módulos elegidos (Principales y Secundarios).
    - Cálculo de puntos (Principal = 2 puntos, Secundario = 1 punto).
    - Justificación de la elección de cada módulo, especialmente en el caso de los **"Modules of choice"** personalizados.
    - Cómo se implementó cada módulo.
    - Qué miembro(s) del equipo trabajó(aron) en cada módulo.

- **Contribuciones individuales:**
    - Desglose detallado de las contribuciones de cada miembro del equipo.
    - Funcionalidades, módulos o componentes específicos implementados por cada persona.
    - Cualquier dificultad encontrada y cómo se resolvió.

También es bienvenida cualquier otra información útil o relevante (documentación de uso, limitaciones conocidas, licencia, créditos, etc.).

> [!WARNING]
> El `README.md` es una parte crítica de la evaluación del proyecto. Debe ser:
> - Claro y bien organizado.
> - Completo, con todas las secciones obligatorias.
> - Profesional y fácil de leer.
> - Honesto respecto a las contribuciones y los desafíos encontrados.
>
> Un README deficiente o incompleto puede afectar negativamente a vuestra evaluación.
>
> **El `README.md` debe estar escrito en inglés.**

# Parte bonus

La parte bonus solo se tendrá en cuenta si se han implementado todos los módulos obligatorios correspondientes al mínimo de **14 puntos obligatorios**.

Cada módulo adicional implementado por encima de esos 14 puntos podrá considerarse como un bonus.

Para cada módulo adicional:

- Debe ser completamente funcional.
- Debe cumplir los requisitos descritos para ese módulo.
- Debe aportar un valor real al proyecto.
- Debe incluir una justificación adecuada en el `README`.

Cada módulo adicional validado se tendrá en cuenta durante la revisión de la siguiente manera:

- Módulos Principales: **2 puntos** cada uno.
- Módulos Secundarios: **1 punto** cada uno.

Podéis obtener un máximo de **5 puntos** de bonus (por ejemplo, 5 módulos Secundarios, o 2 módulos Principales + 1 módulo Secundario).
