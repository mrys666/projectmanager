# Prueba Técnica: Sistema de Gestión de Proyectos (Java Spring Boot)
> **Postulación:** Practicante Java Backend Developer  
> **Candidato:** Marco Rosales Reyes  
> **Stack:** Spring Boot 3, PostgreSQL, Spring Security, Thymeleaf

---

## 📄 Resumen de la Solución

Este repositorio contiene la implementación de un **Sistema de Gestión de Proyectos** colaborativo. El objetivo de esta solución fue construir una arquitectura backend robusta, segura y escalable, utilizando el patrón **MVC** y buenas prácticas de desarrollo en Java.

Más allá de un simple CRUD, la solución implementa lógica de negocio compleja como **seguridad a nivel de métodos (anti-IDOR)**, relaciones de base de datos **Many-to-Many** para equipos de trabajo y manejo de archivos estáticos.

---

## 🛠️ Stack Tecnológico y Herramientas

| Categoría | Tecnología | Uso en el proyecto |
| :--- | :--- | :--- |
| **Backend** | **Java 17 + Spring Boot 3** | Core del aplicativo, Inyeccion de Dependencias. |
| **Seguridad** | **Spring Security + BCrypt** | Autenticación, encriptación y manejo de sesiones. |
| **Persistencia** | **Spring Data JPA + PostgreSQL** | ORM y base de datos relacional robusta. |
| **Frontend** | **Thymeleaf + Bootstrap 5** | Renderizado en servidor y diseño responsivo. |
| **Utils** | **Lombok** | Reducción de código boilerplate. |

---

## 🚀 Instrucciones de Despliegue

Sigue estos pasos para evaluar la solución en entorno local:

### Prerrequisitos
* Java JDK 17 o superior.
* Maven.
* PostgreSQL instalado y corriendo.

### Pasos
1.  **Clonar el repositorio:**
    ```bash
    git clone https://github.com/mrys666/projectmanager
    ```

2.  **Configuración y Restauración de Base de Datos:**
    El proyecto incluye un script SQL con la estructura y datos iniciales para facilitar la evaluación.

    * **Paso A: Crear la Base de Datos**
        Ejecuta el siguiente comando en tu cliente PostgreSQL (o terminal):
        ```sql
        CREATE DATABASE lvl_proyects;
        ```

    * **Paso B: Restaurar el Backup**
        El archivo de respaldo se encuentra en: `src/main/resources/backup/lvl_projects.sql`.
        
        Puedes restaurarlo de dos formas:
        
        * **Opción 1: Vía Terminal (Recomendada)**
            Estando en la raíz del proyecto, ejecuta:
            ```bash
            psql -U [tu_usuario] -d lvl_proyects -f src/main/resources/backup/lvl_projects.sql
            ```
        
        * **Opción 2: Vía GUI (pgAdmin / DBeaver)**
            1. Abre tu gestor de base de datos.
            2. Conéctate a la base de datos `lvl_proyects`.
            3. Abre una herramienta de consultas (Query Tool).
            4. Carga el contenido del archivo `lvl_projects.sql`.
            5. Ejecuta todo el script.

3.  **Configurar Credenciales:**
    Editar el archivo `src/main/resources/application.properties` con tus credenciales locales:
    ```properties
    spring.datasource.username=tu_usuario_postgres
    spring.datasource.password=tu_password_postgres
    ```

4.  **Ejecutar:**
    ```bash
    mvn spring-boot:run
    ```

5.  **Acceder:**
    La aplicación estará disponible en: `http://localhost:8080`

    > **🧪 Credenciales de Prueba (Demo):**
    > Para agilizar la evaluación, el backup incluye un usuario con datos pre-cargados:
    > * **Email:** `marco@marco.com`
    > * **Password:** `123`

---

## ✅ Estado del Proyecto

* [x] Autenticación (Login/Registro)
* [x] CRUD de Proyectos
* [x] Asignación de Tareas y Estados
* [x] Colaboración y Equipos
* [x] Perfil de Usuario con Foto
* [x] Despliegue Local con PostgreSQL

---
