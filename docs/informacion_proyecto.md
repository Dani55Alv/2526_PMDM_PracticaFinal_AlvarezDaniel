# 📄 Documentación Proyecto Final - PMDM

Rellena este documento e incluyelo dentro de la carpeta `/docs` del repositorio.

## 1. Información del Alumno/a
*   **Individual/Grupo**: Grupo
*   **Nombre y Apellidos: alumno-1**: Daniel Álvarez Morales
*   **Nombre y Apellidos: alumno-2**: Miguel Angel Montero
*   **Nombre del Proyecto**: Lumen
*   **URL del Repositorio (Privado)**: git@github.com:Dani55Alv/2526_PMDM_PracticaFinal_AlvarezDaniel.git

## 2. Descripción del Proyecto
[Proporciona una descripción detallada de tu aplicación. ¿Qué problema resuelve? ¿A quién va dirigida? ¿Cuál es su temática principal?]
Facilita la gestion de las finanzas personales de los usuarios, va dirigidos a usuarios maduros que quieran gestionar sus gastos e ingresos.
Es intiutivo y amigable para los usuarios sin perder profesionalidad.

## 3. Características Principales (Features)
[Enumera las funcionalidades clave de tu aplicación]
- **Feature 1**: [Descripción]
- **Feature 2**: [Descripción]
- ...

- 

## 4. Diagrama de Flujo de Navegación
[Utiliza un diagrama de Mermaid para representar cómo el usuario navega por las al menos 6 pantallas de tu aplicación]

```mermaid
graph TD
    Start((Inicio)) --> Login[Login]
```

> **Nota**<br>
> Utiliza [Mermaid](https://mermaid.live/edit) para generar el diagrama.

## 5. Casos de Uso

[Debes definir al menos 10 casos de uso. Completa la siguiente tabla:]

| ID | Caso de Uso | Descripción | Prioridad |
| :--- | :--- | :--- | :--- |
| UC-01 | Login de usuario | El usuario accede con sus credenciales... | Alta |
| UC-02 | Registro de usuario | El usuario crea una nueva cuenta... | Alta |
| UC-03 | ... | ... | ... |
| ... | ... | ... | ... |

## 6. Arquitectura Técnica
[Describe brevemente cómo has implementado las capas solicitadas en el enunciado]

*   **Capa de Presentación (UI)**: [Jetpack Compose, ViewModels, etc.]
*   **Capa de Negocio**: [Uso de UseCases, Repositorios]
*   **Capa de Datos**: [Room, Retrofit, DataSources]

## 7. Persistencia y Red
*   **Persistencia Local**: [Indica qué datos guardas en Room y qué en SharedPreferences/DataStore]
*   **API REST**: [Indica la URL de la API que consumes y qué datos obtienes]

## 8. Planificación de Entregas
[Indica qué funcionalidades o tareas te comprometes a entregar en cada fase]

### 📅 Entrega Parcial 1 (13 de Febrero)
*   **Hito 1**: [Setup del proyecto, arquitectura base, etc.]
*   **Funcionalidades**: [Login/Registro, Pantalla Home...]
*   **Otras tareas**: [Navegación base, modelos iniciales...]

### 📅 Entrega Parcial 2 (27 de Febrero)
*   **Hito 2**: [Integración de Red/Persistencia, etc.]
*   **Funcionalidades**: [Listado de items desde API, guardado en favoritos...]
*   **Otras tareas**: [Mappers, Repositorios reales...]

### 📅 Entrega Final (12 de Marzo)
*   **Hito Final**: [Pulido de UI, Internalización, etc.]
*   **Funcionalidades**: [Ajustes finales, perfil de usuario...]
*   **Otras tareas**: [Soporte Multi-idioma (ES/EN), APK generado...]

---
> [!IMPORTANT]
> Recuerda que en cada entrega debes crear un **Release** en Github.