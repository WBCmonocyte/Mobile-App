@echo off
setlocal
where ngrok.exe >nul 2>&1 || (
    echo Install ngrok and configure your own authtoken first.
    exit /b 1
)
echo SePay Sandbox IPN URL: append /api/payments/sepay/ipn to the HTTPS forwarding URL.
echo Only IPN and payment return routes are forwarded.
ngrok.exe http http://127.0.0.1:8080 --traffic-policy-file "%~dp0docs\sepay-ngrok.yml" --inspect=false
exit /b %errorlevel%
