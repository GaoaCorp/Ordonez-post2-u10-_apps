# Ordoñez - Post 2 - Unidad 10: Automatización con Fastlane

[![Android CI/CD](https://github.com/GaoaCorp/Ordonez-post2-u10-_apps/actions/workflows/android-ci.yml/badge.svg)](https://github.com/GaoaCorp/Ordonez-post2-u10-_apps/actions/workflows/android-ci.yml)

Proyecto Android que automatiza el proceso de publicación usando **Fastlane** con lanes para Internal Testing y staged rollout en producción, implementa **feature flags** con Firebase Remote Config para desacoplar despliegue de lanzamiento, y utiliza **Conventional Commits** para versionamiento semántico automático.

---

## Tabla de Contenidos

- [Descripción del Sistema](#descripción-del-sistema)
- [Flujo Completo del Pipeline](#flujo-completo-del-pipeline)
- [Estructura del Proyecto](#estructura-del-proyecto)
- [Configuración de GitHub Secrets](#configuración-de-github-secrets)
- [Fastlane Lanes Disponibles](#fastlane-lanes-disponibles)
- [Feature Flag con Firebase Remote Config](#feature-flag-con-firebase-remote-config)
- [Conventional Commits](#conventional-commits)
- [Cómo Replicar la Configuración](#cómo-replicar-la-configuración)
- [Checkpoints Verificados](#checkpoints-verificados)

---

## Descripción del Sistema

Este proyecto implementa un sistema completo de publicación automatizada que incluye:

1. **Fastlane** para automatizar la publicación en Google Play (Internal Testing, Production con staged rollout, y promoción entre tracks).
2. **Firebase Remote Config** para gestionar feature flags y permitir rollouts graduales sin publicar nuevas versiones del APK.
3. **Conventional Commits** validados con commitlint para garantizar versionamiento semántico predecible.
4. **GitHub Actions** orquestando todo el pipeline desde el commit hasta la distribución.

---

## Flujo Completo del Pipeline

```
┌──────────────┐    ┌──────────────┐    ┌──────────────┐    ┌──────────────┐    ┌──────────────┐
│   COMMIT     │───>│   GITHUB     │───>│   FASTLANE   │───>│  PLAY STORE  │───>│ FEATURE FLAG │
│ Conventional │    │   ACTIONS    │    │  lane :beta  │    │   Internal   │    │   Firebase   │
│   (feat:)    │    │ Lint + Tests │    │ assembleAAB  │    │   Testing    │    │ Remote Config│
└──────────────┘    └──────────────┘    └──────────────┘    └──────────────┘    └──────────────┘
       │                   │                    │                   │                    │
       ▼                   ▼                    ▼                   ▼                    ▼
   commitlint        Quality Gate         Auto version        Notif testers       Rollout gradual
   valida formato    cobertura 60%        increment              vía Play          sin nueva versión
```

### Etapas detalladas

1. **Developer hace commit** con formato `feat: descripcion` (validado por commitlint)
2. **Push a main** dispara el workflow de GitHub Actions
3. **Job lint-and-test** ejecuta lint, pruebas unitarias y verifica cobertura JaCoCo ≥ 60%
4. **Job build-and-distribute** ejecuta `bundle exec fastlane beta`:
   - Lee el último versionCode de Internal Testing y lo incrementa
   - Firma el AAB con el Keystore desde Secrets
   - Sube el AAB a Internal Testing en Play Console
5. **Firebase Remote Config** controla si la nueva pantalla se muestra al 10% de usuarios

---

## Estructura del Proyecto

```
Ordonez-post2-u10-_apps/
├── .github/
│   └── workflows/
│       └── android-ci.yml          # Workflow con Fastlane
├── fastlane/
│   ├── Appfile                     # Config del package + credenciales
│   └── Fastfile                    # 3 lanes: beta, production, promote_to_beta
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/myapp/
│   │   │   │   ├── MainActivity.kt        # Decide UI segun feature flag
│   │   │   │   ├── MainViewModel.kt       # Lee Firebase Remote Config
│   │   │   │   └── Calculator.kt
│   │   │   └── res/
│   │   │       └── layout/
│   │   │           ├── activity_main.xml         # Pantalla Legacy
│   │   │           └── activity_main_new.xml     # Pantalla Nueva
│   │   └── test/
│   │       └── java/com/example/myapp/
│   │           └── CalculatorTest.kt
│   └── build.gradle.kts            # Firebase BoM + Remote Config
├── docs/
│   ├── checkpoint1.png             # Fastlane lanes
│   ├── checkpoint2.png             # Feature flag en Firebase
│   └── checkpoint3.png             # GitHub Actions ejecutando Fastlane
├── Gemfile                         # Dependencias Ruby
├── Gemfile.lock                    # Versiones lockeadas
├── .commitlintrc.json              # Reglas de Conventional Commits
├── build.gradle.kts
├── settings.gradle.kts
├── .gitignore                      # Excluye .jks y credenciales JSON
└── README.md
```

---

## Configuración de GitHub Secrets

Para que el pipeline funcione, se requieren **7 secrets** configurados en GitHub (Settings → Secrets and variables → Actions):

| Secret | Descripción | Cómo obtenerlo |
|--------|-------------|----------------|
| `KEYSTORE_BASE64` | Keystore en Base64 | `base64 -i release-key.jks \| tr -d "\n"` |
| `KEYSTORE_PASS` | Contraseña del Keystore | Definida al crear el .jks |
| `KEY_ALIAS` | Alias del Keystore | Ejemplo: `myapp` |
| `KEY_PASS` | Contraseña del alias | Puede coincidir con KEYSTORE_PASS |
| `FIREBASE_APP_ID` | App ID de Firebase | Console Firebase → Configuración |
| `FIREBASE_TOKEN` | Token de Firebase CLI | `firebase login:ci` |
| `PLAY_CREDENTIALS_BASE64` | Service Account JSON en Base64 | Google Cloud Console → Service Account |
| `SLACK_WEBHOOK_URL` | (Opcional) Webhook de Slack | Slack workspace → Apps |

> ⚠️ **IMPORTANTE**: Los archivos `release-key.jks` y `google-play-credentials.json` están en `.gitignore` y **nunca deben subirse al repositorio**.

---

## Fastlane Lanes Disponibles

### `bundle exec fastlane beta`
Distribuye un build firmado a **Internal Testing** de Google Play Console.
- Incrementa el versionCode automáticamente
- Genera el AAB firmado con el Keystore
- Sube a Play Console (track: internal)
- Notifica al equipo vía Slack (opcional)

### `bundle exec fastlane production`
Publica en **producción con staged rollout al 5%**.
- Mismo flujo de build firmado
- Sube a Play Console (track: production)
- Aplica rollout = 0.05 (5% de usuarios)

### `bundle exec fastlane promote_to_beta`
Promueve la versión actual de **Internal Testing a Beta** con rollout completo (100%).

---

## Feature Flag con Firebase Remote Config

El proyecto implementa el feature flag `new_home_screen_enabled` para controlar la visibilidad de una nueva pantalla principal sin necesidad de publicar una nueva versión del APK.

### Implementación en código

```kotlin
class MainViewModel : ViewModel() {
    private val remoteConfig = Firebase.remoteConfig
    
    init {
        remoteConfig.setDefaultsAsync(
            mapOf("new_home_screen_enabled" to false)
        )
        remoteConfig.fetchAndActivate()
    }
    
    val isNewHomeEnabled: Boolean
        get() = remoteConfig.getBoolean("new_home_screen_enabled")
}
```

### Configuración en Firebase Console

1. Ir a **Firebase Console → Remote Config**
2. Crear parámetro: `new_home_screen_enabled` (Boolean)
3. Valor por defecto: `false`
4. Crear condición `rollout_10_percent` con expresión: `percent <= 10`
5. Asignar al parámetro: si condición se cumple → `true`, sino → `false`
6. Publicar cambios

Con esto, solo el 10% de los usuarios verán la nueva pantalla, y se puede escalar gradualmente o desactivar instantáneamente si hay problemas.

---

## Conventional Commits

El proyecto utiliza **Conventional Commits** para garantizar mensajes de commit consistentes y permitir generación automática de changelogs y versionamiento semántico.

### Tipos permitidos y su impacto

| Tipo | Impacto SemVer | Ejemplo |
|------|----------------|---------|
| `feat:` | **MINOR** (1.X.0) | `feat: agrega feature flag para nueva pantalla` |
| `fix:` | **PATCH** (1.0.X) | `fix: corrige crash al rotar pantalla` |
| `feat!:` o `BREAKING CHANGE` | **MAJOR** (X.0.0) | `feat!: cambia API de autenticacion` |
| `chore:` | Sin impacto | `chore: actualiza dependencias` |
| `docs:` | Sin impacto | `docs: actualiza README` |
| `refactor:` | Sin impacto | `refactor: simplifica ViewModel` |
| `test:` | Sin impacto | `test: agrega tests para Calculator` |
| `ci:` | Sin impacto | `ci: integra Fastlane en workflow` |

### Configuración (`.commitlintrc.json`)

```json
{
  "extends": ["@commitlint/config-conventional"],
  "rules": {
    "subject-max-length": [2, "always", 72],
    "body-max-line-length": [0, "always", 100]
  }
}
```

---

## Cómo Replicar la Configuración

### Paso 1: Generar Keystore (en tu PC)

```powershell
keytool -genkey -v -keystore release-key.jks -alias myapp -keyalg RSA -keysize 2048 -validity 10000
```

### Paso 2: Codificar Keystore en Base64

```powershell
# Windows PowerShell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("release-key.jks"))
```

### Paso 3: Configurar Service Account de Google Play

1. Google Cloud Console → IAM & Admin → Service Accounts
2. Crear nueva service account con rol "Service Account User"
3. Generar key JSON
4. Codificar en Base64:
   ```powershell
   [Convert]::ToBase64String([IO.File]::ReadAllBytes("google-play-credentials.json"))
   ```
5. En Play Console: vincular esta service account con permisos "Release manager"

### Paso 4: Instalar Fastlane localmente (opcional, para pruebas)

```powershell
gem install bundler
bundle install
bundle exec fastlane lanes
```

### Paso 5: Configurar Firebase Remote Config

1. Firebase Console → Remote Config
2. Crear parámetro `new_home_screen_enabled` (Boolean, default: false)
3. Crear condición `rollout_10_percent` con `percent <= 10`
4. Aplicar condición al parámetro
5. Publicar cambios

### Paso 6: Subir todo a GitHub

```powershell
git init
git remote add origin https://github.com/GaoaCorp/Ordonez-post2-u10-_apps.git
git branch -M main

# Tres commits con formato Conventional
git add app/ build.gradle.kts settings.gradle.kts gradle.properties gradle/ .gitignore .commitlintrc.json
git commit -m "feat: agrega proyecto Android con feature flag Firebase Remote Config"

git add fastlane/ Gemfile Gemfile.lock .github/
git commit -m "feat: integra Fastlane con lanes beta y production"

git add README.md docs/
git commit -m "chore: configura commitlint y documenta flujo completo"

git push -u origin main
```

---

## Checkpoints Verificados

### ✅ Checkpoint 1: Fastlane Configurado

- [x] Directorio `fastlane/` con `Appfile` y `Fastfile` correctamente configurados
- [x] `bundle exec fastlane lanes` lista las 3 lanes sin errores de sintaxis
- [x] `Gemfile.lock` commiteado para reproducibilidad de versiones
- [x] Archivos `.jks` y `google-play-credentials.json` en `.gitignore`

![Checkpoint 1](docs/checkpoint1.png)

---

### ✅ Checkpoint 2: Feature Flag Implementado

- [x] SDK de Firebase Remote Config integrado, proyecto compila sin errores
- [x] Feature flag `new_home_screen_enabled` creado en Firebase Console con valor por defecto `false`
- [x] La aplicación muestra pantalla Legacy cuando flag = false, nueva pantalla cuando flag = true
- [x] Condición de rollout al 10% configurada en Firebase

![Checkpoint 2](docs/checkpoint2.png)

---

### ✅ Checkpoint 3: Versionamiento y Documentación

- [x] Fastfile tiene las 3 lanes (`beta`, `production`, `promote_to_beta`) con `desc` en cada una
- [x] README documenta el flujo completo: commit → pipeline → Fastlane → Play Store → Feature Flag
- [x] Repositorio tiene mínimo 3 commits con formato Conventional Commits
- [x] Pipeline de GitHub Actions ejecuta `bundle exec fastlane beta` exitosamente

![Checkpoint 3](docs/checkpoint3.png)

---

## Comandos útiles

```bash
# Listar lanes disponibles
bundle exec fastlane lanes

# Ejecutar lane beta localmente
bundle exec fastlane beta

# Validar formato de commits
npx commitlint --from HEAD~3 --to HEAD --verbose

# Verificar cobertura JaCoCo
./gradlew jacocoTestCoverageVerification
```

---

## Autor

**Ordoñez** - Ingeniería de Sistemas  
Universidad de Santander - 2026  
Curso: Aplicaciones Móviles - Unidad 10: CI/CD, Publicación y Operación  
Post-Contenido 2: Automatización con Fastlane

---

## Licencia

Proyecto académico desarrollado con fines educativos.
