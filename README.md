# 📚 LiterAlura

Aplicación desarrollada con **Java + Spring Boot + JPA + Hibernate** que permite consultar libros desde la API pública de Gutendex y almacenarlos en una base de datos local.

Proyecto realizado como parte del desafío de Alura Latam.

---

## 🚀 Funcionalidades

La aplicación permite:

1. 🔎 Buscar libro por título (consulta API si no existe en la base de datos)
2. 📖 Listar libros registrados
3. ✍ Listar autores registrados
4. 📅 Listar autores vivos en un determinado año
5. 🌎 Listar libros por idioma (ES, EN, FR, PT)

---

## 🛠 Tecnologías utilizadas

- Java 17+
- Spring Boot
- Spring Data JPA
- Hibernate
- Base de datos H2 / MySQL
- API pública: https://gutendex.com

---

## 📂 Estructura del Proyecto

- `model` → Entidades (`Libro`, `Autor`, `Lenguaje`)
- `repository` → Interfaces JPA
- `service` → Lógica de negocio y consumo de API
- `dto` → Clases DTO para transferencia de datos
- `controller` → Controladores REST
- `principal` → Menú interactivo en consola

---

## ⚙️ Cómo ejecutar el proyecto

1. Clonar el repositorio:
