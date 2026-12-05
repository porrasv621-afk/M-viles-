# CrudApp (Android · Kotlin · Jetpack Compose · Room)

Proyecto con **login** y un **CRUD de productos**, con la misma estructura y stack que airApp.

## Usuarios de prueba (los crea `DatabaseSeeder` la primera vez que abre la app)

| Correo             | Contraseña     | Rol     |
|--------------------|----------------|---------|
| admin@crud.com     | Admin2026*     | ADMIN   |
| usuario@crud.com   | Usuario2026*   | USUARIO |

La primera vez que se instala la app, el seeder tarda unos segundos en crear los usuarios
(el hash de contraseña PBKDF2 es lento a propósito). Si el login falla en el primer segundo, intente de nuevo.

## Cómo abrirlo
1. Descomprima la carpeta `CrudApp`.
2. Android Studio → **File → Open** → seleccione la carpeta `CrudApp`.
3. Espere el Gradle Sync y ejecute con **Run ▶**.

## Estructura (`app/src/main/java/com/example/crudapp`)
- `data/local/entity`   → `UserEntity`, `ProductEntity`
- `data/local/dao`      → `UserDao`, `ProductDao` (insert / getAll / update / deleteById)
- `data/local/database` → `AppDatabase`, `DatabaseProvider`
- `data/local/seed`     → `DatabaseSeeder` (2 usuarios)
- `data/repository`     → `UserRepository`, `ProductRepository`
- `security`            → `PasswordHasher` (PBKDF2)
- `di`                  → `AppContainer`
- `ui/viewmodel`        → Login y Product (ViewModel + UiState + Factory)
- `ui/screens`          → `AppRoot`, `LoginScreen`, `ProductScreens` (lista + formulario)

## Cambiar la entidad del CRUD
El CRUD usa "Producto" (nombre, descripción, precio, cantidad). Para otra entidad, cambie
`ProductEntity`, `ProductDao`, `ProductRepository`, `ProductViewModel`, `ProductScreens.kt` y los textos de `strings.xml`.
