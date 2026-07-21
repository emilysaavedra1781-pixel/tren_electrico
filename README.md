# TrenPago Digital 🚆💳

**TrenPago Digital** es una aplicación móvil moderna desarrollada en Android para la gestión de recargas y pagos del **Tren Eléctrico (Línea 1)** de Lima, Perú. Permite a los usuarios vincular sus tarjetas físicas, consultar su saldo en tiempo real y realizar recargas digitales de forma segura y eficiente.

---

## 🚀 Stack Tecnológico

- **Lenguaje:** Kotlin 2.1.0
- **UI:** Jetpack Compose (Material 3)
- **Backend:** Supabase (Auth & Postgrest)
- **Networking:** Ktor 3.1.x
- **Persistencia/Serialización:** Kotlinx Serialization
- **Pasarela de Pagos:** MercadoPago SDK (Simulación completa)
- **Arquitectura:** Clean Architecture por capas (Data, Domain, Presentation)

---

## 🏛️ Arquitectura del Proyecto

El proyecto sigue una arquitectura de capas estricta para garantizar la escalabilidad y mantenibilidad:

- **`core/`**: Utilidades compartidas, navegación y contenedor de dependencias (`AppContainer`).
- **`data/`**: Implementación de repositorios, DAOs y simuladores de red.
- **`domain/`**: Reglas de negocio puras, modelos de datos e interfaces de repositorios (Use Cases).
- **`presentation/`**: Lógica de UI (ViewModels) y componentes visuales (Screens/Composables).
- **`ui/theme/`**: Configuración centralizada de estilos y paleta verde corporativa.

---

## 📊 Estado de Requerimientos

### ✅ Completados
- **RF01 - Registro de usuario:** Validación de DNI, correo y contraseña. Integrado con Supabase.
- **RF02 - Inicio de sesión:** Autenticación segura y persistencia de sesión.
- **RF03 - Cierre de sesión:** Limpieza de sesión en Supabase Auth.
- **RF05 - Vincular tarjeta del Metro:** Gestión de tarjetas físicas por usuario.
- **RF06 - Consultar saldo actual:** Sincronización con la base de datos de tarjetas.
- **RF07 - Seleccionar monto de recarga:** Interfaz de selección rápida de montos.
- **RF08-RF11 - Integración con MercadoPago (Simulada):** Flujo de pago completo con creación de preferencia, checkout simulado y actualización real de saldo y transacciones en Supabase.
- **RF21 - Simulador de API Línea 1:** Mock para validación de red ferroviaria.

### 🚧 En progreso
- [ ] **RF17** - Ver historial de recargas (Listado de transacciones)
- [ ] **RF04** - Recuperar contraseña (Flow de email)
- [ ] **RF12** - Sincronización automática con API externa

---

## 📁 Estructura de Carpetas

```text
com.example.trenpagodigital/
├── core/
│   ├── di/                # Inyección de dependencias manual (AppContainer)
│   ├── navigation/        # Rutas y grafos de navegación
│   └── util/              # Utilidades generales
├── data/
│   ├── remote/            # Simuladores (MercadoPago, Línea 1)
│   └── repository/        # Implementaciones (Supabase, Pago Simulado)
├── domain/
│   ├── model/             # Entidades (Usuario, Tarjeta, Transaccion, Pago)
│   ├── repository/        # Contratos de datos
│   └── usecase/           # Lógica de aplicación (ProcesarRecarga, etc.)
├── presentation/
│   ├── auth/              # Login y Registro
│   ├── home/              # Pantalla principal y billetera
│   └── recarga/           # Selección de monto y proceso de pago
└── ui/theme/              # Diseño visual
```

---

## 🛠️ Configuración del Envío

1. Clona el repositorio.
2. Asegúrate de tener las siguientes variables en tu `build.gradle.kts`:
   - `SUPABASE_URL`
   - `SUPABASE_KEY`
3. El proyecto requiere **Android SDK 36**.
4. Mínimo SDK: **API 26**.
