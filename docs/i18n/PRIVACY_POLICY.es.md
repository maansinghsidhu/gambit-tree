# Política de privacidad — GambitTree

**Fecha de entrada en vigor:** 27 de diciembre de 2026
**Desarrollador:** Northfield Software LTD (Maani Singh)
**Correo electrónico de contacto:** maanindersinghsidhu@gmail.com
**Dirección:** 89 Queens Head Road, Birmingham, UK
**URL de la política pública:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#gambit-tree

## 1. Arquitectura offline y datos locales
GambitTree almacena tus libros de repertorio de aperturas de ajedrez, árboles de movimientos PGN, notas de novedades y estadísticas de revisión de repetición espaciada SM-2 localmente en tu dispositivo utilizando Android Room y DataStore. Puedes construir, importar, exportar y entrenar repertorios completamente offline sin necesidad de crear una cuenta.

## 2. Sincronización en la nube opcional y Google Sign-In
Si decides iniciar sesión con Google en **Ajustes y sincronización** para respaldar tu repertorio Pro en varios dispositivos, GambitTree utiliza Google Credential Manager y Firebase Authentication (aislado por inquilino en `fleet-03-maani` / `gambit-tree-bpjcv`) para autenticar tu cuenta y almacenar tus registros de repertorio cifrados en tránsito dentro de tu ruta Cloud Firestore específica de usuario (`/users/{uid}/...`). Puedes eliminar los datos o detener la sincronización en cualquier momento.

## 3. Firebase AI Logic (Gemini 2.5 Flash)
Cuando tocas **Plan de apertura con IA** (Pro), GambitTree envía únicamente la posición FEN de ajedrez seleccionada, los movimientos de la rama PGN y la perspectiva del bando a Gemini 2.5 Flash a través de Firebase AI Logic para generar planes de apertura, rupturas de peones y advertencias de celadas. No se incluye ninguna información de identidad personal en la consulta de ajedrez.

## 4. Compras dentro de la aplicación (Google Play Billing)
Las suscripciones y los desbloqueos de por vida son procesados de forma segura por Google Play Billing. Northfield Software LTD no recopila ni almacena detalles de tarjetas de pago.

## 5. Publicidad y rastreadores de terceros
GambitTree contiene **cero anuncios**, **cero SDKs de publicidad** y **cero rastreadores de análisis de comportamiento**.

## 6. Permisos
GambitTree solicita cero permisos confidenciales en tiempo de ejecución (sin ubicación, cámara, micrófono, contactos o permisos de almacenamiento externo).

## 7. Eliminación de datos y contacto
Para solicitar la eliminación de datos opcionales de copia de seguridad en la nube o realizar preguntas sobre privacidad, envía un correo electrónico a **maanindersinghsidhu@gmail.com**.
