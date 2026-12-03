# Estado verificable de entrega V3

| Criterio | Implementación incluida | Evidencia aún necesaria |
|---|---|---|
| README | Documentación actualizada y comandos | Revisión docente |
| Pantallas y formularios | UI Compose y pruebas de login instrumentadas | Ejecutar en dispositivo |
| Spring Boot, BD y servicios | API de tienda modular + PostgreSQL; microservicio clima independiente | Ejecutar Docker; tienda aún no descompuesta por dominios |
| Integración móvil y CRUD | Retrofit, repositorio remoto y pruebas HTTP simuladas | Demostrar con teléfono y PostgreSQL |
| API Retrofit | Contratos HTTP y JWT | Ejecutar pruebas |
| Pruebas unitarias 80% | Nuevos tests y verificación real del umbral | Ejecutar; 80% no certificado |
| APK firmado | Configuración de firma, generación local con nombres del equipo y verificación apksigner | Generar con clave privada propia y verificar APK |
| GitHub y Trello | Workflow de CI y plan de tarjetas | Publicar repositorio y crear tablero reales; no se inventan evidencias |

El informe de cobertura incluye todas las clases de Android, sin excluir las pantallas. Las pruebas locales simuladas no equivalen a una prueba de integración física con PostgreSQL.

## Verificación del paquete

- 29 métodos de prueba JVM Android, 14 instrumentados, 13 backend y 4 clima en el código fuente. No son resultados de ejecución.
- Se compilaron y ejecutaron directamente siete comprobaciones de `erroresRegistro` con Kotlin 1.9; todas pasaron.
- Se intentó ejecutar Gradle; falló antes de compilar por `UnknownHostException: services.gradle.org`.
- Se validó la sintaxis YAML y XML y se revisó la integridad ZIP.

## Cambios V3

Créditos de los tres integrantes en bienvenida y README. Generador local de certificado y comprobación de firma del APK. La compilación Android y el porcentaje de cobertura siguen pendientes de verificación.
