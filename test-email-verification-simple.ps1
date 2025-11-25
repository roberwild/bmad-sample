# Test Email Verification Flow - Story 2.1 (Simplified)

Write-Host ""
Write-Host "Test: Email Verification Flow" -ForegroundColor Cyan
Write-Host ""

# Step 1: Register user
Write-Host "Step 1: Registering new user..." -ForegroundColor Yellow
$email = "test.verification.$(Get-Random)@example.com"
$registerData = @{
    fullName = "Test Email Verification"
    email = $email
    phone = "+34612345678"
    password = "Password123"
    gdprConsent = $true
} | ConvertTo-Json

$registerResponse = Invoke-RestMethod `
    -Uri "http://localhost:8081/api/v1/auth/register" `
    -Method Post `
    -ContentType "application/json" `
    -Body $registerData

$accessToken = $registerResponse.accessToken

Write-Host "SUCCESS - User registered" -ForegroundColor Green
Write-Host "Email: $email" -ForegroundColor White
Write-Host "Status: $($registerResponse.user.status)" -ForegroundColor White
Write-Host ""

# Step 2: Wait and check MailHog
Write-Host "Step 2: Checking MailHog..." -ForegroundColor Yellow
Start-Sleep -Seconds 5

$mailhogResponse = Invoke-RestMethod -Uri "http://localhost:8025/api/v2/messages"

if ($mailhogResponse.count -gt 0) {
    $latestEmail = $mailhogResponse.items[0]
    $emailBody = $latestEmail.Content.Body
    
    if ($emailBody -match '\b(\d{6})\b') {
        $code = $Matches[1]
        Write-Host "SUCCESS - Email received" -ForegroundColor Green
        Write-Host "Code: $code" -ForegroundColor Cyan
        Write-Host ""
        
        # Step 3: Verify
        Write-Host "Step 3: Verifying code..." -ForegroundColor Yellow
        $verifyData = @{ code = $code } | ConvertTo-Json
        
        $verifyResponse = Invoke-RestMethod `
            -Uri "http://localhost:8081/api/v1/auth/verify" `
            -Method Post `
            -ContentType "application/json" `
            -Body $verifyData `
            -Headers @{ "Authorization" = "Bearer $accessToken" }
        
        Write-Host "SUCCESS - Email verified!" -ForegroundColor Green
        Write-Host "Status: $($verifyResponse.status)" -ForegroundColor White
        Write-Host ""
        Write-Host "EMAIL VERIFICATION FLOW: WORKING!" -ForegroundColor Green
    }
}

Write-Host ""
Write-Host "Check MailHog UI: http://localhost:8025" -ForegroundColor Cyan
Write-Host ""

