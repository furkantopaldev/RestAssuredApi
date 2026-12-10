# Teknoloji Karsilastirmasi ve Secim Gerekcesi

Hazirlayan: Furkan Topal
Tarih: 7 Aralik 2026

Bu belgede 4. haftada Postman ile hazirladigim API testlerini kod tabanli bir otomasyon altyapisina donusturmek icin uc yaklasimi karsilastiriyorum ve secimimin gerekcesini yaziyorum.

## 1. Degerlendirilen yaklasimlar

| Yaklasim | Bilesenler |
|---|---|
| A | Java + RestAssured + TestNG + Allure + Maven |
| B | TypeScript + Playwright Test (APIRequestContext) + npm |
| C | Python + Requests + Pytest + pip |

## 2. Karsilastirma

| Kriter | A: Java + RestAssured | B: TypeScript + Playwright API | C: Python + Requests/Pytest |
|---|---|---|---|
| Programlama dili | Statik tipli; hatalarin bir kismi derleme aninda yakalanir. Daha fazla kod yazilir. | Statik tipli (TypeScript); JSON ile dogal calisir. | Dinamik tipli; kisa ve okunakli kod. Tip hatalari calisma aninda cikar. |
| Bagimlilik yonetimi | Maven (`pom.xml`): surumler sabitlenir, temiz ortamda `mvn test` ile kurulup calisir. | npm (`package.json` + lock dosyasi). | pip (`requirements.txt`) veya Poetry; sanal ortam yonetimi gerekir. |
| HTTP ve assertion | RestAssured'in `given / when / then` yapisi API testine ozel; Hamcrest eslestiricileri, JSON yolu ile alan okuma, JSON Schema dogrulama modulu hazir. | `request.get/post` + `expect`; API testine uygun, schema icin ek kutuphane gerekir. | Requests genel amacli bir HTTP kutuphanesi; assertion'lar Python `assert` ile, schema icin ek kutuphane gerekir. |
| Parametrik test | TestNG `@DataProvider`; her kombinasyon raporda ayri satir olarak gorunur. | `for` dongusuyle test uretme veya parametrize kaliplari. | `@pytest.mark.parametrize`; cok guclu ve kisa. |
| Gruplama / tag | TestNG `groups` (positive, negative, e2e) ve `testng.xml`; Maven'dan `-Dgroups=` ile secilebilir. | `@tag` ve `--grep`. | `@pytest.mark` ve `-m`. |
| Kurulum / teardown | `@BeforeMethod`, `@AfterMethod(alwaysRun = true)`, `try/finally`; test fail olsa da temizlik calisir. | `beforeEach/afterEach`, fixture'lar. | Fixture'lar (`yield` sonrasi temizlik); cok guclu. |
| Raporlama | Allure (allure-testng): request/response detaylari (kendi maskeli log filtremizle), adimlar, gruplar. | Yerlesik HTML raporu; Allure eklentisi de var. | pytest-html veya Allure eklentisi. |
| CI | Maven komutu GitHub Actions'ta dogrudan calisir; Java kurulumu tek adim. | Node kurulumu tek adim. | Python kurulumu tek adim. |
| Bakim kolayligi | Katmanli yapi (client, endpoint, test) Java'nin sinif yapisina dogal oturur; IDE destegi guclu. | Iyi; kucuk ve orta projelerde hizli. | Iyi; buyuk projelerde tip eksikligi bakimi zorlastirabilir. |
| Benim deneyimim | 3. haftada Java 17, Maven, TestNG ve Allure kullandim. | Yok. | Sinirli. |

## 3. Secim: A - Java + RestAssured + TestNG + Allure + Maven

Gerekceler:

1. **Ogrenme yukunu dogru yere harcamak:** Java, Maven, TestNG ve Allure'u 3. haftada kullandim. Bu hafta zamanimi yeni bir dil ve arac zinciri ogrenmeye degil, API otomasyonunun kendisine (HTTP client katmani, kimlik dogrulama, test izolasyonu, cleanup) ayirabilirim.
2. **API testine ozel araclar:** RestAssured'in `given / when / then` yapisi ve hazir JSON Schema dogrulama modulu, 4. haftadaki Postman testlerini birebir karsilayabiliyor.
3. **Odevin istedigi ozellikler hazir:** Parametrik test (`@DataProvider`), gruplama (`groups`), fail olsa da calisan temizlik (`@AfterMethod(alwaysRun = true)`, `try/finally`) ve Allure raporu TestNG ile dogrudan destekleniyor.
4. **Tekrarlanabilir kurulum:** Tum bagimliliklar surumleriyle `pom.xml`'de; proje baska bir bilgisayarda `mvn test` ile kurulup calisabiliyor.

Bilerek kabul ettigim dezavantajlar:

- Java, Python'a gore daha fazla kod gerektiriyor (sinif, tip tanimlari).
- RestAssured'in akici yazimi ilk bakista ogrenme gerektiriyor; hata mesajlarini okumayi ogrenmem gerekecek.

## 4. Kullanilacak bilesenler

| Bilesen | Gorevi |
|---|---|
| Java 17 | Programlama dili |
| Maven | Bagimlilik yonetimi ve calistirma (`mvn test`) |
| RestAssured | HTTP istekleri ve yanit dogrulamalari |
| RestAssured json-schema-validator | JSON Schema dogrulamasi |
| TestNG | Test yasam dongusu, gruplar, DataProvider |
| Jackson | JSON nesne donusumleri |
| Allure (allure-testng + allure-maven eklentisi) | HTML raporu; request/response ekleri `MaskeliLogFilter` ile eklenir |
| GitHub Actions | CI |

## 5. Sonra degisenler

Gun 1'de planladigim yigindan uygulama sirasinda su noktalarda ayrildim:

| Ne zaman | Degisiklik | Neden |
|---|---|---|
| Gun 2 | `allure-rest-assured` cikarildi; istek/yanit ekleri kendi `MaskeliLogFilter` sinifimla ekleniyor | Hazir filtre kendi formatinda logluyor; token ve sifre maskelemesini kontrol edemiyordum. Kendi filtremle konsol ve rapor ayni maskeli metni gosteriyor. |
| Gun 3 | Testler Ingilizce yerel ayarla calisiyor (`pom.xml`, `-Duser.language=en -Duser.country=US`) | RestAssured 5.5.0, Turkce yerel ayarda POST disindaki isteklerde 400 ve ustu kodlu yanitlari dondurmek yerine hata firlatiyor (RestAssured 6.1.0'da duzeltildi). 6.x'e gecmek yerine ayari sabitledim; 6.x'te uyumsuz degisiklikler var. |
| Gun 5 | Rapor icin `allure-maven` eklentisi eklendi (`mvn allure:serve`, `mvn allure:report`) | Allure komut satiri aracini ayrica kurmaya gerek kalmasin; CI'da da ayni komut calissin. |

Surumler `pom.xml`'de sabit: RestAssured 5.5.0, TestNG 7.10.2, Allure 2.29.0, Jackson 2.17.2, AspectJ 1.9.22.1.
