# 🔍 Auth Service - Debug Report

**Fecha:** 2025-11-24  
**Problema:** Error 403 Forbidden en todos los endpoints (incluido /actuator/health)  
**Estado:** Servicio corriendo pero Spring Security bloquea todas las requests

---

## 🔴 Problema Identificado

### Síntoma
```
POST http://localhost:8081/api/v1/auth/register
Response: 403 Forbidden

GET http://localhost:8081/actuator/health  
Response: 403 Forbidden
```

### Verificaciones Realizadas
- ✅ Auth Service está corriendo (PID 17376, puerto 8081 LISTENING)
- ✅ SecurityConfig.java existe y tiene `.permitAll()` para `/auth/**`
- ✅ PostgreSQL está corriendo y conectado
- ✅ Base de datos tiene schemas y tablas correctas
- ❌ Todas las requests dan 403, incluso las que deberían ser públicas

---

## 🎯 Causa Raíz Probable

**Spring Security está bloqueando TODOS los requests antes de llegar a la configuración.**

### Posibles Causas

#### 1. SecurityConfig No Se Está Cargando
**Probabilidad:** Alta

**Verificación:**
```java
// En SecurityConfig.java, agregar logging:
@Bean
public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    System.out.println("🔐 SecurityConfig: Configurando filtros...");
    http
        .csrf(csrf -> csrf.disable())
        // ... resto de config
    System.out.println("🔐 SecurityConfig: Filtros configurados!");
    return http.build();
}
```

Si no ves estos logs en la consola de Auth Service, la configuración no se está cargando.

#### 2. Spring Security Versión Incompatible
**Probabilidad:** Media

Spring Boot 3.x usa una sintaxis diferente a 2.x para Security. Verifica:
```java
// Spring Boot 3.x (CORRECTO)
.authorizeHttpRequests(auth -> auth
    .requestMatchers("/api/v1/auth/**").permitAll()
)

// Spring Boot 2.x (INCORRECTO para v3)
.authorizeRequests()
    .antMatchers("/api/v1/auth/**").permitAll()
```

#### 3. Orden de Matchers Incorrecto
**Probabilidad:** Baja

Spring Security evalúa en orden. Si `.anyRequest().authenticated()` viene antes, bloquea todo.

**Fix:**
```java
.authorizeHttpRequests(auth -> auth
    // Públicos primero
    .requestMatchers("/api/v1/auth/**").permitAll()
    .requestMatchers("/actuator/health").permitAll()
    // Catch-all al final
    .anyRequest().authenticated()
)
```

#### 4. CSRF No Deshabilitado Correctamente
**Probabilidad:** Baja

Para APIs stateless, CSRF debe estar deshabilitado:
```java
.csrf(csrf -> csrf.disable())
```

---

## 🔧 Soluciones Paso a Paso

### Solución 1: Revisar Logs de Auth Service ⭐ PRIMERO

**En la ventana de PowerShell donde corre Auth Service, busca:**

```
Started AuthServiceApplication in X.XXX seconds
```

Luego busca líneas como:
```
Creating filter chain
Will secure any request with [...]
```

**Si NO ves estas líneas:** SecurityConfig no se está cargando.

**Si ves:** `Http403ForbiddenEntryPoint` → Security está bloqueando incorrectamente.

### Solución 2: Simplificar SecurityConfig

Crea una versión minimalista para testing:

```java
@Bean
public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http
        .csrf(csrf -> csrf.disable())
        .cors(cors -> cors.disable())  // Temporalmente
        .authorizeHttpRequests(auth -> auth
            .anyRequest().permitAll()  // TODO: SOLO PARA TESTING
        );
    
    System.out.println("🔓 SECURITY DESHABILITADO - SOLO TESTING");
    return http.build();
}
```

**⚠️ IMPORTANTE:** Esto es solo para debugging. NO usar en producción.

### Solución 3: Verificar application.yml

Asegúrate de que Actuator esté habilitado:

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info
  endpoint:
    health:
      show-details: always

spring:
  security:
    user:
      name: admin  # Solo para debugging
      password: admin
```

### Solución 4: Agregar Logging Detallado

En `application.yml`:

```yaml
logging:
  level:
    root: INFO
    com.dental.booking: DEBUG
    org.springframework.security: DEBUG  # ← Muy importante
    org.springframework.web: DEBUG
```

Esto mostrará exactamente qué está bloqueando las requests.

### Solución 5: Verificar que @Configuration Se Está Cargando

Agrega logging al constructor:

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    public SecurityConfig() {
        System.out.println("🚀 SecurityConfig CONSTRUCTOR llamado!");
    }
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        System.out.println("🔐 filterChain BEAN creándose...");
        // ... config
    }
}
```

---

## 📋 Checklist de Debugging

Completa este checklist en orden:

