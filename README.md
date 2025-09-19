# Escuela Colombiana de Ingeniería Julio Garavito
## Arquitectura de Software – ARSW
### Laboratorio – Parte 2: BluePrints API con Seguridad JWT (OAuth 2.0)

![Java 21](https://img.shields.io/badge/Java-21-007396?logo=java&logoColor=white)
![Spring Boot 3](https://img.shields.io/badge/Spring%20Boot-3.x-6DB33F?logo=spring-boot&logoColor=white)
![Maven 3.9+](https://img.shields.io/badge/Maven-3.9%2B-C71A36?logo=apache-maven&logoColor=white)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

---

## Integrantes

- Julián Santiago Cardenas
- Nicolás Pachón
- Juan José Mejia
- Nicole Calderon

---

## Tabla de contenidos

- [Escuela Colombiana de Ingeniería Julio Garavito](#escuela-colombiana-de-ingeniería-julio-garavito)
  - [Arquitectura de Software – ARSW](#arquitectura-de-software--arsw)
    - [Laboratorio – Parte 2: BluePrints API con Seguridad JWT (OAuth 2.0)](#laboratorio--parte-2-blueprints-api-con-seguridad-jwt-oauth-20)
  - [Integrantes](#integrantes)
  - [Tabla de contenidos](#tabla-de-contenidos)
  - [Objetivos](#objetivos)
  - [Requisitos](#requisitos)
  - [Ejecución del proyecto](#ejecución-del-proyecto)
  - [Usuarios de ejemplo](#usuarios-de-ejemplo)
  - [Endpoints principales](#endpoints-principales)
    - [1. Login (emite token)](#1-login-emite-token)
    - [2. Consultar blueprints (requiere scope `blueprints.read`)](#2-consultar-blueprints-requiere-scope-blueprintsread)
    - [3. Crear blueprint (requiere scope `blueprints.write`)](#3-crear-blueprint-requiere-scope-blueprintswrite)
  - [Swagger UI](#swagger-ui)
  - [Estructura del proyecto](#estructura-del-proyecto)
  - [Actividades propuestas](#actividades-propuestas)
  - [Lecturas recomendadas](#lecturas-recomendadas)
  - [Licencia](#licencia)

Este laboratorio extiende la **Parte 1** ([Lab_P1_BluePrints_Java21_API](https://github.com/DECSIS-ECI/Lab_P1_BluePrints_Java21_API)) agregando **seguridad a la API** usando **Spring Boot 3, Java 21 y JWT (OAuth 2.0)**.

- El API se ejecuta como **OAuth2 Resource Server** y valida tokens Bearer firmados con **RS256**.
- Se incluye un endpoint didáctico `/auth/login` que emite el token para facilitar las pruebas locales (no es un Authorization Server real; solo para laboratorio).
- Los endpoints de negocio se protegen con **scopes**: `blueprints.read` y `blueprints.write` mapeados a authorities `SCOPE_*`.

---

## Objetivos

- Implementar seguridad en servicios REST usando **OAuth2 Resource Server**.
- Configurar emisión y validación de **JWT**.
- Proteger endpoints con **roles y scopes** (`blueprints.read`, `blueprints.write`).
- Integrar la documentación de seguridad en **Swagger/OpenAPI**.

---

## Requisitos

- JDK 21
- Maven 3.9+
- Git

---

## Ejecución del proyecto

1. Clonar o descomprimir el proyecto:

```bash
git clone https://github.com/DECSIS-ECI/Lab_P2_BluePrints_Java21_API_Security_JWT.git
cd Lab_P2_BluePrints_Java21_API_Security_JWT
```

ó si el profesor entrega el `.zip`, descomprimirlo y entrar en la carpeta.

1. Ejecutar con Maven (Java 21):

```bash
mvn -q -DskipTests spring-boot:run
```

1. Verificar que la aplicación levante en `http://localhost:8080`.

---

## Usuarios de ejemplo

- `student` / `student123` → scope: `blueprints.read`
- `editor` / `editor123` → scopes: `blueprints.read blueprints.write`

---

## Endpoints principales

### 1. Login (emite token)

```http
POST http://localhost:8080/auth/login
Content-Type: application/json

{
  "username": "student",
  "password": "student123"
}
```
 
Respuesta:

```json
{
  "access_token": "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9...",
  "token_type": "Bearer",
  "expires_in": 3600
}
```

### 2. Consultar blueprints (requiere scope `blueprints.read`)

```http
GET http://localhost:8080/api/blueprints
Authorization: Bearer <ACCESS_TOKEN>
```

### 3. Crear blueprint (requiere scope `blueprints.write`)

```http
POST http://localhost:8080/api/blueprints
Authorization: Bearer <ACCESS_TOKEN>
Content-Type: application/json

{
  "name": "Nuevo Plano"
}
```

Notas clave:

- Los scopes del JWT en la claim `scope` se mapean automáticamente a `SCOPE_<scope>` por Spring Security. Por eso se usan `@PreAuthorize("hasAuthority('SCOPE_blueprints.read')")` y `SCOPE_blueprints.write` en los controladores.
- Las llaves RSA se generan en memoria en cada arranque (clase `JwtKeyProvider`). Los tokens pierden validez si se reinicia la aplicación (deseable aquí para facilidad de laboratorio).

---

## Swagger UI

- URL: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
- Pulsa **Authorize**, ingresa el token en el formato:

  ```text
  Bearer eyJhbGciOi...
  ```

En Swagger, los endpoints `/api/blueprints` aparecen protegidos con el esquema Bearer configurado en `OpenApiConfig`.

---

## Estructura del proyecto

```text
src/main/java/co/edu/eci/blueprints/
  ├── api/BlueprintController.java       # Endpoints protegidos
  ├── auth/AuthController.java           # Login didáctico para emitir tokens
  ├── config/OpenApiConfig.java          # Configuración Swagger + JWT
  └── security/
       ├── SecurityConfig.java
       ├── MethodSecurityConfig.java
       ├── JwtKeyProvider.java
       ├── InMemoryUserService.java
       └── RsaKeyProperties.java
src/main/resources/
  └── application.yml
```

---

## Actividades propuestas

1. Revisar el código de configuración de seguridad (`SecurityConfig`) e identificar cómo se definen los endpoints públicos y protegidos.
2. Explorar el flujo de login y analizar las claims del JWT emitido.
3. Extender los scopes (`blueprints.read`, `blueprints.write`) para controlar otros endpoints de la API, del laboratorio P1 trabajado.
4. Modificar el tiempo de expiración del token y observar el efecto.
5. Documentar en Swagger los endpoints de autenticación y de negocio.

Consulta el archivo `SOLUCIONES.md` para ver una guía paso a paso de cómo resolver cada punto en este repo, con comandos y fragmentos de código.

---

## Lecturas recomendadas

- [Spring Security Reference – OAuth2 Resource Server](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/index.html)
- [Spring Boot – Securing Web Applications](https://spring.io/guides/gs/securing-web/)
- [JSON Web Tokens – jwt.io](https://jwt.io/introduction)

---

## Licencia

Proyecto educativo con fines académicos – Escuela Colombiana de Ingeniería Julio Garavito.
