# Generation des cles RSA pour la signature JWT (PowerShell - Windows)
# Prerequis : OpenSSL installe (inclus dans Git for Windows / WSL)
# Executer UNE SEULE FOIS, puis stocker les cles de maniere securisee

$keysDir = "keys"

# Ajoute OpenSSL de Git for Windows au PATH si necessaire
$gitOpenSsl = "C:\Program Files\Git\usr\bin"
if ((Test-Path "$gitOpenSsl\openssl.exe") -and ($env:Path -notlike "*$gitOpenSsl*")) {
    $env:Path += ";$gitOpenSsl"
}

# Cree le dossier keys/ a la racine du projet (ignore par .gitignore)
New-Item -ItemType Directory -Force -Path $keysDir | Out-Null

Write-Host "Generation de la paire de cles RSA 2048 bits..." -ForegroundColor Cyan

# Genere la cle privee en format PKCS#8 (requis par JJWT)
openssl genpkey -algorithm RSA -out "$keysDir/private.pem" -pkeyopt rsa_keygen_bits:2048

if ($LASTEXITCODE -ne 0) {
    Write-Host "Erreur : OpenSSL n est pas disponible. Installez Git for Windows (inclut OpenSSL)" -ForegroundColor Red
    exit 1
}

# Extrait la cle publique X.509
openssl rsa -pubout -in "$keysDir/private.pem" -out "$keysDir/public.pem"

Write-Host ""
Write-Host "Cles generees avec succes !" -ForegroundColor Green
Write-Host "   Cle privee  : $keysDir/private.pem" -ForegroundColor Yellow
Write-Host "   Cle publique: $keysDir/public.pem" -ForegroundColor Yellow
Write-Host ""
Write-Host "IMPORTANT :" -ForegroundColor Red
Write-Host "   - Le dossier keys/ est dans .gitignore - ne sera JAMAIS commite" -ForegroundColor Red
Write-Host "   - En production : montez ces fichiers via un Docker volume ou un secret manager" -ForegroundColor Red
Write-Host "   - Ne partagez JAMAIS private.pem" -ForegroundColor Red