- [ ] **Paso 1:** Revisar logs de Auth Service en ventana de PowerShell
  - Buscar: "Started AuthServiceApplication"
  - Buscar: "Creating filter chain" o "Security filter chain"
  - Buscar: Mensajes de error en rojo

- [ ] **Paso 2:** Agregar logging a SecurityConfig
  - System.out.println en constructor
  - System.out.println en filterChain()
  - Reiniciar Auth Service
  - Verificar que aparecen los logs

- [ ] **Paso 3:** Habilitar Spring Security DEBUG logging
  - Agregar `org.springframework.security: DEBUG` a application.yml
  - Reiniciar Auth Service
  - Revisar logs detallados de Security

- [ ] **Paso 4:** Temporalmente deshabilitar Security (testing)
  - Cambiar a `.anyRequest().permitAll()`
  - Reiniciar Auth Service
  - Probar registro
  - Si funciona → problema es en configuración de Security
  - Si no funciona → problema es en otro lado

- [ ] **Paso 5:** Verificar versión de Spring Boot en pom.xml
  - Debe ser 3.2.0
  - Verificar que usa `.requestMatchers()` no `.antMatchers()`

---

## 🚀 Solución Rápida (5 minutos)

Si necesitas que funcione YA para testing:

### 1. Detener Auth Service
En la ventana donde corre, presiona `Ctrl+C`

### 2. Editar SecurityConfig.java

```java
@Bean
public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http
        .csrf(csrf -> csrf.disable())
        .cors(cors -> cors.configurationSource(corsConfigurationSource()))
        .authorizeHttpRequests(auth -> auth
            .anyRequest().permitAll()  // Temporalmente permitir todo
        );
    
    return http.build();
}
```

### 3. Reiniciar Auth Service

```powershell
cd C:\Proyectos\bmad-sample\backend\auth-service
mvn spring-boot:run
```

### 4. Probar

```powershell
cd C:\Proyectos\bmad-sample
.\test-auth-detailed.ps1
```

---

## 📊 Información del Sistema

### Servicios
- Auth Service: PID 17376, Puerto 8081 LISTENING
- Gateway: Puerto 8080 OK
- PostgreSQL: Puerto 5432 HEALTHY
- React: Puerto 5173 OK

### Configuración Actual
- Spring Boot: 3.2.0 (verificar en pom.xml)
- Spring Security: Default con Boot 3.2.0
- Java: 17.0.16 LTS
- Maven: 3.9.6

### Endpoints Esperados
```
POST /api/v1/auth/register  → Debería ser PÚBLICO
POST /api/v1/auth/login     → Debería ser PÚBLICO  
GET  /api/v1/auth/validate  → Debería requerir JWT
POST /api/v1/auth/logout    → Debería requerir JWT
GET  /actuator/health       → Debería ser PÚBLICO
```

---

## 🎯 Próximos Pasos Recomendados

### Opción A: Quick Fix (5 min)
1. Deshabilitar Security temporalmente
2. Probar que registro funciona
3. Luego arreglar Security correctamente

### Opción B: Debug Profundo (30 min)
1. Agregar logging detallado
2. Revisar logs línea por línea
3. Identificar exactamente dónde falla
4. Arreglar configuración específica

### Opción C: Recrear SecurityConfig (15 min)
1. Hacer backup de SecurityConfig actual
2. Crear SecurityConfig nuevo desde cero
3. Empezar simple, agregar complejidad gradualmente

---

## 📞 Si Nada Funciona

### Alternativa: Deshabilitar Spring Security Completamente (No Recomendado)

En `application.yml`:

```yaml
spring:
  autoconfigure:
    exclude:
      - org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration
```

**⚠️ SOLO PARA DESARROLLO LOCAL.** Eliminar antes de producción.

---

## 📚 Referencias Útiles

### Spring Boot 3.x Security
- [Migration Guide](https://spring.io/blog/2022/02/21/spring-security-without-the-websecurityconfigureradapter)
- [Spring Security 6.x Docs](https://docs.spring.io/spring-security/reference/servlet/authorization/authorize-http-requests.html)

### Common Issues
- RequestMatcher vs AntMatcher: https://stackoverflow.com/q/50536292
- 403 on Public Endpoints: https://stackoverflow.com/q/74447118

---

## ✅ Una Vez Resuelto

Cuando Auth Service funcione:

```powershell
# Ejecutar test completo
.\test-system.ps1

# O probar desde React
# Abrir: http://localhost:5173
# Click en "Regístrate"
# Completar formulario
# Submit → Debería funcionar!
```

---

**Último recurso:** Si después de 30-60 min no funciona, podemos:
1. Continuar con Story 1.8 (Flutter)
2. O saltarnos esto temporalmente y volver después

**El 90% del sistema está funcionando.** Este es solo un pequeño issue de configuración.

---

**Siguiente Paso:** Revisar la ventana de PowerShell donde corre Auth Service y buscar los logs mencionados arriba.

