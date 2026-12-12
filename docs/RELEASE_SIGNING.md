# API Vault Release Signing Guide

All official API Vault releases (`v1.0.4+`) must be signed with the authoritative release keystore (`C:\Users\vjxku\api-vault-release.jks`) so updates install cleanly over existing installations without data loss.

## Expected Release Certificate

- **Signer DN:** `CN=Vishal Kulhari, OU=Vjxkulhari, O=Vjxkulhari, L=Jhunjhunu, ST=Rajasthan, C=In`
- **SHA-256:** `60a9afacd3a882ac02d8a114479b7bde65e6ff0aaf7ae55064d66ebe53ff6ddb`
- **SHA-1:** `f8a497aed92c651fbb6d8b67bc815615dc747b4b`

## Manual PowerShell Signing Procedure (Windows PowerShell 5.1)

1. Open PowerShell in `C:\Users\vjxku\Documents\api-key-vault`.
2. Run the build & verification script (prompts securely via `Read-Host -AsSecureString`; never hardcode passwords):

```powershell
$ErrorActionPreference = "Stop"
$KeystorePath = "C:\Users\vjxku\api-vault-release.jks"
$VersionName = "1.0.6"   # Update for each release
$VersionCode = "10006"   # Must be > previous versionCode

function ConvertFrom-SecureStringPlain([Security.SecureString]$Secure) {
    $bstr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($Secure)
    try { return [Runtime.InteropServices.Marshal]::PtrToStringBSTR($bstr) }
    finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($bstr) }
}

$storePass = ConvertFrom-SecureStringPlain (Read-Host "Enter keystore password" -AsSecureString)
$keyPass = ConvertFrom-SecureStringPlain (Read-Host "Enter key password (Enter if same)" -AsSecureString)
if ([string]::IsNullOrEmpty($keyPass)) { $keyPass = $storePass }

try {
    $aliasLine = keytool -list -keystore $KeystorePath -storepass $storePass |
        Select-String -Pattern "PrivateKeyEntry" | Select-Object -First 1
    $KeyAlias = ($aliasLine.ToString().Split(",")[0]).Trim()

    .\gradlew.bat assembleRelease --no-daemon `
        "-PappVersionCode=$VersionCode" `
        "-PappVersionName=$VersionName" `
        "-Pandroid.injected.signing.store.file=$KeystorePath" `
        "-Pandroid.injected.signing.store.password=$storePass" `
        "-Pandroid.injected.signing.key.alias=$KeyAlias" `
        "-Pandroid.injected.signing.key.password=$keyPass"

    $BuildTools = (Get-ChildItem "$env:LOCALAPPDATA\Android\Sdk\build-tools" | Sort-Object Name | Select-Object -Last 1).FullName
    $Apk = "app\build\outputs\apk\release\app-release.apk"
    & "$BuildTools\apksigner.bat" verify --verbose --print-certs $Apk
} finally {
    $storePass = $null; $keyPass = $null; [GC]::Collect()
}
```
