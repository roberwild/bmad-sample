# Test Password Recovery Flow - Story 2.3 (Simplified)

Write-Host ""
Write-Host "Test: Password Recovery Flow" -ForegroundColor Cyan
Write-Host ""

$email = "admin@clinicadental.com"

# Step 1: Request password reset
Write-Host "Step 1: Requesting password reset..." -ForegroundColor Yellow
$forgotPasswordData = @{
    email = $email
} | ConvertTo-Json

$forgotResponse = Invoke-RestMethod `
    -Uri "http://localhost:8081/api/v1/auth/forgot-password" `
    -Method Post `
    -ContentType "application/json" `
    -Body $forgotPasswordData

Write-Host "SUCCESS - Password reset requested" -ForegroundColor Green
Write-Host "Message: $($forgotResponse.message)" -ForegroundColor White
Write-Host ""

# Step 2: Check MailHog
Write-Host "Step 2: Checking MailHog..." -ForegroundColor Yellow
Start-Sleep -Seconds 5

$mailhogResponse = Invoke-RestMethod -Uri "http://localhost:8025/api/v2/messages"

if ($mailhogResponse.count -gt 0) {
    $latestEmail = $mailhogResponse.items[0]
    $emailBody = $latestEmail.Content.Body
    
    if ($emailBody -match 'token=([a-f0-9\-]{36})') {
        $resetToken = $Matches[1]
        Write-Host "SUCCESS - Recovery email received" -ForegroundColor Green
        Write-Host "Token: $($resetToken.Substring(0,20))..." -ForegroundColor Cyan
        Write-Host ""
        
        # Step 3: Validate token
        Write-Host "Step 3: Validating token..." -ForegroundColor Yellow
        $validateResponse = Invoke-RestMethod `
            -Uri "http://localhost:8081/api/v1/auth/reset-password/validate?token=$resetToken"
        
        Write-Host "SUCCESS - Token is valid" -ForegroundColor Green
        Write-Host "Email: $($validateResponse.email)" -ForegroundColor White
        Write-Host ""
        
        # Step 4: Reset password
        Write-Host "Step 4: Resetting password..." -ForegroundColor Yellow
        $resetPasswordData = @{
            token = $resetToken
            newPassword = "NewPassword123"
            confirmPassword = "NewPassword123"
        } | ConvertTo-Json
        
        $resetResponse = Invoke-RestMethod `
            -Uri "http://localhost:8081/api/v1/auth/reset-password" `
            -Method Post `
            -ContentType "application/json" `
            -Body $resetPasswordData
        
        Write-Host "SUCCESS - Password reset!" -ForegroundColor Green
        Write-Host "Message: $($resetResponse.message)" -ForegroundColor White
        Write-Host ""
        
        # Step 5: Login with new password
        Write-Host "Step 5: Testing login..." -ForegroundColor Yellow
        $loginData = @{
            email = $email
            password = "NewPassword123"
            rememberMe = $true
        } | ConvertTo-Json
        
        $loginResponse = Invoke-RestMethod `
            -Uri "http://localhost:8081/api/v1/auth/login" `
            -Method Post `
            -ContentType "application/json" `
            -Body $loginData
        
        Write-Host "SUCCESS - Login with new password!" -ForegroundColor Green
        Write-Host ""
        
        Write-Host "PASSWORD RECOVERY FLOW: WORKING!" -ForegroundColor Green
        Write-Host ""
        Write-Host "Note: Password changed from 'Admin123!' to 'NewPassword123'" -ForegroundColor Yellow
        Write-Host "To restore: Use forgot password flow with 'Admin123!' as new password" -ForegroundColor Yellow
    }
}

Write-Host ""
Write-Host "Check MailHog UI: http://localhost:8025" -ForegroundColor Cyan
Write-Host "Test in Browser: http://localhost:5173/forgot-password" -ForegroundColor Cyan
Write-Host ""

