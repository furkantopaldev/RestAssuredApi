# API Test Otomasyonu (6. Hafta)

Automation Exercise ve Restful Booker API'leri icin Java ile yazdigim test otomasyonu. 4. haftada Postman'de hazirladigim test case'leri koda tasidim; testler Postman olmadan, tek komutla calisir ve Allure ile raporlanir.

Hazirlayan: Furkan Topal (Testinium stajyer)

| | |
|---|---|
| Dil / derleme | Java 17, Maven |
| Test | TestNG 7.10.2, RestAssured 5.5.0 (+ JSON Schema dogrulama) |
| Rapor | Allure 2.29 |
| CI | GitHub Actions (`.github/workflows/api-testleri.yml`) |
| Test sayisi | 38: 25 senaryo + 2 E2E + 11 parametrik kombinasyon |

## Icindekiler

1. [Kurulum](#1-kurulum)
2. [Testleri calistirma](#2-testleri-calistirma)
3. [Raporlama](#3-raporlama)
4. [Klasor yapisi](#4-klasor-yapisi)
5. [Kapsam](#5-kapsam)
6. [Bilinen durum: neden kirmizi?](#6-bilinen-durum-neden-kirmizi)
7. [CI (GitHub Actions)](#7-ci-github-actions)
8. [Guvenlik](#8-guvenlik)
9. [Sik karsilasilan sorunlar](#9-sik-karsilasilan-sorunlar)
10. [Diger belgeler](#10-diger-belgeler)

## 1. Kurulum

### Gerekenler

- **JDK 17** (`java -version` ile kontrol). Ben 17.0.12 ile calistirdim.
- **Maven 3.6.3 veya ustu** (`mvn -version`). Proje surefire 3.2.5 kullaniyor; bu surum en az Maven 3.6.3 istiyor.
- **Git**.
- Internet erisimi: testler gercek servislere istek atar; Maven ilk calistirmada bagimliliklari indirir.

Allure'u ayrica kurmaniz gerekmez; Maven eklentisi ilk rapor komutunda kendisi indirir.

### Adimlar

```powershell
git clone https://github.com/furkantopaldev/RestAssuredApi.git
cd RestAssuredApi
```

Restful Booker testleri token almak icin kullanici adi ve sifre ister. Bunlar hicbir dosyada tutulmaz; ortam degiskeni olarak verilir.

Windows PowerShell:

```powershell
$env:RB_USERNAME = "<kullanici-adi>"
$env:RB_PASSWORD = "<sifre>"
```

Linux / macOS:

```bash
export RB_USERNAME="<kullanici-adi>"
export RB_PASSWORD="<sifre>"
```

Degerler Restful Booker'in kendi dokumaninda herkese acik demo bilgisi olarak verilir: https://restful-booker.herokuapp.com/apidoc/index.html (CreateToken).

Not: Ortam degiskenleri yalnizca o terminal penceresinde gecerlidir. Yeni pencere actiginizda tekrar tanimlayin. Tanimli degilse RB testleri "Ortam degiskeni tanimli degil: RB_USERNAME" mesajiyla fail olur.

Kurulumu dogrulamak icin:

```powershell
mvn clean test
```

Beklenen sonuc: `Tests run: 38, Failures: 2`. Iki fail bilinen servis hatalaridir (bkz. [Bolum 6](#6-bilinen-durum-neden-kirmizi)). Automation Exercise o sirada yogunsa ek fail'ler gorulebilir (HTTP 503).

## 2. Testleri calistirma

PowerShell'de `-D` ile baslayan parametreleri tirnak icinde yazin (`"-Dgroups=e2e"`); aksi halde PowerShell noktadan sonrasini ayri bir arguman sayabilir.

| Amac | Komut | Beklenen |
|---|---|---|
| Tum testler | `mvn clean test` | 38 test |
| Yalnizca pozitif | `mvn clean test "-Dgroups=positive"` | 17 |
| Yalnizca negatif | `mvn clean test "-Dgroups=negative"` | 19 |
| Yalnizca E2E | `mvn clean test "-Dgroups=e2e"` | 2 |
| Yalnizca Automation Exercise | `mvn clean test "-Dgroups=ae"` | 24 |
| Yalnizca Restful Booker | `mvn clean test "-Dgroups=rb"` | 14 |
| Yalnizca parametrik | `mvn clean test "-Dgroups=parametric"` | 11 |
| Profil secimi | `mvn clean test "-Denv=staging"` | 38 (varsayilan profil `test`) |
| Tek sinif | `mvn clean test "-Dtest=AeE2ETesti"` | 1 |
| Tek metot | `mvn clean test "-Dtest=RbRezervasyonTestleri#rbP07_rezervasyonTokenIleGuncellenir"` | 1 |
| Karisik sira (bagimsizlik kontrolu) | `mvn clean test "-Dsira=karisik"` | 38; sira ve tohum konsola yazilir |
| Ayni karisik sirayi tekrar | `mvn clean test "-Dsira=karisik" "-Dtohum=1796717314800"` | ayni sira |
| 3 tekrar kosusu + kanit | `powershell -ExecutionPolicy Bypass -File kosu-tekrar.ps1 -Uygulama ae` (veya `rb`) | `documentation/kosu-raporlari/` |

Parametrelerin anlami:

- `clean`: onceki derleme ve sonuclari (`target/`) siler; degistirdiginiz dosyalar bastan derlenir.
- `-Dgroups`: TestNG gruplari. Her testin gruplari: uygulama (`ae`, `rb`), tur (`positive`, `negative`, `e2e`), parametrik testlerde ayrica `parametric`.
- `-Denv`: `src/test/resources/config/<env>.properties` dosyasini secer. Iki profil var: `test` (zaman asimi 10 sn) ve `staging` (20 sn). Olmayan bir profil verilirse kosu hata verir.
- `-Dtest`: yalnizca verilen sinif/metodu kosar. Bu durumda `testng.xml` kullanilmaz (karisik sira dinleyicisi devre disi kalir).
- `-Dsira=karisik`: testleri rastgele sirada calistirir. Testler birbirine bagimli olsaydi bu kosuda fail olurlardi.

## 3. Raporlama

Allure raporu icin once testleri calistirin, sonra raporu acin:

```powershell
mvn clean test "-Dmaven.test.failure.ignore=true"
mvn allure:serve
```

- `-Dmaven.test.failure.ignore=true`: bilinen defect'ler yuzunden Maven "BUILD FAILURE" verip durmasin, rapor adimina gecilebilsin diye. Test sonuclarini degistirmez; fail'ler raporda gorunur. CI'da bu ayar kullanilmaz.
- `mvn allure:serve`: raporu uretir ve tarayicida acar. Kapatmak icin terminalde Ctrl+C.
- Raporu dosya olarak uretmek icin: `mvn allure:report` (cikti: `target/site/allure-maven-plugin/`).

Raporda gorulenler:

- Test adlari senaryo ID'siyle (`AE-P01: ...`, `RB-N10: ...`); parametrik kombinasyonlar kendi adlariyla (`DD-01 [bos e-posta]: verifyLogin`).
- Her istek ve yanit ek olarak; token ve sifreler `****` ile maskeli.
- E2E testlerinde her adim ayri (`01: POST /auth ...`, `02: POST /booking ...`).
- **Categories** sayfasinda "Gercek defect (BUG-001 / BUG-002)" kategorisi.

Konsolda da her istek `[HTTP] METOT URL -> durum kodu (sure)` seklinde, temizlik adimlari `[TEMIZLIK] ...` seklinde yazilir.

## 4. Klasor yapisi

```
.github/workflows/api-testleri.yml   CI tanimi
pom.xml                              bagimliliklar, surumler, test calistirma ayarlari
kosu-tekrar.ps1                      3 tekrar kosusu ve kanitlarini saklama
documentation/                       belgeler, tekrar kosusu raporlari, kanitlar, defect raporlari
src/test/resources/
  testng.xml                         suite tanimi
  config/test.properties             profil: test
  config/staging.properties          profil: staging
  schemas/                           JSON Schema dosyalari (3)
  data/                              parametrik test verileri (dd-login.csv, dd-search.json)
  allure/categories.json             Allure "Gercek defect" kategorisi
src/test/java/com/furkantopal/api/
  config/                            yapilandirma ve profil okuma
  client/                            ortak HTTP istemcisi, maskeli loglama
  endpoints/                         endpoint islemleri (istegi kurar, dogrulama yapmaz)
  support/                           ortak dogrulamalar, test verisi, temizlik, veri okuyucu
  tests/ae/                          Automation Exercise testleri
  tests/rb/                          Restful Booker testleri
```

Katmanlarin ayrintisi ve tasarim kararlari: `documentation/mimari.md`.

## 5. Kapsam

| Uygulama | Pozitif | Negatif | E2E | Parametrik | Toplam |
|---|---|---|---|---|---|
| Automation Exercise | 6 | 6 | 1 | 11 (DD-01: 6, DD-02: 5) | 24 |
| Restful Booker | 6 | 7 | 1 | - | 14 |

- JSON Schema: `ae-urun-listesi.json` (AE-P01, AE-P03), `rb-rezervasyon-idleri.json` (RB-P03), `rb-rezervasyon.json` (RB-P06).
- E2E: AE kullanici yasam dongusu (7 adim), RB rezervasyon yasam dongusu (8 adim: token, olustur, getir, PUT, PATCH, kalicilik, sil, silindigini dogrula).
- Her test kendi verisini olusturur ve kendi temizler; temizlik test fail olsa da calisir. Testler birbirine veri aktarmaz; karisik sirada ve tek basina calistirildiginda da gecer.
- Postman test case'leriyle eslesme: `documentation/izlenebilirlik.md`.

## 6. Bilinen durum: neden kirmizi?

Iki test her kosuda fail olur. Bunlar test hatasi degil, Restful Booker'in gercek hatalaridir:

| Test | Defect | Ozet |
|---|---|---|
| RB-N09 | [BUG-002](documentation/defectler/BUG-002.md) | `firstname` eksik istek 400 yerine 500 donuyor |
| RB-N10 | [BUG-001](documentation/defectler/BUG-001.md) | `totalprice: "abc"` kabul ediliyor, kayit olusuyor, fiyat `null` kaydediliyor |

Bu yuzden `mvn clean test` "BUILD FAILURE" ile biter ve GitHub'daki CI kontrolu kirmizi (X) gorunur. Bu bilincli bir karar: testleri yesil gostermek icin bu iki testi cikarmak ya da beklentilerini degistirmek, servisin gercek durumunu gizlemek olur. Servis duzeltildiginde testler kendiliginden gecer.

Ayrica Automation Exercise zaman zaman HTTP 503 ("This website is under heavy load") veya 520 donuyor. Bu durumda AE testlerinden bazilari o kosuda fail olur; hata mesajinda "olasi servis kesintisi" yazar. Bunlar servis kesintisidir, bir sonraki kosuda gecerler. Siniflandirma: `documentation/kosu-karsilastirmasi.md`.

## 7. CI (GitHub Actions)

`.github/workflows/api-testleri.yml` her push, pull request ve elle baslatmada (Actions -> API Testleri -> Run workflow) calisir:

1. Java 17 kurulur (Maven bagimliliklari onbelleklenir).
2. `mvn -B clean test` calisir. Bir test fail olursa adim hata verir ve pipeline kirmizi olur.
3. Test fail olsa da Allure raporu uretilir ve `test-raporlari-<no>` adiyla artifact olarak 30 gun saklanir (Actions -> ilgili calisma -> Summary -> Artifacts).

Gerekli ayar: repo **Settings -> Secrets and variables -> Actions** altinda `RB_USERNAME` ve `RB_PASSWORD` secret'lari.

Kanit (ilk CI calismasi, 8 Aralik 2026):

| | |
|---|---|
| Pipeline kirmizi | ![CI kirmizi](documentation/kanitlar/ci-kirmizi-check.png) |
| Test sonucu: 38 test, 4 fail (BUG-001, BUG-002 ve iki AE 503), exit code 1 | ![CI test sonucu](documentation/kanitlar/ci-test-sonucu.png) |
| Test fail olsa da rapor uretildi ve saklandi | ![CI rapor adimlari](documentation/kanitlar/ci-rapor-adimlari.png) |

## 8. Guvenlik

- Kullanici adi, sifre ve token hicbir dosyada yok; ortam degiskeninden (yerelde) veya GitHub Secrets'tan (CI'da) okunur.
- Tum istek ve yanitlar loglanmadan once maskelenir: `password` ve `token` alanlari (JSON ve form govdesinde), `Authorization` ve `Cookie` header'lari `****` olur. Konsol ve Allure ayni maskeli metni gosterir.
- `.gitignore`: `target/`, `.env`, `*.local.properties`, Allure'un indirdigi `.allure/` klasoru.
- Restful Booker'da yalnizca testin kendi olusturdugu kayitlar degistirilir ve silinir; ID baska bir kaynaktan secilmez.
- Test e-postalari `@example.com` (test icin ayrilmis alan adi); gercek kisiye e-posta gitmez.

## 9. Sik karsilasilan sorunlar

| Belirti | Sebep / cozum |
|---|---|
| `Ortam degiskeni tanimli degil: RB_USERNAME` | Ortam degiskenlerini bu pencerede tanimlayin (Bolum 1). |
| RB-P02 "Yanitta token alani yok" | Degiskenler tanimli ama degeri yanlis. Restful Booker yanlis bilgide de HTTP 200 doner, yalnizca token vermez. |
| AE testlerinde HTTP 503 / 520, "olasi servis kesintisi" | Automation Exercise o an yogun. Birkac dakika sonra tekrar calistirin. |
| `-Denv=...` ile "Cannot instantiate class" | Profil adi yanlis. Gercek mesaj `target/surefire-reports` altindaki dump dosyasinda: "Yapilandirma dosyasi bulunamadi". |
| PowerShell'de `-D` parametresi algilanmiyor | Parametreyi tirnak icinde yazin: `"-Dgroups=e2e"`. |
| `powershell ... kosu-tekrar.ps1` engellendi | Komutu `-ExecutionPolicy Bypass` ile calistirin (yalnizca o calistirma icin gecerli). |

Not: Testler Ingilizce yerel ayarla calisir (`pom.xml`, `-Duser.language=en`). Sebep: RestAssured 5.5.0, Turkce yerel ayarda POST disindaki isteklerde 400 ve ustu kodlu yanitlari dondurmek yerine hata firlatiyor (RestAssured 6.1.0'da duzeltildi). Bu ayar sayesinde testler her makinede ayni davranir.

## 10. Diger belgeler

| Belge | Icerik |
|---|---|
| `documentation/teknoloji-karsilastirmasi.md` | Uc yaklasimin karsilastirmasi ve secim gerekcesi |
| `documentation/mimari.md` | Katmanlar, istek akisi, tasarim kararlari |
| `documentation/izlenebilirlik.md` | Postman test case ID -> otomasyon testi, son durum |
| `documentation/kosu-karsilastirmasi.md` | 3'er tekrar kosusu, karsilastirma, hata siniflandirmasi |
| `documentation/kosu-raporlari/` | Her tekrar kosusunun ozeti, konsol logu ve Allure raporu |
| `documentation/kontrollu-fail.md` | Kontrollu FAIL ornegi |
| `documentation/defectler/` | BUG-001, BUG-002 |
