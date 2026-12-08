# Tekrar Kosulari: Karsilastirma ve Hata Siniflandirmasi

Hazirlayan: Furkan Topal
Tarih: 8 Aralik 2026

Bu belgede her iki uygulamanin testlerini ucer kez calistirip sonuclari karsilastiriyorum ve gordugum her fail'i ucten birine ayiriyorum: gercek defect, altyapi / test kodu hatasi, servis kesintisi.

## 1. Yontem

- Komut: `powershell -ExecutionPolicy Bypass -File kosu-tekrar.ps1 -Uygulama ae` ve ayni komut `-Uygulama rb` ile.
- Script her kosuda `mvn clean test "-Dgroups=<uygulama>" "-Dmaven.test.failure.ignore=true"` calistirir. `failure.ignore` yalnizca build'in durmamasi ve raporun uretilebilmesi icindir; test sonuclarini degistirmez.
- Her kosunun kaniti `documentation/kosu-raporlari/<uygulama>-<n>/` altinda: `ozet.txt`, `konsol.log` (token ve sifreler maskeli), `allure-report/` (o kosunun Allure raporu), `testng-results.xml`.
- Profil: `test` (varsayilan). Makine: Windows, Java 17.0.12.

Sinir: Uc kosu ard arda, yaklasik 5 dakika icinde yapildi. Bu, ayni zaman dilimindeki kararliligi gosterir; gunun farkli saatlerindeki servis davranisini gostermez. Bu yuzden asagida (Bolum 4) ayni gun yaptigim diger kosulardaki gozlemleri de ayrica yaziyorum.

## 2. Sonuclar

| Kosu | Baslangic - bitis | Test | Gecen | Fail | Fail olan testler |
|---|---|---|---|---|---|
| AE-1 | 13:53:55 - 13:54:43 | 24 | 24 | 0 | - |
| AE-2 | 13:54:50 - 13:55:41 | 24 | 24 | 0 | - |
| AE-3 | 13:55:48 - 13:56:39 | 24 | 24 | 0 | - |
| RB-1 | 13:56:55 - 13:57:29 | 14 | 12 | 2 | RB-N09, RB-N10 |
| RB-2 | 13:57:37 - 13:58:11 | 14 | 12 | 2 | RB-N09, RB-N10 |
| RB-3 | 13:58:19 - 13:58:53 | 14 | 12 | 2 | RB-N09, RB-N10 |

Test sayilari: AE 24 = 12 senaryo + 11 parametrik kombinasyon + 1 E2E. RB 14 = 13 senaryo + 1 E2E. Toplam 38, tum testlerin birlikte kosusuyla ayni.

## 3. Karsilastirma

- Uc kosu arasinda fark yok: AE'de her kosuda 24/24, RB'de her kosuda ayni iki test fail.
- Kosudan kosuya degisen (bazen gecen, bazen fail olan) test yok. Bu uc kosuda flaky test gozlemlemedim.
- RB-N09 ve RB-N10 her kosuda ayni mesajla fail oldu. Ayni girdide her seferinde ayni sonuc, hatanin servisin kalici davranisi oldugunu gosteriyor.

## 4. Hata siniflandirmasi

### 4.1 Uc tekrar kosusundaki fail'ler

| Test | Sinif | Gerekce |
|---|---|---|
| RB-N09 | Gercek defect (BUG-002) | firstname eksik istek 400 yerine 500 donuyor. 3/3 tekrarlandi. Postman'deki sonucla ayni. Sunucu hatasi beklenen validasyon hatasi sayilmaz. |
| RB-N10 | Gercek defect (BUG-001) | totalprice "abc" ile istek 400 yerine 200 donuyor, kayit olusuyor ve GET ile okunan kalici totalprice null. 3/3 tekrarlandi. Olusan kayit testin temizligiyle silindi: her RB kosusunda 8 `[TEMIZLIK] Tamam` satiri var, hic `BASARISIZ` yok (`konsol.log`). |

Allure raporunda bu ikisi "Gercek defect (BUG-001 / BUG-002)" kategorisinde (`src/test/resources/allure/categories.json`).

### 4.2 Ayni gun diger kosularda gordugum fail'ler

