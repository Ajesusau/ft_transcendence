# Guía práctica para integrar i18n

Esta guía explica cómo activar el cambio entre español e inglés en el
frontend React + TypeScript + Vite.

## Archivos que ya están preparados

Estos archivos ya existen y no hay que volver a crearlos:

```text
src/i18n/index.ts
src/i18n/locales/es.json
src/i18n/locales/en.json
src/components/LanguageSelector.tsx
src/components/AppShell.tsx
```

Los catálogos contienen las mismas claves. Por ejemplo:

```json
// es.json
{
  "login": {
    "title": "Mi cuenta",
    "submit": "INICIAR SESIÓN"
  }
}
```

```json
// en.json
{
  "login": {
    "title": "My account",
    "submit": "SIGN IN"
  }
}
```

La clave es la misma (`login.title`), pero el texto cambia según el idioma.

## 1. Instalar las dependencias

Abrir una terminal en la carpeta del frontend:

```bash
cd srcs/frontend/front-base
npm install i18next react-i18next
```

Este comando actualizará `package.json` y `package-lock.json`.

## 2. Activar i18n en `main.tsx`

En `src/main.tsx`, añadir este import junto al resto de imports:

```tsx
import './i18n';
```

Debe importarse antes de renderizar la aplicación. Por ejemplo:

```tsx
import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import './i18n';
import './assets/index.css';
```

## 3. Integrar `AppShell` en las rutas

Importar el componente:

```tsx
import AppShell from './components/AppShell';
```

El `AppShell` debe envolver las rutas que mostrarán el selector de idioma.
En el `main.tsx` actual, la estructura puede quedar así:

```tsx
<Routes>
  <Route element={<AppShell />}>
    <Route path="/" element={<InitPage />} />
    <Route path="/login" element={<LoginForm />} />
    <Route path="/register" element={<RegisterForm />} />

    <Route element={<ProtectedRoute />}>
      <Route path="/home" element={<HomePage />} />
    </Route>
  </Route>
</Routes>
```

El selector se renderiza una sola vez desde `AppShell`, no una vez por página.

## 4. Estructura final esperada

Cuando la integración esté terminada, la estructura relevante del frontend
debería quedar así:

```text
srcs/frontend/front-base/
├── package.json                  # i18next y react-i18next
├── package-lock.json             # Dependencias bloqueadas
└── src/
    ├── main.tsx                  # Importa i18n y define las rutas
    ├── App.tsx
    ├── assets/
    │   └── index.css
    ├── components/
    │   ├── AppShell.tsx          # Selector común + Outlet
    │   └── LanguageSelector.tsx  # Selector español/inglés
    ├── context/
    │   └── AuthContext.tsx
    ├── i18n/
    │   ├── index.ts              # Configuración de i18next
    │   └── locales/
    │       ├── en.json           # Catálogo inglés
    │       └── es.json           # Catálogo español
    ├── pages/
    │   ├── HomePage.tsx
    │   ├── InitPage.tsx
    │   ├── LoginPage.tsx
    │   └── RegisterPage.tsx
    ├── routes/
    │   └── ProtectedRoute.tsx
    └── services/
        └── api.ts
```

### Jerarquía visual de las rutas

El selector debe aparecer una sola vez, por encima de todas las páginas:

```text
BrowserRouter
└── AuthProvider
    └── Routes
        └── AppShell
            ├── LanguageSelector
            └── Outlet
                ├── /                 → InitPage
                ├── /login            → LoginPage
                ├── /register         → RegisterPage
                └── ProtectedRoute
                    └── /home         → HomePage
```

Visualmente, las páginas públicas y privadas tendrán esta composición:

```text
┌──────────────────────────────────────────────┐
│                         [ Español ▾ ]        │
│                                              │
│              Contenido de la página          │
│                                              │
└──────────────────────────────────────────────┘
```

El selector pertenece a `AppShell`, no a `InitPage`, `LoginPage`,
`RegisterPage` ni `HomePage`. Así se evita duplicarlo al navegar.

### Flujo del cambio de idioma

```text
Usuario selecciona "English"
          ↓
LanguageSelector llama a changeLanguage("en")
          ↓
i18next selecciona en.json
          ↓
React vuelve a renderizar los componentes con t(...)
          ↓
Se guarda "en" en localStorage
          ↓
html lang="en" y dir="ltr"
```

Al seleccionar `Español`, el flujo es el mismo usando `es.json` y
`html lang="es"`.

### Resultado esperado por página

