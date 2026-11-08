# Resumen del módulo de traducción

## Objetivo

Permitir que toda la aplicación cambie entre **tres idiomas completos** desde un único selector visible.

Idiomas propuestos:

- `es`: español
- `en`: inglés
- `eo`: Esperanto, pendiente de confirmación

Todo texto de interfaz debe poder traducirse: títulos, botones, formularios, placeholders, estados de carga, validaciones y errores.

## Solución técnica

Usaremos:

- `i18next` y `react-i18next`.
- Un catálogo JSON por idioma.
- Un `LanguageSelector` común.
- Un `AppShell` que envuelva las rutas.
- `localStorage` para conservar el idioma.
- Español como idioma de reserva (`fallbackLng`).

## Archivos principales

```text
src/i18n/index.ts                         # Configuración de i18next
src/i18n/locales/es.json                  # Traducciones en español
src/i18n/locales/en.json                  # Traducciones en inglés
src/i18n/locales/eo.json                  # Traducciones en Esperanto
src/components/LanguageSelector.tsx      # Selector único
src/components/AppShell.tsx              # Envoltura común
src/main.tsx                             # Importación de i18n y rutas
src/pages/InitPage.tsx                   # Migrar textos
src/pages/LoginPage.tsx                  # Migrar textos
src/pages/RegisterPage.tsx               # Migrar textos
src/pages/HomePage.tsx                   # Migrar textos
```

También se instalarán las dependencias en `package.json` y se añadirá `resolveJsonModule` en `tsconfig.app.json`.

## Funcionamiento

```text
Usuario cambia el selector
        ↓
react-i18next cambia el idioma
        ↓
Se guarda en localStorage
        ↓
Se actualiza html lang
        ↓
React vuelve a renderizar los textos traducidos
```

El selector se crea una sola vez en `AppShell`. Cada página utiliza `useTranslation()` y `t('clave')` para obtener sus textos.

## Backend

La lógica del backend no cambia. Solo los mensajes visibles deberían devolver códigos estables:

```json
{
  "code": "AUTH_INVALID_CREDENTIALS"
}
```

El frontend traduce ese código con el catálogo activo. No se traducen usernames, nombres ni mensajes escritos por usuarios.

---

## IMPORTANTE: soporte RTL

> **AVISO IMPORTANTE: EL SOPORTE RTL SOLO SE IMPLEMENTARÁ SI UNO DE LOS TRES IDIOMAS ELEGIDOS NECESITA ESCRITURA DE DERECHA A IZQUIERDA, COMO EL ÁRABE O EL HEBREO. SI LOS TRES IDIOMAS SON LTR, NO HAY QUE INVERTIR LA INTERFAZ.**

> **RTL (árabe o hebreo) es un trabajo adicional y no forma parte de la primera implementación de traducción.** No basta con traducir los textos: hay que adaptar visualmente toda la interfaz de derecha a izquierda.

Si se implementa, habrá que:

- Añadir otro catálogo, por ejemplo `ar.json`.
- Cambiar `html dir` entre `ltr` y `rtl`.
- Revisar CSS, formularios, iconos, flechas y posiciones izquierda/derecha.

Debe planificarse como una tarea separada porque puede afectar al diseño de todas las pantallas.

## Orden de trabajo

1. Confirmar el tercer idioma.
2. Instalar `i18next` y `react-i18next`.
3. Crear los tres catálogos con las mismas claves.
4. Configurar i18n y la persistencia.
5. Crear `LanguageSelector` y `AppShell`.
6. Migrar las páginas actuales usando `t()`.
7. Traducir errores y mensajes visibles del backend.
8. Probar los tres idiomas y la recarga de la página.

## Resultado esperado

Cambiar el idioma desde el selector debe actualizar toda la interfaz sin duplicar selectores ni modificar la lógica principal de la aplicación.
