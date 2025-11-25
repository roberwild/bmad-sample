# Script para crear usuario admin y datos iniciales
Write-Host "Creando usuario admin..." -ForegroundColor Cyan

# SQL para insertar usuario admin
$sql = "INSERT INTO dental_booking_users.users (id, email, password_hash, full_name, phone, role, status, gdpr_consent_at, gdpr_consent_ip, created_at, updated_at) VALUES (gen_random_uuid(), 'admin@dental.com', '\$2a\$12\$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5GyYIvApYrQK.', 'Administrador Sistema', '+34600000000', 'ADMIN', 'ACTIVE', NOW(), '127.0.0.1', NOW(), NOW()) ON CONFLICT (email) DO NOTHING; SELECT email, full_name, role, status FROM dental_booking_users.users WHERE email='admin@dental.com';"

docker exec dental_postgres psql -U dental_user -d dental_booking -c $sql

if ($LASTEXITCODE -eq 0) {
    Write-Host "Usuario admin creado exitosamente" -ForegroundColor Green
    Write-Host "Email: admin@dental.com" -ForegroundColor Cyan
    Write-Host "Password: Password123" -ForegroundColor Cyan
} else {
    Write-Host "Error al crear usuario admin" -ForegroundColor Red
}
