# Flujo de la Aplicación y Conexión con Supabase 🚀

Este documento detalla el flujo de navegación de **TrenPago Digital** y cómo se integra con **Supabase** para la gestión de datos y autenticación.

---

## 🧭 1. Flujo de Navegación (Nivel Usuario)

La aplicación sigue un flujo lógico basado en el estado de autenticación y las necesidades del usuario:

1.  **Inicio / Login (`Screen.Login`)**:
    *   Verifica intentos fallidos (bloqueo local vía DataStore).
    *   Permite autenticación por Correo/Contraseña o **Biometría**.
    *   Acceso a Recuperar Contraseña y Registro.
2.  **Registro (`Screen.Registro`)**:
    *   Captura de datos: DNI (8 dígitos), Nombre, Apellido, Correo y Contraseña (Fuerte).
    *   Crea el usuario en *Supabase Auth* y el perfil en la tabla `usuarios`.
3.  **Billetera Principal (`Screen.Home`)**:
    *   Vista de saldo consolidado y lista de tarjetas vinculadas.
    *   **Acciones**: Refrescar saldo, Vincular nueva tarjeta, Desvincular, Ver Historial, Acceso a Perfil/Ajustes/Ayuda.
4.  **Proceso de Recarga (`Screen.Recarga`)**:
    *   Selección de monto (S/ 5 - S/ 100).
    *   Pasarela simulada con estados: *Pendiente -> Procesando -> Aprobado/Rechazado*.
    *   Sincronización con el simulador de la Línea 1 física.
5.  **Historial y Soporte**:
    *   Consulta de transacciones reales.
    *   Generación de comprobantes PDF.
    *   Reporte de incidencias con soporte offline (Room).

---

## ☁️ 2. Arquitectura de Conexión con Supabase

La conexión se centraliza en la capa `data` mediante el cliente oficial de **Supabase KT**.

### Configuración Global (`build.gradle.kts`)
Se utilizan `buildConfigField` para inyectar las credenciales de forma segura:
*   `SUPABASE_URL`: `https://cxitahrnawhjtbguugjl.supabase.co`
*   `SUPABASE_KEY`: Anon Key del proyecto.

### Módulos Utilizados
1.  **Auth**: Gestión de sesiones, registro y recuperación de contraseñas.
2.  **Postgrest**: Consultas a la base de datos relacional (PostgreSQL).

---

## 📊 3. Diccionario de Datos (Tablas en Supabase)

| Tabla | Modelo Kotlin | Descripción |
| :--- | :--- | :--- |
| `usuarios` | `Usuario.kt` | Datos extendidos del usuario (DNI, teléfono, fecha de eliminación). Relacionado por `id` con Auth. |
| `tarjetas` | `Tarjeta.kt` | Tarjetas vinculadas (máx. 3). Almacena el saldo actual. |
| `transacciones` | `Transaccion.kt` | Registro real de cada recarga aprobada. |
| `incidencias` | `Incidencia.kt` | Reportes de ayuda enviados por el usuario. |
| `audit_logs` | `AuditLog.kt` | Registro técnico de operaciones críticas para auditoría. |

---

## 🔄 4. Detalles de Flujos Críticos

### Flujo de Registro (Auth + DB)
1.  `RegisterUseCase` valida los datos.
2.  `SupabaseAuthRepository` llama a `client.auth.signUpWith(Email)`.
3.  Si el registro es exitoso, se ejecuta un `insert` en la tabla `usuarios` con el `id` generado por Auth.

### Flujo de Recarga (Pasarela Simulada + DB Real)
1.  El usuario confirma el pago.
2.  Se invoca `ProcesarRecargaUseCase`.
3.  Se ejecuta la simulación de la pasarela (`MercadoPagoSimulado`).
4.  **Paso Crítico:** Tras el éxito simulado, se realizan dos operaciones **reales** en Supabase:
    *   `tarjetaRepository.actualizarSaldo(...)`: Actualiza la columna `saldo` en la tabla `tarjetas`.
    *   `tarjetaRepository.registrarTransaccion(...)`: Inserta un nuevo registro en `transacciones`.
5.  Se registra el evento en `audit_logs`.

### Sincronización de Incidencias (Offline-First)
1.  Al enviar una incidencia, `SupabaseIncidenciaRepository` intenta guardarla en la tabla `incidencias`.
2.  Si no hay internet (capturado por `catch`), se guarda en la base de datos local **Room**.
3.  Al abrir la pantalla de Ayuda nuevamente, se dispara `sincronizarPendientes()`, que sube los registros locales a Supabase una vez recuperada la conexión.
