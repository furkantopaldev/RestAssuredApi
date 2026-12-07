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
| Raporlama | Allure (allure-testng + allure-rest-assured): request/response detaylari, adimlar, gruplar. | Yerlesik HTML raporu; Allure eklentisi de var. | pytest-html veya Allure eklentisi. |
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
| Allure (allure-testng, allure-rest-assured) | HTML raporu; request/response detaylari |
| GitHub Actions | CI |

## 5. Sonra degisebilecekler

Kutuphane surumleri proje kurulurken `pom.xml`'de sabitlenecek. Kurulum sirasinda bir uyumsuzluk cikarsa surumler guncellenip bu belgeye not edilecek.
