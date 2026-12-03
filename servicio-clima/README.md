# Microservicio de clima

Aplicación Spring Boot independiente en Kotlin, desplegable por separado. Se comunica por HTTP con Open-Meteo y devuelve los datos de clima a la API principal. Es un servicio sin estado y no requiere una base de datos propia. PostgreSQL sigue siendo responsabilidad del núcleo de tienda.

Desde `backend/`, `docker compose up -d --build` inicia los tres contenedores. `docker compose up -d --build clima` permite desplegar únicamente este servicio.

- Salud: `http://localhost:8081/health`
- Swagger propio: `http://localhost:8081/swagger-ui/index.html`
- API: `GET /api/clima/actual?latitude=-33.4489&longitude=-70.6693`
- Pruebas: `gradlew.bat test jacocoTestReport` desde esta carpeta.

No bloquea el catálogo si Open-Meteo o el servicio no está disponible. El backend principal mantiene su endpoint de entrada en el puerto 8080.
