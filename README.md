# 📚 Challenge Literarura con Gutendex

Una aplicación Java con Spring Boot que consume la API pública de [Gutendex](https://gutendex.com/) para explorar libros del Proyecto Gutenberg y almacenarlos en una base de datos PostgreSQL.

---

## 🚀 Características

- 🔍 **Consumo de API externa**: Obtiene libros y autores desde Gutendex.
- 🗃️ **Persistencia en PostgreSQL**: Guarda libros y autores en una base de datos relacional.
- 🧠 **Modelo de datos relacional**: Relaciones entre libros y autores con JPA.
- 📋 **Menú interactivo en consola**: Para explorar, buscar y gestionar libros desde la terminal.
- 🛡️ **Validaciones y manejo de errores**: Entradas inválidas, duplicados y excepciones controladas.

---

## 🧱 Tecnologías utilizadas

- Java 21
- Spring Boot
- Spring Data JPA
- PostgreSQL
- Gutendex API
- Maven
- IDE (Entorno de desenvolvimento integrado) IntelliJ IDEA

---

## 🏗️ Estructura del proyecto
src/ ├── main/ │ ├── java/ │ │ └── com.alura.literatura/ │ │ ├── model/ │ │ ├── repository/ │ │ ├── service/ │ │ ├── principal/ │ │ └── api/ │ └── resources/ │ └── application.properties

---

## 📦 Instalación y ejecución

1. Clona el repositorio:
   ```bash
   git clone https://github.com/Walters81/literatura.git
2.	Configura tu base de datos PostgreSQL en application.properties.
3.	Ejecuta la aplicación:
mvn literatura:run
4. Accede al menú interactivo en consola.
   
## 📚 Endpoints principales

-	GET /libros — Lista todos los libros
-	GET /Autores/{nombre} — Consulta un autor por nombre
-	GET /libros/buscar?titulo=... — Búsqueda parcial por título
-	GET /autores — Lista todos los autores

## 🧠 Ideas futuras

-	Autenticación y roles
-	Paginación y filtros avanzados
-	Interfaz web con React o Thymeleaf
-	Exportación de libros favoritos

## 🤝 Contribuciones

¡Las ideas y mejoras son bienvenidas!

## 📄 Licencia

Este proyecto está bajo la licencia MIT.

## ✨ Autor

Walter Salcedo
— Apasionado por la tecnología y el arte.