```text
/                InitPage
                 ├── WELCOME TO TRANSCENDENCITOS / BIENVENIDO A...
                 ├── What do you want to do?      / ¿Qué quieres hacer?
                 ├── LOG IN                       / INICIAR SESIÓN
                 └── REGISTER                     / REGISTRARSE

/login           LoginPage
                 ├── My account                   / Mi cuenta
                 ├── Email                         / Correo electrónico
                 ├── Enter your email address     / Introduce tu...
                 ├── Password                      / Contraseña
                 ├── Loading...                    / Cargando...
                 └── SIGN IN                       / INICIAR SESIÓN

/register        RegisterPage
                 ├── Create Account                / Crear cuenta
                 ├── Name                          / Nombre
                 ├── Username                      / Nombre de usuario
                 └── SIGN UP                       / REGISTRARSE

/home            HomePage
                 └── HOME PAGE                     / PÁGINA DE INICIO
```

La columna izquierda representa inglés y la derecha español. Los textos
reales se obtienen siempre mediante `t('clave')`, nunca escribiendo ambas
versiones dentro del componente.

## 5. Preparar una página para traducir

En una página, importar `useTranslation`:

```tsx
import { useTranslation } from 'react-i18next';
```

Después, dentro del componente, obtener la función `t`:

```tsx
export default function LoginForm() {
  const { t } = useTranslation();

  return <h1>{t('login.title')}</h1>;
}
```

`t('login.title')` buscará automáticamente el texto en el catálogo del
idioma seleccionado.

## 6. Traducir textos visibles

Hay que actualizar estas páginas:

- `src/pages/InitPage.tsx`
- `src/pages/LoginPage.tsx`
- `src/pages/RegisterPage.tsx`
- `src/pages/HomePage.tsx`

### Ejemplo: página inicial

Antes:

```tsx
<h1>What do you want to do?</h1>
<button>LOG IN</button>
<button>REGISTER</button>
```

Después:

```tsx
<h1>{t('init.question')}</h1>
<button>{t('init.login')}</button>
<button>{t('init.register')}</button>
```

### Ejemplo: formulario de login

Antes:

```tsx
<label>Email</label>
<input placeholder="Enter your email address" />
<button>SIGN IN</button>
```

Después:

```tsx
<label>{t('login.email')}</label>
<input placeholder={t('login.emailPlaceholder')} />
<button>{t('login.submit')}</button>
```

Los atributos como `placeholder` también deben traducirse. No basta con
traducir solamente los títulos y botones.

## 7. Traducir estados de carga

Antes:

```tsx
<button disabled={isLoading}>
  {isLoading ? 'Loading...' : 'SIGN IN'}
</button>
```

Después:

```tsx
<button disabled={isLoading}>
  {isLoading ? t('common.loading') : t('login.submit')}
</button>
```

## 8. Traducir errores

Para errores conocidos, usar claves del catálogo:

```tsx
if (!response.ok) {
  throw new Error('AUTH_INVALID_CREDENTIALS');
}
```

Y mostrar el error traducido:

```tsx
<p>{t(`errors.${errorCode}`)}</p>
```

Una alternativa sencilla para el código actual es traducir los mensajes
conocidos directamente:

```tsx
setErrorMessage(t('common.incorrectEmailOrPassword'));
```

Los nombres de usuario, mensajes escritos por usuarios y otros datos
dinámicos no deben traducirse.

## 9. Añadir una nueva traducción

Si aparece un texto nuevo, añadir la misma clave en ambos JSON:

```json
// es.json
{
  "profile": {
    "logout": "Cerrar sesión"
  }
}
```

```json
// en.json
{
  "profile": {
    "logout": "Log out"
  }
}
```

Después usarla en React:

```tsx
<button>{t('profile.logout')}</button>
```

Nunca añadir una clave solo en un idioma, porque el otro idioma mostrará la
clave sin traducir.

## 10. Validar la integración

Desde `srcs/frontend/front-base`:

```bash
npm run lint
npm run build
```

Después comprobar manualmente:

1. Abrir la aplicación.
2. Seleccionar `Español`.
3. Confirmar que títulos, botones, formularios, placeholders, errores y
   estados de carga aparecen en español.
4. Seleccionar `English`.
5. Confirmar que los mismos elementos aparecen en inglés.
6. Recargar la página y comprobar que el idioma se conserva.
7. Comprobar que el selector aparece una sola vez.
8. Revisar en el navegador que `document.documentElement.lang` cambia entre
   `es` y `en`.
