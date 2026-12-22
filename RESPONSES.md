# Cheat Sheet: API Contract (Backend - Frontend)

This document defines how Spring Boot (Backend) and React (Frontend) communicate. The Backend uses precise HTTP status codes and a predictable JSON structure so the Frontend can react automatically.

## 1. Standard JSON Structure (The "Envelope")

So the Frontend never has to guess, all responses follow this template:

**✅ Success Response (2xx)**

```json
{
  "message": "Operation completed successfully",
  "data": { ... } // (Optional) The token, profile data, tournament list, etc.
}
```

**❌ Error Response (4xx and 5xx)**

```json
{
  "error": "Short Error Type",
  "message": "Descriptive, user-friendly message to display to the end user"
}
```

---

## 2. Success Codes (`2xx` - React enters `response.ok`)

| Code | Meaning | Tennis Club Example | Backend Action | Frontend Action |
| :--- | :--- | :--- | :--- | :--- |
| **`200 OK`** | Standard successful operation. | Successful login; Load profile; Read friends list. | `ResponseEntity.ok(data)` | Reads `data`, stores the JWT, or renders the info on screen. |
| **`201 Created`** | A new resource was created in the database. | User registered; New tournament created. | `ResponseEntity.status(HttpStatus.CREATED).body(data)` | Shows "Created successfully!" and redirects to the new view. |
| **`204 No Content`** | Success, with no data to return. | Delete user account; Remove a friend. | `ResponseEntity.noContent().build()` | Closes a modal and removes the item from the list in the UI. |

---

## 3. Client Errors (`4xx` - Frontend or User Mistake)

| Code | Meaning | Tennis Club Example | Backend Action | Frontend Action |
| :--- | :--- | :--- | :--- | :--- |
| **`400 Bad Request`** | Validation error or malformed data. | Email missing "@"; Missing password field. | `ResponseEntity.badRequest().body(error)` | Displays the error text below the corresponding *input*. |
| **`401 Unauthorized`** | Who are you? Missing or invalid credentials. | Login with wrong password; Expired JWT. | `ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error)` | Clears the old token from storage and redirects to `/login`. |
| **`403 Forbidden`** | I know who you are, but you lack permission. | A `USER` tries to delete an `ADMIN` board. | `ResponseEntity.status(HttpStatus.FORBIDDEN).body(error)` | Shows "Access denied" or a lock icon. |
| **`404 Not Found`** | The requested resource does not exist in the database. | Viewing a deleted player's profile; Non-existent tournament. | `ResponseEntity.status(HttpStatus.NOT_FOUND).body(error)` | Redirects to a clean "Error 404: Not Found" page. |
| **`409 Conflict`** | The request violates business rules. | Email already registered; Tournament is full (16/16). | `ResponseEntity.status(HttpStatus.CONFLICT).body(error)` | Shows a pop-up/toast: "This tournament is already full". |

---

## 4. Server Errors (`5xx` - Backend Failure)

| Code | Meaning | Tennis Club Example | Backend Action | Frontend Action |
| :--- | :--- | :--- | :--- | :--- |
| **`500 Internal Error`** | Unhandled exception or infrastructure failure. | PostgreSQL database down; `NullPointerException`. | `ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)...` | Shows "Maintenance or server error. Please try again later." |

---

## 💡 Quick Implementation Examples

### ☕ Backend (Spring Boot)

```java
// Example: Join a tournament
@PostMapping("/{id}/join")
public ResponseEntity<?> joinTournament(@PathVariable Long id, @RequestBody User user) {
    if (!tournamentExists(id))
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Not Found", "message", "Tournament does not exist"));

    if (tournamentIsFull(id))
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "Conflict", "message", "This tournament is already full"));

    // If everything is valid
    joinUserToTournament(id, user);
    return ResponseEntity.ok(Map.of("message", "You have registered successfully"));
}
```

### ⚛️ Frontend (React)

```javascript
// Example: Consume the endpoint above
const joinTournament = async (id) => {
    const response = await fetch(`/api/tournaments/${id}/join`, { method: 'POST' });
    const data = await response.json();

    if (!response.ok) {
        // Enters here on 400, 401, 404, 409, 500
        if (response.status === 401) return forceLogout(); // Sign user out
        if (response.status === 409) return alert(data.message); // "Tournament is full"
        return alert("Generic error: " + data.message);
    }

    // Enters here only on 200 or 201
    alert(data.message); // "You have registered successfully"
    updateTournamentUI();
};
```
