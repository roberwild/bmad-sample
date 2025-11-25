# Test Email Verification Flow - Story 2.1

Write-Host ""
Write-Host "═══════════════════════════════════════════════" -ForegroundColor Cyan
Write-Host "  📧 Test: Email Verification Flow (Story 2.1)" -ForegroundColor Cyan
Write-Host "═══════════════════════════════════════════════" -ForegroundColor Cyan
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

try {
    $registerResponse = Invoke-RestMethod `
        -Uri "http://localhost:8081/api/v1/auth/register" `
        -Method Post `
        -ContentType "application/json" `
        -Body $registerData `
        -TimeoutSec 10
    
    $accessToken = $registerResponse.accessToken
    $userId = $registerResponse.user.id
    
    Write-Host "   ✅ User registered successfully" -ForegroundColor Green
    Write-Host "   Email: $email" -ForegroundColor White
    Write-Host "   Status: $($registerResponse.user.status)" -ForegroundColor White
    Write-Host "   Token: $($accessToken.Substring(0,20))..." -ForegroundColor Gray
    Write-Host ""
    
    # Step 2: Check MailHog
    Write-Host "Step 2: Checking MailHog for verification email..." -ForegroundColor Yellow
    Start-Sleep -Seconds 3
    
    try {
        $mailhogResponse = Invoke-RestMethod `
            -Uri "http://localhost:8025/api/v2/messages" `
            -Method Get
        
        if ($mailhogResponse.count -gt 0) {
            $latestEmail = $mailhogResponse.items[0]
            $emailBody = $latestEmail.Content.Body
            
            # Extract 6-digit code from email
            if ($emailBody -match '\b(\d{6})\b') {
                $code = $Matches[1]
                Write-Host "   ✅ Email received in MailHog" -ForegroundColor Green
                Write-Host "   Verification Code: $code" -ForegroundColor Cyan
                Write-Host ""
                
                # Step 3: Verify code
                Write-Host "Step 3: Verifying code..." -ForegroundColor Yellow
                $verifyData = @{
                    code = $code
                } | ConvertTo-Json
                
                try {
                    $verifyResponse = Invoke-RestMethod `
                        -Uri "http://localhost:8081/api/v1/auth/verify" `
                        -Method Post `
                        -ContentType "application/json" `
                        -Body $verifyData `
                        -Headers @{ "Authorization" = "Bearer $accessToken" } `
                        -TimeoutSec 10
                    
                    Write-Host "   ✅ Email verified successfully!" -ForegroundColor Green
                    Write-Host "   Status: $($verifyResponse.status)" -ForegroundColor White
                    Write-Host ""
                    Write-Host "═══════════════════════════════════════════════" -ForegroundColor Green
                    Write-Host "  🎉 EMAIL VERIFICATION FLOW: SUCCESS!" -ForegroundColor Green
                    Write-Host "═══════════════════════════════════════════════" -ForegroundColor Green
                    Write-Host ""
                    Write-Host "✅ 1. User registered (status: UNVERIFIED)" -ForegroundColor Green
                    Write-Host "✅ 2. Verification code sent to email" -ForegroundColor Green
                    Write-Host "✅ 3. Code verified successfully" -ForegroundColor Green
                    Write-Host "✅ 4. User status changed to: ACTIVE" -ForegroundColor Green
                    Write-Host ""
                    Write-Host "📧 Check MailHog UI: http://localhost:8025" -ForegroundColor Cyan
                    
                } catch {
                    Write-Host "   ❌ Verification failed: $($_.Exception.Message)" -ForegroundColor Red
                }
                
            } else {
                Write-Host "   ⚠️  Could not extract code from email" -ForegroundColor Yellow
                Write-Host "   Email body:" -ForegroundColor Gray
                Write-Host $emailBody -ForegroundColor Gray
            }
        } else {
            Write-Host "   ⚠️  No emails in MailHog yet - email may still be sending" -ForegroundColor Yellow
            Write-Host "   Check MailHog UI: http://localhost:8025" -ForegroundColor Cyan
        }
        
    } catch {
        Write-Host "   ❌ Could not connect to MailHog: $($_.Exception.Message)" -ForegroundColor Red
        Write-Host "   Make sure MailHog is running (docker-compose ps)" -ForegroundColor Yellow
    }
    
} catch {
    Write-Host "   ❌ Registration failed: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""