Uc tekrar kosusunda servis kesintisi ya da altyapi hatasi cikmadi. Ama ayni gun yaptigim diger kosularda ikisini de gordum. Siniflandirmanin tam olmasi icin onlari da yaziyorum.

| Ne goruldu | Sinif | Kanit |
|---|---|---|
| AE HTTP 503, govde "This website is under heavy load (queue full)" (AE-N10, AE-N02, AE-P06, AE-P08, DD-01 ve DD-02 satirlari; farkli kosularda) | Servis kesintisi | HTML govde; Allure yanit ekinde ve `YanitOkuyucu` mesajinda goruldu. Ayni testler sonraki kosularda gecti. |
| AE HTTP 520 (DD-01 bir satiri, negative grup kosusu) | Servis kesintisi (olasi) | AE Cloudflare arkasinda (`Server: cloudflare`); 520 Cloudflare'in "kaynak sunucu bilinmeyen hata dondurdu" kodu. Govdeyi gormedim, yalnizca HTTP kodu var. |
| RB POST /booking HTTP 418 | Altyapi / test kodu hatasi | Benim istemcim Accept header'ina birden fazla tip yaziyordu. Duz `application/json` yapinca kayboldu. |
| GET/PUT isteklerinde 4xx/5xx'te `HttpResponseException` | Altyapi hatasi (kutuphane + ortam) | RestAssured 5.5.0'in Turkce yerel ayar hatasi (6.1.0'da duzeltilmis). Testleri `-Duser.language=en` ile calistirarak giderdim. |
| RB-P02 "Yanitta token alani yok" | Altyapi / ortam hatasi | Ortam degiskeni yanlis degerdeydi; dogru degerle gecti. |
| RB-P01 "Body expected [OK] but found [Created]" | Test kodu hatasi (bilerek) | Kontrollu FAIL deneyi; beklenen degeri bilerek bozdum, raporda gosterip duzelttim. |

Siniflandirirken kullandigim kural:
- **Gercek defect:** Servis, dokumana veya gerekcelendirdigim gereksinime aykiri davraniyor ve bu her tekrarda ayni.
- **Altyapi / test kodu hatasi:** Sorun bizim tarafimizda (istemci kodu, kutuphane, makine ayari, test beklentisi). Bizim tarafta yaptigim degisiklikle kayboluyor.
- **Servis kesintisi:** Servis istegi hic islemiyor (5xx, HTML hata sayfasi), test henuz kendi kontrolune gelemiyor; ayni test sonraki kosuda gecebiliyor.

## 5. Temizlik kontrolu

`Select-String -Path documentation\kosu-raporlari\rb-*\konsol.log -Pattern "TEMIZLIK"` ile kontrol ettim:

| Kosu | Temizlik satiri | Basarisiz | Rezervasyon ID'leri |
|---|---|---|---|
| RB-1 | 8 | 0 | 7613, 7643, 7663, 7678, 7704, 7729, 7733, 7747 |
| RB-2 | 8 | 0 | 7989, 8022, 8036, 8054, 8073, 8099, 8108, 8119 |
| RB-3 | 8 | 0 | 8353, 8390, 8407, 8421, 8441, 8470, 8480, 8496 |

8 satir, kayit olusturan 8 RB testine karsilik geliyor: P05, P06, P07, N03, N04, N07, N10, E2E. N10'un (BUG-001) gecersiz fiyatla olusturdugu kayit da bunlarin icinde; yalnizca testin kendi olusturdugu ID'ler silindi.

Not: N07 ve E2E kaydi testin icinde zaten siliyor. Temizlik bu durumda tekrar silmeye calismiyor ama logda yine "Tamam" yaziyor. Log "silindi" ile "silinecek bir sey kalmamisti" durumlarini ayirmiyor; ileride iyilestirilebilir.

## 6. Sonuc

- Otomasyon kendi tarafinda kararli: uc tekrarda 38 testin 36'si her seferinde gecti, 2'si her seferinde ayni gercek defect yuzunden fail oldu.
- Iki gercek defect (BUG-001, BUG-002) Postman sonuclariyla tutarli ve her tekrarda yeniden uretilebiliyor.
- Automation Exercise ayni gun icinde zaman zaman 503/520 dondu. Bunlar testin degil servisin sorunu; `YanitOkuyucu` sayesinde raporda servis kesintisi olarak ayirt edilebiliyor.
