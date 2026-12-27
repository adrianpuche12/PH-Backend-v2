# Infraestructura y Ambientes — Proyecto Humberto V2

> **Actualizado:** 27-Dic-2026
> **IMPORTANTE:** Railway fue abandonado. Todo corre en Contabo 62.171.160.238 desde el 27-Dic-2026.
> NeonDB fue abandonado. La DB es PostgreSQL en el mismo Contabo.

---

## Arquitectura de ambientes

```
PROD  (master)   → lospolloshermanos.org         → Contabo :8100 + Vercel
DEV   (develop)  → dev.lospolloshermanos.org     → Contabo :8101 + Vercel
LOCAL            → localhost:8081 / 8082          → Maven + Expo (tunnel SSH a Contabo DB)
```

---

## URLs

| Ambiente | Frontend | Backend API | DB |
|----------|----------|-------------|-----|
| **PROD** | `https://lospolloshermanos.org` | `https://api.lospolloshermanos.org` | `humberto_v2_prod` en Contabo :5435 |
| **DEV** | `https://dev.lospolloshermanos.org` | `https://api-dev.lospolloshermanos.org` | `humberto_v2_dev` en Contabo :5435 |
| **LOCAL** | `http://localhost:8081` | `http://localhost:8082` | `humberto_v2_dev` vía SSH tunnel |

---

## Servidor Contabo — acceso SSH

**IP:** `62.171.160.238`
**Usuario:** `root`
**Clave SSH:** `~/.ssh/claude_geronimo`

```bash
# Conectar al servidor
ssh -i ~/.ssh/claude_geronimo root@62.171.160.238

# Si la red bloquea el puerto 5432/5435 (ISP) — túnel para DB local
ssh -N -L 5435:127.0.0.1:5435 -i ~/.ssh/claude_geronimo root@62.171.160.238
```

**La clave `claude_geronimo` también está usada como `CONTABO_SSH_KEY` en los GitHub Actions secrets del repo backend.**

---

## Docker — ubicaciones en Contabo

### PROD
```
/opt/humberto-v2/prod/
├── docker-compose.yml
└── .env               ← credenciales, NO commitear
```
Contenedor: `humberto-v2-backend-prod` → puerto `8100`
Imagen: `adrianpuche/humberto-v2-backend:latest`

### DEV
```
/opt/humberto-v2/dev/
├── docker-compose.yml
└── .env
```
Contenedor: `humberto-v2-backend-dev` → puerto `8101`
Imagen: `adrianpuche/humberto-v2-backend:dev-latest`

### Comandos útiles en Contabo

```bash
# Ver contenedores corriendo
docker ps --format 'table {{.Names}}\t{{.Status}}\t{{.Ports}}'

# Reiniciar backend PROD manualmente
cd /opt/humberto-v2/prod
docker-compose pull humberto-v2-backend-prod
docker rm -f humberto-v2-backend-prod
docker-compose up -d humberto-v2-backend-prod

# Reiniciar backend DEV manualmente
cd /opt/humberto-v2/dev
docker-compose pull humberto-v2-backend-dev
docker rm -f humberto-v2-backend-dev
docker-compose up -d humberto-v2-backend-dev

# Ver logs en tiempo real
docker logs -f humberto-v2-backend-prod
docker logs -f humberto-v2-backend-dev
```

---

## Base de datos — PostgreSQL en Contabo

**Contenedor:** `humberto-v2-postgres`
**Host interno Docker:** `humberto-v2-postgres`
**Puerto externo:** `62.171.160.238:5435`
**Puerto interno:** `5432`

| BD | Ambiente | Owner |
|----|----------|-------|
| `humberto_v2_prod` | PROD | `humberto_owner` |
| `humberto_v2_dev` | DEV + LOCAL | `humberto_owner` |

**Credenciales:** en Obsidian Vault → `Proyecto Humberto V2 / CREDENCIALES MASTER.md`

```bash
# Conectar directo desde Contabo
docker exec -it humberto-v2-postgres psql -U humberto_owner -d humberto_v2_prod

# Conectar desde local (requiere túnel SSH activo en otra terminal)
psql -h 127.0.0.1 -p 5435 -U humberto_owner -d humberto_v2_dev
```

> ⚠️ NeonDB fue ABANDONADO — no existe, no buscar credenciales, no conectarse.

---

## nginx en Contabo

| Dominio | Archivo config | Puerto destino |
|---------|---------------|----------------|
| `api.lospolloshermanos.org` | `/etc/nginx/sites-available/api.lospolloshermanos.org` | `localhost:8100` |
| `api-dev.lospolloshermanos.org` | `/etc/nginx/sites-available/api-dev.lospolloshermanos.org` | `localhost:8101` |
| `keycloak.belopia.app` | `/etc/nginx/sites-available/keycloak.belopia.app` | `localhost:8097` |

```bash
# Recargar nginx tras cambios
nginx -t && nginx -s reload

# Renovar certificados SSL (auto, pero se puede forzar)
certbot renew --dry-run
```

**SSL:** Let's Encrypt para `api.lospolloshermanos.org` (emitido 27-Dic-2026, vence 27-Mar-2027).
Auto-renovación activa: `certbot.timer` (systemd).

---

## Autenticación — Keycloak

**URL pública:** `https://keycloak.belopia.app`
**Contenedor en Contabo:** `ph-v2-keycloak` → puerto `8097`
**Admin console:** `https://keycloak.belopia.app/admin`

| Realm | Ambiente | client_id |
|-------|----------|-----------|
| `proyecto-h-prod` | PROD | `proyecto-h-client` |
| `proyecto-h-dev` | DEV + LOCAL | `proyecto-h-client` |

