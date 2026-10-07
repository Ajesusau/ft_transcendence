
# Cheat Sheet: Contrato de API (Backend 🤝 Frontend)

Este documento define cómo se comunican Spring Boot (Backend) y React (Frontend). El Backend usará códigos HTTP precisos y una estructura JSON predecible para que el Frontend sepa reaccionar automáticamente.

## 1. Estructura Estándar del JSON (El "Sobre")

Para que el Frontend no tenga que adivinar, todas las respuestas seguirán este molde:

**✅ Respuesta de Éxito (2xx)**
```json
{
  "message": "Operación realizada con éxito",
  "data": { ... } // (Opcional) El token, los datos del perfil, la lista de torneos, etc.
}

```

**❌ Respuesta de Error (4xx y 5xx)**

```json
{
  "error": "Tipo de Error Corto",
  "message": "Mensaje descriptivo y amigable para pintar al usuario final"
}

```

---

## 2. Códigos de Éxito (Los `2xx` - React entra por `response.ok`)

| Código | Significado | Ejemplo en el Club de Tenis | ¿Qué hace el Backend? | ¿Qué hace el Frontend? |
| --- | --- | --- | --- | --- |
| **`200 OK`** | Operación exitosa estándar. | Login correcto; Cargar perfil; Leer lista de amigos. | `ResponseEntity.ok(datos)` | Lee el `data`, guarda el JWT o pinta la info en pantalla. |
| **`201 Created`** | Se ha creado algo nuevo en la Base de Datos. | Registro de usuario exitoso; Nuevo torneo creado. | `ResponseEntity.status(HttpStatus.CREATED).body(datos)` | Muestra "¡Creado con éxito!" y redirige a la nueva vista. |
| **`204 No Content`** | Éxito, pero no hay datos que devolver. | Borrar cuenta de usuario; Eliminar un amigo. | `ResponseEntity.noContent().build()` | Cierra un modal, quita el elemento de la lista visualmente. |

---

## 3. Errores del Cliente (Los `4xx` - El Frontend o el Usuario se equivocaron)

| Código | Significado | Ejemplo en el Club de Tenis | ¿Qué hace el Backend? | ¿Qué hace el Frontend? |
| --- | --- | --- | --- | --- |
| **`400 Bad Request`** | Error de validación o datos mal formados. | Email sin "@"; Falta enviar la contraseña. | `ResponseEntity.badRequest().body(error)` | Pinta el texto de error debajo del *input* correspondiente. |
| **`401 Unauthorized`** | ¿Quién eres? No tienes llave válida. | Login con mala contraseña; JWT caducado. | `ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error)` | Borra el token viejo del LocalStorage y redirige al `/login`. |
| **`403 Forbidden`** | Sé quién eres, pero no tienes nivel/permiso. | Un `USER` intenta borrar el tablón de un `ADMIN`. | `ResponseEntity.status(HttpStatus.FORBIDDEN).body(error)` | Muestra "Acceso denegado" o un candado. |
| **`404 Not Found`** | Lo que buscas no existe en Base de Datos. | Entrar al perfil de un jugador borrado; Torneo fantasma. | `ResponseEntity.status(HttpStatus.NOT_FOUND).body(error)` | Redirige a una página bonita de "Error 404: No encontrado". |
| **`409 Conflict`** | La petición choca con las reglas de negocio. | Email ya registrado; Torneo ya lleno (16/16). | `ResponseEntity.status(HttpStatus.CONFLICT).body(error)` | Muestra un pop-up/toast: "Este torneo ya está lleno". |

---

## 4. Errores del Servidor (Los `5xx` - El Backend ha explotado)

| Código | Significado | Ejemplo en el Club de Tenis | ¿Qué hace el Backend? | ¿Qué hace el Frontend? |
| --- | --- | --- | --- | --- |
| **`500 Internal Error`** | Excepción o fallo de infraestructura. | Base de datos PostgreSQL apagada; NullPointerException. | `ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)...` | Muestra "Mantenimiento o Error del servidor. Inténtalo luego." |

---

## 💡 Ejemplos de Implementación Rápida

### ☕ Para el Backend (Spring Boot)

```java
// Ejemplo: Inscribirse a un torneo
@PostMapping("/{id}/join")
public ResponseEntity<?> joinTournament(@PathVariable Long id, @RequestBody User user) {
    if (!tournamentExists(id)) 
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "No encontrado", "message", "El torneo no existe"));
        
    if (tournamentIsFull(id)) 
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "Conflicto", "message", "El torneo ya está lleno"));
        
    // Si todo va bien
    joinUserToTournament(id, user);
    return ResponseEntity.ok(Map.of("message", "Te has inscrito correctamente"));
}

```

### ⚛️ Para el Frontend (React)

```javascript
// Ejemplo: Consumir la petición anterior
const joinTournament = async (id) => {
    const response = await fetch(`/api/tournaments/${id}/join`, { method: 'POST' });
    const data = await response.json();

    if (!response.ok) {
        // Entra aquí si es 400, 401, 404, 409, 500
        if (response.status === 401) return forceLogout(); // Echar al usuario
        if (response.status === 409) return alert(data.message); // "Torneo lleno"
        return alert("Error genérico: " + data.message);
    }

    // Entra aquí solo si es 200 o 201
    alert(data.message); // "Te has inscrito correctamente"
    updateTournamentUI();
};

```

