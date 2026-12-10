# Teknik Mimari

Hazirlayan: Furkan Topal
Tarih: 10 Aralik 2026

Bu belgede otomasyon altyapisinin katmanlarini, bir istegin hangi siniflardan gectigini ve bu yapiyi neden boyle kurdugumu kisaca anlatiyorum. Kurulum ve komutlar icin: `README.md`.

## 1. Katmanlar

Her katmanin tek bir sorumlulugu var; ust katman alttakini kullanir, alttaki ustu bilmez.

```mermaid
flowchart TD
    T["Testler<br/>tests/ae, tests/rb"] --> E["Endpoint islemleri<br/>endpoints/"]
    T --> S["Destek<br/>support/: dogrulamalar, test verisi, temizlik, sema, veri okuyucu"]
    E --> C["HTTP istemcisi<br/>client/: ortak istek ayari, maskeli log"]
    E --> Y["Yetki<br/>endpoints/Yetki: Cookie token, Basic, yetkisiz"]
    C --> K["Yapilandirma<br/>config/Config: profil, URL, zaman asimi, gizli bilgi"]
    C --> A[("Automation Exercise<br/>Restful Booker")]
    K --> P["config/test.properties<br/>config/staging.properties<br/>ortam degiskenleri"]
```

| Katman | Siniflar | Sorumluluk | Yapmadigi |
|---|---|---|---|
| Yapilandirma | `config/Config` | Profili secer (`-Denv`), URL ve zaman asimini dosyadan, kullanici adi ve sifreyi ortam degiskeninden okur. Eksik ayarda acik hata verir. | Varsayilan degerle devam etmez. |
| HTTP istemcisi | `client/ApiIstemcisi`, `MaskeliLogFilter`, `Maskeleme` | Ortak istek ayari (base URL, zaman asimi) ve her istek/yanitin maskeli loglanmasi (konsol + Allure). | Endpoint bilmez. |
| Endpoint islemleri | `endpoints/AutomationExerciseApi`, `RestfulBookerApi`, `Yetki` | Her endpoint icin istegi kurar, `Response` dondurur. AE'de form-data, RB'de JSON. | Dogrulama yapmaz. |
| Destek | `support/*` | Ortak dogrulamalar, JSON okuma, sema dogrulama, test verisi uretimi, temizlik, veri dosyasi okuma, karisik sira. | Test senaryosu icermez. |
| Testler | `tests/ae/*`, `tests/rb/*` | Senaryo: on kosul, istek, dogrulama, temizlige kayit. | HTTP ayrintisi ve log icermez. |

Neden endpoint katmaninda dogrulama yok: Ayni endpoint pozitif ve negatif testlerde farkli sonuclar bekliyor. Ornegin `RestfulBookerApi.rezervasyonGuncelle` RB-P07'de 200, RB-N03 ve RB-N04'te 403 bekliyor. Dogrulama endpoint'te olsaydi negatif test yazilamazdi.

## 2. Bir istegin yolu

Ornek: RB-P07 (rezervasyonu token ile guncelleme).

```mermaid
sequenceDiagram
    participant T as rbP07 (test)
    participant R as RbRezervasyon
    participant API as RestfulBookerApi
    participant F as MaskeliLogFilter
    participant S as restful-booker
    participant TM as Temizlik

    T->>R: olusturVeTemizligeEkle()
    R->>API: rezervasyonOlustur(dinamik veri)
    API->>F: POST /booking
    F->>S: istek (log: maskeli)
    S-->>F: 200 + bookingid
    R->>TM: "sil: <id>" ekle
    T->>API: rezervasyonGuncelle(id, yeni veri, Yetki.token)
    API->>F: PUT /booking/{id} + Cookie: token=****
    F->>S: istek
    S-->>T: 200 + guncel kayit
    T->>T: assertEquals(donen, yeni veri)
    Note over T,TM: @AfterMethod(alwaysRun = true)
    TM->>API: rezervasyonSil(id) -> 201
```

## 3. Temel tasarim kararlari

