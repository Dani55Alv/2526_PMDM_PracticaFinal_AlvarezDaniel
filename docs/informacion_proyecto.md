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
Funcionalidades definidas en módulos:

Módulo de usuario:

F-01:Inicio de sesión usuario: Que el usuario se vincule a su cuenta y a sus datos.

F-02:Pantalla de registro de usuario: Que el usuario cree la instancia de la cuenta con sus parámetros correspondientes, nombre de usuario y contraseña.

F-03: Validaciónes usuaurio: Que el usuario al registrarse se le validen los datos, si son válidos se registra con éxito si no se registra.


Modulo gestionador de importes:

F-14:Agregar importe:El usuario puede insertar gastos e ingresos en la lista o cursor de importes.

F-15:Agregar ingreso:El usuario solo puede insertar ingresos en la lista o cursor de ingresos.

F-16:Agregar Gasto:El usuario solo puede insertar gastos en la lista o cursor de gastos.

F-05:Filtro de gastos reales: El usuario podrá aplicar un filtro para ver sólo sus gastos o ingresos reales.

F-06: Búsqueda por concepto: El usuario podrá buscar por concepto.

F-07: Búsqueda entre rango de fecha: El usuario podrá buscar entre 2 fechas.

f-08: Actualizar objeto importe

f-09: Borrar importe del cursor o bd.

f-17: Mostrar balance actual, es decir mostrar el dinero positivo actual.

f-18: validación de importes, el valor, el nombre y demás.


## 4. Diagrama de Flujo de Navegación

mermaid
graph TD
    %% Definición de Pantallas
    A((Bienvenida)) --> B{¿Sesión Activa?}
    
    %% Flujo de Autenticación
    B -- No --> C[Inicio de Sesión]
    C --> D[Registro]
    D -- Volver --> C
    C -- OK --> E
    
    %% Flujo Principal
    B -- Sí / Guest --> E[Dashboard Principal]
    
    %% Navegación desde Dashboard
    E --> F[Menú Desplegable]
    F --> G[Gráfico de Ingresos y Gastos]
    
    %% Navegación a Listados
    G --> H[Lista de Importes]
    E --> H
    
    %% Detalles de la Lista
    H -- Modificar --> I[Edición de Registro]
    I -- Volver --> H

  

Enlace al diagrama mermaid. [Enlace](https://mermaid.live/edit#pako:eNp9ks1uEzEQx1_FslSpldKQUCX7cQAl2XwJWiqKOLDpYbqeJEZee2V7I0qUh-EBOPXWCxJ5MbzeTYMihE_rmf__N7Mz3tJMMaQxXWko1uRTspDEnbMzkuCSS57x_ZMkDMktSAtCgKkFg_PzIUe5QckZXFyQy8s3ZLj9_esOjXcMMss38HZXq1-gE1F-VRVuUFqUlmfgC9T5oaOQG-VZo3ReFffahnlfq0Y-n6QfccWN1aoJJ5X5sxIb1DXgqCYf3vnQ-J_N3GouM16A-KuJu_1P8opMSzS2dqYJmPWDAs2O-vsT3A1scAWHgRnX-Iup1ow9a5Jeo9w_u_maQjjDg8CGNPH5aTrV-x9Lnvl_n8uVRqMMeSRTMFaZ_1UF8t6NBJhqljT1wFnqo56WF0pbPEDqhmYnxASrRaOpDKJB1slZNZtrxbjrDuoxz9MxOz6Sk53MT3Yyoy33zjijsdUltmiOOofqSreVYUHtGnNc0Nh9MlxCKeyCLuTO2QqQX5TKD06tytWaxksQxt3KgoHFhIN7xEcJSoZ6pEppaXwVeQSNt_Sbu4X9dtSLgjAMgqDX6fZb9JHGr4N2dOWunW7Y7Xd63WjXot99zU47rOLu9PphEPaC_u4Ptj78EQ)

## 5. Casos de Uso

[Debes definir al menos 10 casos de uso. Completa la siguiente tabla:]

| id    | caso de uso               | descripción                                                                 | prioridad |
| :---  | :---                      | :---                                                                        | :---      |
| uc-01 | login de usuario          | el usuario accede a su cuenta mediante nombre de usuario y contraseña o vía google. | alta      |
| uc-02 | registro de usuario       | el nuevo usuario crea una cuenta proporcionando correo, nombre y contraseña. | alta      |
| uc-03 | consulta de dashboard     | visualización del resumen general de ingresos, gastos y el balance de ahorros total. | alta      |
| uc-04 | registro de importes      | el usuario añade un nuevo registro (ingreso o gasto) indicando concepto e importe. | alta      |
| uc-05 | visualización de gráficos | el sistema genera una representación visual temporal de la relación entre ingresos y gastos. | media     |
| uc-06 | gestión de listados       | el usuario consulta la tabla detallada de movimientos financieros realizados. | alta      |
| uc-07 | modificación de registros | edición de conceptos o importes de movimientos ya existentes en la lista.    | media     |
| uc-08 | navegación por menú       | acceso rápido a las diferentes secciones de la app mediante el menú desplegable. | media     |
| uc-09 | modo invitado (guest)     | acceso limitado a las funcionalidades de la aplicación sin necesidad de login previo. | baja      |
| uc-10 | eliminación de datos      | el usuario borra registros específicos de la lista de gastos/ingresos para corregir errores. | media     |

## 6. Arquitectura Técnica
[Describe brevemente cómo has implementado las capas solicitadas en el enunciado]

   **Capa de Presentación (UI)**: Implementada con Jetpack Compose para 
    la interfaz declarativa. Utiliza ViewModels que gestionan el estado de la
    UI (como el balance de ingresos/gastos) y reaccionan a los eventos del usuario de 
    forma reactiva.
 
   **Capa de Negocio**:Se utilizan UseCases (Casos de Uso) para centralizar la lógica, como el cálculo del ahorro total (Ingresos - Gastos). 
    Los Repositorios actúan como mediadores entre las fuentes de datos y la lógica de negocio.
  
**Capa de Datos**: Gestiona la información mediante un LocalDataSource (Room) para el almacenamiento persistente y un RemoteDataSource (Retrofit) en caso de sincronización con la nube.

## 7. Persistencia y Red
*   **Persistencia Local**:
* 
* Room Database: Se utilizará para almacenar las tablas de Movimientos (ingresos y gastos),
* guardando campos como concepto, importe, fecha y categoría.
* 
DataStore / SharedPreferences: Se empleará para guardar preferencias simples, como el estado de la sesión del usuario 
* (si está logueado o es "Guest") y ajustes de personalización de la interfaz.
* 
* **API REST**: [Indica la URL de la API que consumes y qué datos obtienes]

http://10.0.2.2:8080/api/v1 (Dirección del servidor local desde el emulador de Android).

 Spring Boot y obtenemos Token JWT: Una cadena de texto segura para que el móvil demuestre que el usuario ya se ha logueado.
    Objetos de Importe: Datos en formato JSON que contienen los registros de ingresos y gastos (ID, concepto, cantidad, fecha y tipo)-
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