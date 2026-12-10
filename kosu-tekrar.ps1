# Tekrar kosusu: bir uygulamanin testlerini 3 kez calistirir ve her kosunun kanitini saklar.
#
# Kullanim (proje kokunde, PowerShell):
#   powershell -ExecutionPolicy Bypass -File kosu-tekrar.ps1 -Uygulama ae
#   powershell -ExecutionPolicy Bypass -File kosu-tekrar.ps1 -Uygulama rb
#
# On kosul: RB testleri icin RB_USERNAME ve RB_PASSWORD ortam degiskenleri ayni pencerede tanimli olmali.
#
# Her kosu icin documentation/kosu-raporlari/<uygulama>-<n>/ altina:
#   konsol.log           maven konsol ciktisi (token ve sifreler MaskeliLogFilter ile maskeli)
#   ozet.txt             "Tests run" satiri ve fail listesi
#   allure-report/       o kosunun Allure HTML raporu
#   testng-results.xml   TestNG'nin ham sonuc dosyasi

param(
    [Parameter(Mandatory = $true)]
    [ValidateSet("ae", "rb")]
    [string]$Uygulama,

    [int]$Tekrar = 3
)

# Continue: Windows PowerShell 5.1, maven'in stderr satirlarini hata kaydina cevirir; Stop olsaydi script dururdu.
$ErrorActionPreference = "Continue"
$hedefKok = "documentation/kosu-raporlari"

for ($i = 1; $i -le $Tekrar; $i++) {
    $hedef = Join-Path $hedefKok "$Uygulama-$i"
    if (Test-Path $hedef) { Remove-Item $hedef -Recurse -Force }
    New-Item -ItemType Directory -Path $hedef | Out-Null

    $baslangic = Get-Date
    Write-Host "=== $Uygulama kosu $i / $Tekrar basladi: $baslangic ==="

    # failure.ignore: bilinen defect'ler (BUG-001, BUG-002) yuzunden build durmasin, rapor uretilebilsin.
    # Test sonuclari degismez; fail'ler ozet.txt ve raporda gorunur.
    $cikti = & mvn clean test "-Dgroups=$Uygulama" "-Dmaven.test.failure.ignore=true" 2>&1 | ForEach-Object { "$_" }
    $cikti | Out-File -FilePath (Join-Path $hedef "konsol.log") -Encoding utf8

    $ozet = @("Uygulama: $Uygulama", "Kosu: $i", "Baslangic: $baslangic", "Bitis: $(Get-Date)", "")
    # Fail listesi ("[ERROR]   ..."), SoftAssert devam satirlari (tab ya da 8 bosluk; stack trace "at ..." haric)
    # ve son toplam satiri ("Tests run: X, Failures: Y, Errors: Z, Skipped: W").
    $ozet += $cikti | Where-Object {
        ($_ -match '^\[ERROR\]   ') -or
        (($_ -match '^(\t|\s{8})\S') -and ($_ -notmatch '^\s+at ')) -or
        ($_ -match 'Tests run: \d+, Failures: \d+, Errors: \d+, Skipped: \d+$')
    }
    $ozet | Out-File -FilePath (Join-Path $hedef "ozet.txt") -Encoding utf8

    Copy-Item "target/surefire-reports/testng-results.xml" $hedef -ErrorAction SilentlyContinue

    & mvn allure:report | Out-Null
    Copy-Item "target/site/allure-maven-plugin" (Join-Path $hedef "allure-report") -Recurse

    Write-Host "--- Ozet ($hedef/ozet.txt) ---"
    Get-Content (Join-Path $hedef "ozet.txt")
    Write-Host ""
}
