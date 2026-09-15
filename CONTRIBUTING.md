## Normativa de Ramas y Control de Versiones

Para mantener nuestro monorepo organizado y asegurar que el código del backend, frontend y la infraestructura se integren sin conflictos, seguiremos un flujo de trabajo estructurado.

### 1. La Regla de Oro

> **Nadie programa directamente sobre `main` ni sobre `develop`.** 
> Todo el código nuevo se desarrolla en ramas temporales que nacen exclusivamente de `develop` y mueren al integrarse de vuelta a `develop`.

### 2. Ramas Principales (Permanentes)

*   **`main`**: Es la rama de producción. Solo contiene código 100% estable y listo para desplegar.
*   **`develop`**: Es nuestro entorno de integración principal. Contiene las versiones semi-funcionales y sirve para que todo el equipo compruebe que el sistema al completo funciona de manera accesible y estable.

### 3. Ramas de Trabajo (Temporales)

Al crear una nueva rama desde `develop`, es obligatorio utilizar uno de los siguientes prefijos para indicar el propósito del trabajo:

*   **`feature/*` (Nuevas Funcionalidades):** Se usa para desarrollos complejos (ej. `feature/sistema-usuarios`). En esta única rama debes modificar el Java, el TypeScript y lo que haga falta para garantizar que todas las partes son compatibles antes de integrarlas al entorno común.
*   **`fix/*` (Corrección de Errores):** Se usa para solucionar fallos detectados. Para evitar crear una rama por cada "typo" o error visual menor, puedes crear ramas que agrupen varios arreglos (ej. `fix/ajustes-menores-ui`) y luego fusionar el paquete completo.
*   **`chore/*` (Mantenimiento):** Se usa para tareas rutinarias que no son funcionalidades nuevas ni correcciones de errores, como refactorización de código o actualización de dependencias (ej. `chore/refactor-backend`).
*   **`config/*` (Infraestructura):** Exclusiva para modificar archivos base como `docker-compose.yml`, configuraciones de Nginx o variables de entorno (ej. `config/nginx-rutas`). Dado que estos cambios pueden romper los entornos locales del resto del equipo, es vital probarlos de forma aislada antes de enviarlos a `develop`.

### 3.1. Reglas de Formato para Ramas

Para evitar errores de sintaxis en Git y mantener el árbol del proyecto fácil de leer, todos los nombres de las ramas deben cumplir estas dos reglas:

*   **Prohibido usar espacios:** Utiliza siempre el guion medio (`-`) para separar las palabras (formato *kebab-case*).
*   **Concisión extrema (2 a 3 palabras):** El nombre debe ser un resumen muy directo de la tarea, no una oración completa.

**Ejemplos correctos:**
*   `feature/login-google`
*   `fix/menu-ui`
*   `config/rutas-nginx`

**Ejemplos incorrectos:**
*   `feature/login con google` *(Contiene espacios)*
*   `fix/arreglar-el-color-del-boton-principal` *(Demasiado largo)*

### 4. Estructura de los Commits

Para mantener el historial de cambios limpio, rastreable y fácil de leer, todos los mensajes de commit deben seguir una estructura estandarizada:

> `tipo(ámbito): breve descripción del cambio`
> 
> `[cuerpo opcional]`

*   **tipo:** Indica la intención del código subido. Debe tener relación directa con el tipo de rama en la que estás trabajando. (ver lista en la siguiente sección)
*   **ámbito (opcional):** Indica qué parte del monorepo se ha modificado. Dado nuestro proyecto, se recomienda usar `(back)`, `(front)` o `(devops)`.
*   **descripción:** Un mensaje claro, directo y escrito en imperativo (ej. "agregar", "corrige"). No debe llevar punto final.
*   **cuerpo (opcional):** Separado por una línea en blanco de la descripción. Es ideal para desglosar tareas complejas o dar más contexto sobre el cambio realizado.

### 5. Tipos de Commits Permitidos

De acuerdo a nuestra normativa, utilizaremos estrictamente las siguientes etiquetas:

*   **`feat`**: Nuevas características o funcionalidades.
*   **`fix`**: Corrección de errores.
*   **`docs`**: Cambios en documentación (ej. README).
*   **`style`**: Cambios de formato, espaciado, comas, etc. (no afectan la lógica del código).
*   **`refactor`**: Refactorización del código (cambios estructurales que ni añaden funcionalidad ni corrigen errores).
*   **`test`**: Adición o modificación de tests.

### 6. Ejemplos de Buenas Prácticas

**Ejemplo 1: Commits simples (sin cuerpo)**
```text
*	feat(back): añade endpoint para registro de usuarios
*	fix(front): corrige el color del botón principal de login
*	chore(back): elimina código comentado obsoleto
*	config(infra): ajusta puertos expuestos en docker-compose
*	docs: actualiza instrucciones de instalación en el readme
```
**Ejemplo 2: Commit detallado (con cuerpo opcional)**
```text
feat(back): agregar proceso de autenticación de usuarios

	- Implementar controlador de login
	- Crear validaciones de token JWT
	- Agregar registro de auditoría de accesos
```