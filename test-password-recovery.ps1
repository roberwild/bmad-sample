# Test Password Recovery Flow - Story 2.3

Write-Host ""
Write-Host "═══════════════════════════════════════════════" -ForegroundColor Cyan
Write-Host "  🔐 Test: Password Recovery Flow (Story 2.3)" -ForegroundColor Cyan
Write-Host "═══════════════════════════════════════════════" -ForegroundColor Cyan
Write-Host ""

# Use existing admin user for testing
$email = "admin@clinicadental.com"

# Step 1: Request password reset
Write-Host "Step 1: Requesting password reset..." -ForegroundColor Yellow
$forgotPasswordData = @{
    email = $email
} | ConvertTo-Json

try {
    $forgotResponse = Invoke-RestMethod `
        -Uri "http://localhost:8081/api/v1/auth/forgot-password" `
        -Method Post `
        -ContentType "application/json" `
        -Body $forgotPasswordData `
        -TimeoutSec 10
    
    Write-Host "   ✅ Password reset requested successfully" -ForegroundColor Green
    Write-Host "   Message: $($forgotResponse.message)" -ForegroundColor White
    Write-Host ""
    
    # Step 2: Check MailHog for recovery email
    Write-Host "Step 2: Checking MailHog for recovery email..." -ForegroundColor Yellow
    Start-Sleep -Seconds 5
    
    try {
        $mailhogResponse = Invoke-RestMethod `
            -Uri "http://localhost:8025/api/v2/messages" `
            -Method Get
        
        if ($mailhogResponse.count -gt 0) {
            $latestEmail = $mailhogResponse.items[0]
            $emailBody = $latestEmail.Content.Body
            
            # Extract reset token from email (UUID format)
            if ($emailBody -match 'token=([a-f0-9\-]{36})') {
                $resetToken = $Matches[1]
                Write-Host "   ✅ Recovery email received in MailHog" -ForegroundColor Green
                Write-Host "   Reset Token: $($resetToken.Substring(0,20))..." -ForegroundColor Cyan
                Write-Host ""
                
                # Step 3: Validate token
                Write-Host "Step 3: Validating reset token..." -ForegroundColor Yellow
                try {
                    $validateResponse = Invoke-RestMethod `
                        -Uri "http://localhost:8081/api/v1/auth/reset-password/validate?token=$resetToken" `
                        -Method Get `
                        -TimeoutSec 10
                    
                    if ($validateResponse.valid) {
                        Write-Host "   ✅ Token is valid!" -ForegroundColor Green
                        Write-Host "   Email: $($validateResponse.email)" -ForegroundColor White
                        Write-Host ""
                        
                        # Step 4: Reset password
                        Write-Host "Step 4: Resetting password..." -ForegroundColor Yellow
                        $newPassword = "NewPassword123"
                        $resetPasswordData = @{
                            token = $resetToken
                            newPassword = $newPassword
                            confirmPassword = $newPassword
                        } | ConvertTo-Json
                        
                        try {
                            $resetResponse = Invoke-RestMethod `
                                -Uri "http://localhost:8081/api/v1/auth/reset-password" `
                                -Method Post `
                                -ContentType "application/json" `
                                -Body $resetPasswordData `
                                -TimeoutSec 10
                            
                            Write-Host "   ✅ Password reset successfully!" -ForegroundColor Green
                            Write-Host "   Message: $($resetResponse.message)" -ForegroundColor White
                            Write-Host ""
                            
                            # Step 5: Verify login with new password
                            Write-Host "Step 5: Testing login with new password..." -ForegroundColor Yellow
                            $loginData = @{
                                email = $email
                                password = $newPassword
                                rememberMe = $true
                            } | ConvertTo-Json
                            
                            try {
                                $loginResponse = Invoke-RestMethod `
                                    -Uri "http://localhost:8081/api/v1/auth/login" `
                                    -Method Post `
                                    -ContentType "application/json" `
                                    -Body $loginData `
                                    -TimeoutSec 10
                                
                                Write-Host "   ✅ Login successful with new password!" -ForegroundColor Green
                                Write-Host "   User: $($loginResponse.user.email)" -ForegroundColor White
                                Write-Host ""
                                
                                # Step 6: Reset password back to original
                                Write-Host "Step 6: Resetting password back to original..." -ForegroundColor Yellow
                                Start-Sleep -Seconds 3
                                
                                # Request new reset
                                $forgotResponse2 = Invoke-RestMethod `
                                    -Uri "http://localhost:8081/api/v1/auth/forgot-password" `
                                    -Method Post `
                                    -ContentType "application/json" `
                                    -Body $forgotPasswordData `
                                    -TimeoutSec 10
                                
                                Start-Sleep -Seconds 5
                                
                                # Get new token
                                $mailhogResponse2 = Invoke-RestMethod `
                                    -Uri "http://localhost:8025/api/v2/messages" `
                                    -Method Get
                                
                                if ($mailhogResponse2.count -gt 0) {
                                    $latestEmail2 = $mailhogResponse2.items[0]
                                    $emailBody2 = $latestEmail2.Content.Body
                                    
                                    if ($emailBody2 -match 'token=([a-f0-9\-]{36})') {
                                        $resetToken2 = $Matches[1]
                                        
                                        $resetPasswordData2 = @{
                                            token = $resetToken2
                                            newPassword = "Admin123!"
                                            confirmPassword = "Admin123!"
                                        } | ConvertTo-Json
                                        
                                        $resetResponse2 = Invoke-RestMethod `
                                            -Uri "http://localhost:8081/api/v1/auth/reset-password" `
                                            -Method Post `
                                            -ContentType "application/json" `
                                            -Body $resetPasswordData2 `
                                            -TimeoutSec 10
                                        
                                        Write-Host "   ✅ Password restored to original" -ForegroundColor Green
                                        Write-Host ""
                                        
                                        Write-Host "═══════════════════════════════════════════════" -ForegroundColor Green
                                        Write-Host "  🎉 PASSWORD RECOVERY FLOW: SUCCESS!" -ForegroundColor Green
                                        Write-Host "═══════════════════════════════════════════════" -ForegroundColor Green
                                        Write-Host ""
                                        Write-Host "✅ 1. Password reset requested" -ForegroundColor Green
                                        Write-Host "✅ 2. Recovery email sent" -ForegroundColor Green
                                        Write-Host "✅ 3. Token validated" -ForegroundColor Green
                                        Write-Host "✅ 4. Password changed successfully" -ForegroundColor Green
                                        Write-Host "✅ 5. Login with new password works" -ForegroundColor Green
                                        Write-Host "✅ 6. Password restored" -ForegroundColor Green
                                        Write-Host ""
                                        Write-Host "📧 Check MailHog UI: http://localhost:8025" -ForegroundColor Cyan
                                        Write-Host "🌐 Test in Browser: http://localhost:5173/forgot-password" -ForegroundColor Cyan
                                    }
                                }
                                
                            } catch {
                                Write-Host "   ❌ Login with new password failed: $($_.Exception.Message)" -ForegroundColor Red
                            }
                            
                        } catch {
                            Write-Host "   ❌ Password reset failed: $($_.Exception.Message)" -ForegroundColor Red
                        }
                        
                    } else {
                        Write-Host "   ❌ Token is invalid" -ForegroundColor Red
                        Write-Host "   Message: $($validateResponse.message)" -ForegroundColor Red
                    }
                    
                } catch {
                    Write-Host "   ❌ Token validation failed: $($_.Exception.Message)" -ForegroundColor Red
                }
                
            } else {
                Write-Host "   ⚠️  Could not extract token from email" -ForegroundColor Yellow
                Write-Host "   Email body:" -ForegroundColor Gray
                Write-Host $emailBody -ForegroundColor Gray
            }
        } else {
            Write-Host "   ⚠️  No emails in MailHog yet" -ForegroundColor Yellow
            Write-Host "   Email may still be sending or check MailHog UI: http://localhost:8025" -ForegroundColor Cyan
        }
        
    } catch {
        Write-Host "   ❌ Could not connect to MailHog: $($_.Exception.Message)" -ForegroundColor Red
    }
    
} catch {
    Write-Host "   ❌ Password reset request failed: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""