**Credenciales Keycloak admin:** en Obsidian Vault → `Proyecto Humberto V2 / CREDENCIALES MASTER.md`

### Usuarios PROD (entregados al cliente)
| Usuario | Contraseña |
|---------|-----------|
| `AdminPH-1988` | `Pollos1988#` |
| `AdminPH-1989` | `Pollos1989#` |
| `AdminPH-1990` | `Pollos1990#` |
| `darlin` | ver vault |
| `kim` | ver vault |
| `rosa` | ver vault |
| `nancy` | ver vault |
| `irra` | ver vault |
| `yadi` | ver vault |
| `francisca` | ver vault |

### Usuarios DEV (pruebas)
| Usuario | Contraseña | Rol |
|---------|-----------|-----|
| `admin-dev` | `Admin123456!` | Admin |
| `mariana123` | `mariana123` | CAJERO |
| `mariana1234` | `mariana1234` | ENCARGADO |
| `mariana12345` | `mariana12345` | SOCIO |
| `mariana123456` | `mariana123456` | CONTADOR |

### CORS — dominios en Keycloak
Al agregar nuevo dominio frontend, registrar en:
`keycloak.belopia.app` → realm → Clients → `proyecto-h-client` → WebOrigins y RedirectURIs

Dominios actuales: `lospolloshermanos.org`, `dev.lospolloshermanos.org`, `localhost:8081`

---

## Storage — Cloudflare R2

- **Bucket:** `humberto-comprobantes` (Western Europe)
- **URL pública:** `https://pub-7e31005d201d4d34894758b2b1d00d9a.r2.dev`
- **Login Cloudflare:** `jorgepuche02@gmail.com` (Google)
- Folder DEV: `local/comprobantes/`
- Folder PROD: `prod/comprobantes/`

---

## CI/CD — GitHub Actions

### Backend (`PH-Backend-v2`)
```
push a develop → Unit Tests → Build Docker dev-latest → SSH Contabo → restart DEV container
push a master  → Unit Tests → Build Docker latest     → SSH Contabo → restart PROD container
```

**Secret requerido:** `CONTABO_SSH_KEY` (clave privada de `~/.ssh/claude_geronimo`) en repo GitHub.

**Archivo:** `.github/workflows/deploy.yml`

### Frontend (`PH-Fronend-v2`)
```
push a develop/master → TypeScript check + Expo web build → Vercel auto-deploy
```

Vercel env vars:
- PROD: `EXPO_PUBLIC_API_URL=https://api.lospolloshermanos.org`, `EXPO_PUBLIC_KEYCLOAK_REALM=proyecto-h-prod`
- DEV: `EXPO_PUBLIC_API_URL=https://api-dev.lospolloshermanos.org`, `EXPO_PUBLIC_KEYCLOAK_REALM=proyecto-h-dev`

---

## Levantar entorno LOCAL

```bash
# PASO 0 — túnel SSH (ISP bloquea puerto 5435 directo)
# Dejar corriendo en una terminal aparte
ssh -N -L 5435:127.0.0.1:5435 -i ~/.ssh/claude_geronimo root@62.171.160.238

# PASO 1 — Backend (Git Bash / PowerShell)
# Java 21 requerido
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-21.0.5.11-hotspot"
& "C:\Users\jorge\.m2\wrapper\dists\apache-maven-3.9.12-bin\5nmfsn99br87k5d4ajlekdq10k\apache-maven-3.9.12\bin\mvn.cmd" `
  spring-boot:run -DskipTests `
  -Dspring-boot.run.jvmArguments="-Dserver.port=8082"
# → http://localhost:8082 (usa application-local.properties → Contabo PostgreSQL)

# PASO 2 — Frontend
cd "C:/Users/jorge/OneDrive/Desktop/PH - v2/PH-Fronend-v2"
npx expo start --web --port 8081
# → http://localhost:8081
```

**`application-local.properties`** (en `PH/src/main/resources/`, NO commitear):
```properties
spring.datasource.url=jdbc:postgresql://127.0.0.1:5435/humberto_v2_dev?sslmode=disable
spring.datasource.username=humberto_owner
spring.datasource.password=<ver vault>
server.port=8082
spring.profiles.active=local
keycloak.url=https://keycloak.belopia.app
keycloak.realm=proyecto-h-dev
```

**`.env.local`** (en `PH-Fronend-v2/`, NO commitear):
```
EXPO_PUBLIC_API_URL=http://localhost:8082
EXPO_PUBLIC_KEYCLOAK_URL=https://keycloak.belopia.app
EXPO_PUBLIC_KEYCLOAK_REALM=proyecto-h-dev
```

---

## Docker Hub

- Backend: `adrianpuche/humberto-v2-backend`
- Frontend: `adrianpuche/humberto-v2-frontend`
- Tags: `latest` (PROD) / `dev-latest` (DEV)

---

## Repos GitHub

- Backend: `adrianpuche12/PH-Backend-v2`
- Frontend: `adrianpuche12/PH-Fronend-v2`
- Estrategia: feature branches → develop → master

---

## Health checks rápidos

```bash
# PROD
curl https://api.lospolloshermanos.org/actuator/health

# DEV
curl https://api-dev.lospolloshermanos.org/actuator/health

# Keycloak realm PROD
curl https://keycloak.belopia.app/realms/proyecto-h-prod

# Keycloak realm DEV
curl https://keycloak.belopia.app/realms/proyecto-h-dev
```

---

## Tests

```bash
cd PH
# PowerShell (Windows)
& "C:\Users\jorge\.m2\wrapper\...\mvn.cmd" test
# Total: 370 tests, 0 fallas (Dic-2026)
# Corren automáticamente en cada push vía GitHub Actions
```