| Karar | Neden | Alternatif ve sakincasi |
|---|---|---|
| Ayarlar profil dosyasinda, gizli bilgi ortam degiskeninde | URL veya zaman asimi degisince kod degismez; sifre hicbir dosyaya girmez. | Kodda sabit URL: her ortam icin kod degisikligi. Sifre dosyada: repoya sizma riski. |
| Eksik ayar veya veri alani acik hata verir | Eksik bilgi varsayilan degerle gizlenmez; hata nedeni hemen gorulur. | Varsayilan deger: yanlis ortamda sessizce kosan testler. |
| Kendi maskeli log filtrem | Token, sifre, `Authorization` ve `Cookie` loglanmadan once `****` olur; konsol ve rapor ayni metni gosterir. | Hazir Allure filtresi: maskeleme kontrolu bizde degil. |
| AE yanitlari metinden JSON olarak okunur (`YanitOkuyucu`) | AE, JSON govdeyi `text/html` Content-Type ile donduruyor; yogunlukta HTML hata sayfasi donuyor. JSON degilse "olasi servis kesintisi" mesajiyla fail. | RestAssured'in Content-Type'a gore okumasi: anlamsiz parse hatalari. |
| AE'de HTTP kodu ve body'deki `responseCode` ayri dogrulanir | AE hata durumlarinda da HTTP 200 donup sonucu body'de bildiriyor. | Yalnizca HTTP koduna bakmak: AE'nin tum negatif testleri yanlislikla gecer. |
| Her test kendi verisini olusturur ve temizler | Testler birbirine bagimli degil; herhangi bir sirada ve tek basina calisir (karisik sira kosulariyla dogrulandi). | Paylasilan veri: sira degisince fail, paralel kosuda cakisma. |
| Temizlik: liste + `@AfterMethod(alwaysRun = true)` | Kayit olustugu anda temizlige eklenir; test fail olsa da silinir. Temizlik hatasi ayri raporlanir, testin hatasini gizlemez. | Test icinde `try/finally`: her testte tekrar, unutma riski. |
| Yalnizca kendi kaydimizi sileriz | Silinecek ID yalnizca testin kendi isteginin yanitindan alinir. | Listeden ID secmek: baskasinin verisini silme riski. |
| Benzersiz test verisi (zaman damgasi + sayac, `@example.com`) | Her kosuda yeni kayit; ayni milisaniyede de cakisma yok; gercek kisiye e-posta gitmez. | Sabit veri: ikinci kosuda "zaten var" hatasi. |
| Negatif testlerde kesin beklenti | "Hata kodu dondu" yetmez; beklenen kod, mesaj ve kaydin degismedigi dogrulanir. 5xx validasyon hatasi sayilmaz. | Gevsek beklenti: sunucu hatasi da "basarili negatif test" gorunur (BUG-002 boyle bulundu). |
| Testler Ingilizce yerel ayarla calisir | RestAssured 5.5.0'in Turkce yerel ayar hatasi; ayrica her makinede ayni davranis. | Ayarsiz: yalnizca Turkce Windows'ta 4xx yanitlarda exception. |

## 4. Veri ve durum

- **Token:** `RbOturum` kosu basina bir kez alir ve yalnizca okunur. Ihtiyaci olan test kendisi ister; testler token'i birbirine aktarmaz.
- **ID'ler:** Testin icinde yerel degisken (`RbRezervasyon.id()`). Global degisken yok.
- **E2E:** Token ve ID bir onceki adimin yanitindan alinir; elle kopyalama yok.
- **Parametrik veri:** `src/test/resources/data/` (4. haftadaki Postman veri dosyalariyla ayni). `VeriOkuyucu` okur; eksik sutunda acik hata.

## 5. Raporlama ve CI

- Allure: test adinda senaryo ID'si, her istek/yanit maskeli ek, E2E'de adim adim gorunum, "Gercek defect" kategorisi (`src/test/resources/allure/categories.json`).
- GitHub Actions: fail -> pipeline kirmizi; rapor test fail olsa da uretilip artifact olarak saklanir. Ayrinti: `README.md`, Bolum 7.

## 6. Yeni test eklemek

1. Endpoint yoksa ilgili `endpoints/*Api` sinifina istegi kuran bir metot ekle (dogrulama yapmadan `Response` dondursun).
2. Testi `tests/ae` veya `tests/rb` altinda yaz. Veri olusturuyorsa sinif `TemizlikliTestTabani`'ndan turesin ve olusturdugun kaydi `temizlik.ekle(...)` ile kaydet.
3. `@Test`'e gruplari (`ae`/`rb` ve `positive`/`negative`/`e2e`) ve senaryo ID'li bir `description` ver; raporda bu ad gorunur.
4. Ortak kontroller icin `OrtakDogrulamalar`'i kullan.
5. `documentation/izlenebilirlik.md`'ye satir ekle.
