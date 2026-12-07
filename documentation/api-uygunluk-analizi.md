# Manuel Test Case'lerin API Testine Uygunluk Analizi

Hazirlanma tarihi: 1 Aralik 2026 (Gun 2)
Kaynak: `Test_Case_Son_Surum.pdf` (2. hafta, Automation Exercise, 53 case)
API kaynagi: https://automationexercise.com/api_list (14 API, bkz. `endpoint-tablolari.md`)

Bu analizde 2. haftada yazdigim 53 manuel test case'i tek tek inceledim ve her birinin Automation Exercise API'si ile dogrulanip dogrulanamayacagini belirledim.
Restful Booker bu tabloda yok, cunku 2. haftadaki manuel case'ler yalnizca Automation Exercise sitesi icin yazildi.

## Degerlendirme olcutleri

| Karar | Anlami |
|---|---|
| Evet | Case'in amaci bir API endpoint'i ile dogrudan dogrulanabilir ve beklenen sonuc dokumanda tanimli ya da manuel case'teki beklenen sonuctan cikarilabilir. |
| Kismen | Endpoint var ama case'in bir kismi UI'a ozgu, ya da API'nin bu durumdaki davranisi dokumanda tanimli degil. Test yazilabilir; beklenen sonuc varsayilmaz, gercek istekle gozlenip kaydedilir. |
| Hayir | Bu islevi karsilayan bir endpoint API listesinde yok ya da case tamamen gorsel/etkilesimsel (kaydirma, buton, sayfa). |

Tur sutunu (P: Pozitif, N: Negatif) manuel case dokumanindaki "Tur / Teknik" bilgisinden alinmistir.

---

## 1. Register / Login (AUTH, 19 case)

| ID | Senaryo | Tur | Karar | Endpoint | Gerekce |
|---|---|---|---|---|---|
| AUTH-001 | Register - Yeni kullanici ile basarili kayit | P | Kismen | API 11 POST /createAccount | Kayit islemi API ile dogrulanir (201, "User created!"). "Kullanicinin oturum acmis halde devam etmesi" UI oturumuna ozgu; API'de oturum kavrami yok. |
| AUTH-002 | Register - Kayitli e-posta ile tekrar kayit | N | Kismen | API 11 POST /createAccount | Ayni e-postayla tekrar istek gonderilebilir. Bu durumda donecek kod ve mesaj dokumanda tanimli degil. |
| AUTH-003 | Register - Gecersiz e-posta formati | N | Kismen | API 11 POST /createAccount | Istek gonderilebilir. E-posta format kurali dokumanda tanimli degil; UI'daki kontrolun API'de de olup olmadigi bilinmiyor. |
| AUTH-004 | Register - Ad alani bos | N | Kismen | API 11 POST /createAccount | `name` parametresi bos ya da eksik gonderilebilir. Zorunlu alan kurali dokumanda tanimli degil. |
| AUTH-005 | Register - Sifre alani bos | N | Kismen | API 11 POST /createAccount | `password` icin ayni durum. |
| AUTH-006 | Register - Ad (First name) alani bos | N | Kismen | API 11 POST /createAccount | `firstname` icin ayni durum. |
| AUTH-007 | Register - Soyad (Last name) alani bos | N | Kismen | API 11 POST /createAccount | `lastname` icin ayni durum. |
| AUTH-008 | Register - Adres alani bos | N | Kismen | API 11 POST /createAccount | `address1` icin ayni durum. |
| AUTH-009 | Register - Eyalet (State) alani bos | N | Kismen | API 11 POST /createAccount | `state` icin ayni durum. |
| AUTH-010 | Register - Sehir (City) alani bos | N | Kismen | API 11 POST /createAccount | `city` icin ayni durum. |
| AUTH-011 | Register - Posta kodu (Zipcode) alani bos | N | Kismen | API 11 POST /createAccount | `zipcode` icin ayni durum. |
| AUTH-012 | Register - Telefon (Mobile Number) alani bos | N | Kismen | API 11 POST /createAccount | `mobile_number` icin ayni durum. |
| AUTH-013 | Login - Dogru e-posta ve sifre ile giris | P | Evet | API 7 POST /verifyLogin | Dokumanda tanimli: 200, "User exists!". |
| AUTH-014 | Login - Kayitli e-posta, yanlis sifre | N | Evet | API 10 POST /verifyLogin | Dokumanda "gecersiz bilgilerle" senaryosu tanimli (404, "User not found!"). Yanlis sifrenin bu senaryo kapsaminda oldugu benim yorumum; gercek istekle teyit edilecek. |
| AUTH-015 | Login - Kayitsiz e-posta ile giris | N | Evet | API 10 POST /verifyLogin | Dokumanda tanimli: 404, "User not found!". |
| AUTH-016 | Login - Tum alanlar bos | N | Kismen | API 8 POST /verifyLogin | Dokumanda yalnizca parametrenin eksik oldugu durum tanimli (400). Parametrenin gonderilip degerinin bos olmasi tanimli degil. |
| AUTH-017 | Login - Sifre alani bos | N | Kismen | API 8 POST /verifyLogin | Ayni durum (`password` bos). |
| AUTH-018 | Login - E-posta alani bos | N | Kismen | API 8 POST /verifyLogin | Ayni durum (`email` bos). Dokumandaki API 8 ornegi e-posta parametresinin hic gonderilmedigi durumu anlatiyor. |
| AUTH-019 | Logout - Oturumu kapatma | P | Hayir | - | API listesinde logout endpoint'i yok; API her istegi bagimsiz isliyor, oturum tutmuyor. |

## 2. Products / Search (PROD, 15 case)

| ID | Senaryo | Tur | Karar | Endpoint | Gerekce |
|---|---|---|---|---|---|
| PROD-001 | Urun listesi - Tum urunlerin goruntulenmesi | P | Evet | API 1 GET /productsList | Dokumanda tanimli ve Gun 1'de denendi (responseCode 200, `products` dizisi). |
| PROD-002 | Urun detayi - Detay sayfasinin goruntulenmesi | P | Kismen | API 1 GET /productsList | Urun detayi icin ayri endpoint yok. API 1 yanitinda her urunun id, name, price, brand ve category alanlari var; detay sayfasina ozgu diger bilgiler bu yanitta gorunmedi. |
| PROD-003 | Arama - Var olan urunu arama | P | Evet | API 5 POST /searchProduct | Dokumanda tanimli ve Gun 1'de denendi (`search_product=top`, responseCode 200). |
| PROD-004 | Arama - Buyuk/kucuk harf duyarliligi | P | Evet | API 5 POST /searchProduct | Ayni kelime farkli harf buyuklukleriyle gonderilip sonuclar karsilastirilabilir. Beklenen davranis dokumanda yok; manuel case'teki beklenen sonuc esas alinacak. |
| PROD-005 | Arama - Kismi kelime ile arama | P | Evet | API 5 POST /searchProduct | Kismi kelimeyle istek gonderilip sonuc listesi kontrol edilebilir. Beklenen davranis manuel case'ten alinacak. |
| PROD-006 | Arama - Var olmayan urun | N | Evet | API 5 POST /searchProduct | Istek gonderilip sonuc listesinin icerigi kontrol edilebilir. Bu durumdaki yanit dokumanda tanimli degil; gozlenip kaydedilecek. |
| PROD-007 | Arama - Bos arama | N | Kismen | API 5/6 POST /searchProduct | Dokumanda yalnizca parametrenin eksik oldugu durum tanimli (API 6, 400). Bos deger gonderilmesi tanimli degil. |
| PROD-008 | Arama - Ozel karakter ve SQL benzeri girdi | N | Kismen | API 5 POST /searchProduct | Istek gonderilebilir; boyle girdilerde beklenen davranis dokumanda tanimli degil. Sonuc gozlenip kaydedilecek. |
| PROD-009 | Filtre - Kategoriye gore urun listeleme | P | Hayir | - | Kategoriye gore filtreleyen bir endpoint yok. API 1 yaniti `category` alanini iceriyor ama filtreleme islevi API'de yok. |
| PROD-010 | Filtre - Markaya gore urun listeleme | P | Hayir | - | Markaya gore filtreleyen bir endpoint yok. API 3 yalnizca marka listesini veriyor. |
| PROD-011 | View a cart - Write Your Review kismi | P | Hayir | - | Yorum (review) icin endpoint yok. |
| PROD-012 | Write Your Review - Gecersiz bilgilerle doldurma | P | Hayir | - | Yorum icin endpoint yok. |
| PROD-013 | Write Your Review - Yorum alani bos | N | Hayir | - | Yorum icin endpoint yok. |
| PROD-014 | Write Your Review - Ad alani bos | N | Hayir | - | Yorum icin endpoint yok. |
| PROD-015 | Write Your Review - E-posta alani bos | N | Hayir | - | Yorum icin endpoint yok. |

## 3. Cart (CART, 8 case)

| ID | Senaryo | Tur | Karar | Endpoint | Gerekce |
|---|---|---|---|---|---|
| CART-001 | Urun listesinden sepete ekleme | P | Hayir | - | Sepet icin endpoint yok. |
| CART-002 | Birden fazla farkli urun ekleme ve toplam | P | Hayir | - | Sepet icin endpoint yok. |
| CART-003 | Detay sayfasindan birden fazla adet ekleme | P | Hayir | - | Sepet icin endpoint yok. |
| CART-004 | Ayni urunu tekrar ekleme | P | Hayir | - | Sepet icin endpoint yok. |
| CART-005 | Sepetten urun silme | P | Hayir | - | Sepet icin endpoint yok. |
| CART-006 | Bos sepet durumu | N | Hayir | - | Sepet icin endpoint yok. |
| CART-007 | Sifir ve negatif adet | N | Hayir | - | Sepet icin endpoint yok. |
| CART-008 | Cok yuksek adet | N | Hayir | - | Sepet icin endpoint yok. |

## 4. Checkout (CHK, 8 case)

| ID | Senaryo | Tur | Karar | Endpoint | Gerekce |
|---|---|---|---|---|---|
| CHK-001 | Giris yapmis kullanici ile siparis tamamlama | P | Hayir | - | Siparis ve odeme icin endpoint yok. |
| CHK-002 | Misafir kullanici odeme akisi engeli | N | Hayir | - | Siparis ve odeme icin endpoint yok. |
| CHK-003 | Odeme sirasinda kayit olma, sepetin korunmasi | P | Hayir | - | Kayit kismi API 11 ile yapilabilir ama case'in amaci olan sepetin korunmasi icin endpoint yok. |
| CHK-004 | Adres bilgilerinin dogrulanmasi | P | Hayir | - | Checkout sayfasi icin endpoint yok. Kullanicinin adres bilgisi API 14 ile okunabilir, ancak case checkout ekranindaki gosterimi dogruluyor. |
| CHK-005 | Siparis ozetinin dogrulanmasi | P | Hayir | - | Siparis icin endpoint yok. |
| CHK-006 | Bos odeme formu | N | Hayir | - | Odeme icin endpoint yok. |
| CHK-007 | Gecersiz kart bilgisi | N | Hayir | - | Odeme icin endpoint yok. |
| CHK-008 | Siparis sonrasi faturanin indirilmesi | P | Hayir | - | Fatura icin endpoint yok. |

## 5. Home Page (HOME, 3 case)

| ID | Senaryo | Tur | Karar | Endpoint | Gerekce |
|---|---|---|---|---|---|
| HOME-001 | "Arrow" butonuyla yukari asagi kaydirma | P | Hayir | - | Tamamen gorsel/etkilesimsel; API karsiligi yok. |
| HOME-002 | "Arrow" butonu olmadan yukari asagi kaydirma | P | Hayir | - | Tamamen gorsel/etkilesimsel; API karsiligi yok. |
| HOME-003 | "Subscription" kismini olmayan mail adresleriyle doldurma | P | Hayir | - | Abonelik (subscription) icin endpoint yok. |

---

## Ozet

| Modul | Toplam | Evet | Kismen | Hayir |
|---|---|---|---|---|
| AUTH | 19 | 3 | 15 | 1 |
| PROD | 15 | 5 | 3 | 7 |
| CART | 8 | 0 | 0 | 8 |
| CHK | 8 | 0 | 0 | 8 |
| HOME | 3 | 0 | 0 | 3 |
| Toplam | 53 | 8 | 18 | 27 |

## Cikarimlar

- API, sitenin yalnizca kullanici hesabi (kayit, giris dogrulama, sorgulama, guncelleme, silme) ve urun/marka listeleme ile arama islevlerini kapsiyor. Sepet, siparis, odeme, yorum ve abonelik islevlerinin API karsiligi yok; bu 27 case UI seviyesinde kalmali.
- "Kismen" kararlarinin cogu, API'nin bos/eksik/gecersiz veri durumundaki davranisinin dokumanda tanimli olmamasindan kaynaklaniyor. Bu case'lerde beklenen sonucu varsaymayacagim; istegi gonderip gercek sonucu kaydedecegim. Dokumanla celisen bir sonuc cikarsa `gozlemler.md` dosyasina eklenecek.
- UI'da tarayici seviyesinde yapilan kontroller (zorunlu alan uyarisi gibi) API'de ayni sekilde calismayabilir; bu fark API testinin UI testinden ayrildigi noktalardan biri.

---

## Ek: 3. hafta UI/BDD senaryolarinin API testine uygunlugu (7 Aralik 2026)

6. hafta odevinin revizyon maddesi uzerine eklendi. Kaynak: 3. haftada Gauge ile otomasyona aldigim senaryolar (8 spec dosyasi; 15 case + E2E-001). Senaryo listesi ve beklenen sonuclar `Gauge_Calismasi_Belgesi.md` 5. bolumden, case ID'leri spec etiketlerinden dogrulandi.

Bu tablo yukaridaki 53 case'lik analizden farkli olarak, karari 4. haftada gercek API istekleriyle elde ettigim sonuclara dayandiriyor. Iki analiz arasindaki farklar tablonun altinda.

| Case ID | UI senaryosu (Gauge) | UI'daki dogrulama | Karar | API karsiligi | Postman case | Gerekce |
|---|---|---|---|---|---|---|
| AUTH-001 | Yeni kullanici ile basarili kayit | "Account Created!", menude kullanici adi, hesap silinince "Account Deleted!" | Kismen | POST /createAccount, DELETE /deleteAccount | AE-P06, AE-E2E-01 / 06 | Kayit ve silme API ile dogrulanir (201 "User created!", 200 "Account deleted!"). Menude kullanici adi ve oturum durumu UI'ya ozgu. |
| AUTH-002 | Kayitli e-posta ile tekrar kayit | "Email Address already exist!" | Evet | POST /createAccount | AE-N10 | Is kurali API'de de var: responseCode 400, "Email already exists!". Mesaj metni UI'dakinden farkli. |
| AUTH-013 | Dogru e-posta ve sifre ile giris | Ana sayfada kullanici giris yapmis gorunur | Evet | POST /verifyLogin | AE-P07, AE-E2E-02 | Kimlik bilgisinin dogrulugu API'de 200 "User exists!" ile dogrulanir. Oturumun acilmasi UI'ya ozgu, ama case'in amaci (dogru bilgiyle giris kabul edilir) karsilaniyor. |
| AUTH-014 | Kayitli e-posta, yanlis sifre | "Your email or password is incorrect!" | Evet | POST /verifyLogin | AE-N09 | API 404 "User not found!" donduruyor. Mesaj metni UI'dakinden farkli. |
| AUTH-015 | Kayitsiz e-posta ile giris | "Your email or password is incorrect!" | Evet | POST /verifyLogin | AE-N08 | API 404 "User not found!". |
| AUTH-016 | Bos alanlarla giris: ikisi de bos | Form gonderilmez, iki alan eksik isaretlenir | Kismen | POST /verifyLogin | DD-01 ("ikisi de bos") | UI'daki engel tarayicinin zorunlu alan kontroludur; API'de karsiligi yok. API bos degerleri kabul edip 404 "User not found!" donduruyor; parametrenin hic gonderilmemesi ise 400 (AE-N05/N06). Is kurali (giris yapilamaz) dogrulanir, UI davranisi dogrulanamaz. |
| AUTH-017 | Bos alanlarla giris: yalnizca sifre bos | Yalnizca sifre alani eksik isaretlenir | Kismen | POST /verifyLogin | DD-01 ("bos sifre"), AE-N06 | AUTH-016 ile ayni gerekce. |
| AUTH-018 | Bos alanlarla giris: yalnizca e-posta bos | Yalnizca e-posta alani eksik isaretlenir | Kismen | POST /verifyLogin | DD-01 ("bos e-posta"), AE-N05 | AUTH-016 ile ayni gerekce. |
| AUTH-019 | Oturumu kapatma | Cikis sonrasi giris izi kalmaz | Hayir | - | - | API listesinde logout endpoint'i yok; API oturum tutmuyor. |
| PROD-001 | Tum urunlerin goruntulenmesi | Liste birden fazla urun icerir; "Blue Top" listede | Evet | GET /productsList | AE-P01 | Liste, alan tipleri ve sema API'de dogrulaniyor. "Blue Top" icerik kontrolu Postman'de yoktu; 6. hafta otomasyonunda eklenebilir. |
| PROD-003 | Var olan urunu arama (jeans) | Sonuclar bos degil, hepsi terimi icerir | Evet | POST /searchProduct | AE-P03, DD-02 | Ayni kontrol API'de yapiliyor (3 jeans urunu). |
| PROD-004 | Buyuk / karisik harfle arama (JEANS, JeAnS) | Harf buyuklugu sonucu degistirmez | Evet | POST /searchProduct | AE-P04, DD-02 | Uc aramanin urun ID'leri karsilastiriliyor. |
| PROD-006 | Var olmayan urun arama (asdasd) | Sonuc listesi bos | Evet | POST /searchProduct | AE-N04, DD-02 | responseCode 200 ve bos `products` dizisi. |
| CART-001 | Urun listesinden sepete ekleme | Sepette ad, kategori, fiyat, adet, toplam | Hayir | - | - | Sepet icin endpoint yok. |
| CHK-002 | Misafir kullanici odeme engeli | Giris uyarisi gorunur | Hayir | - | - | Odeme icin endpoint yok. |
| E2E-001 (CHK-001) | Giris + sepete ekleme + odeme + siparis onayi | Siparis onayi ve fatura baglantisi | Kismen | createAccount, verifyLogin, deleteAccount | AE-E2E-01 / 02 / 06 | Kullanici hazirligi, giris ve temizlik adimlari API'de var; sepet, odeme ve siparis adimlarinin endpoint'i yok. Case'in asil amaci (siparis tamamlama) API ile dogrulanamaz. |

### Ozet

| Karar | Sayi | Case'ler |
|---|---|---|
| Evet | 8 | AUTH-002, AUTH-013, AUTH-014, AUTH-015, PROD-001, PROD-003, PROD-004, PROD-006 |
| Kismen | 5 | AUTH-001, AUTH-016, AUTH-017, AUTH-018, E2E-001 |
| Hayir | 3 | AUTH-019, CART-001, CHK-002 |
| Toplam | 16 | 15 case + E2E-001 |

### 53 case'lik analizle farklar

- **AUTH-002:** 2. haftadaki analizde "Kismen" demistim, cunku tekrar kayit durumunda API'nin ne dondurecegi dokumanda tanimli degildi. 4. haftadaki AE-N10 bu davranisi tekrarlanabilir sekilde gosterdi (responseCode 400, "Email already exists!"); bu yuzden UI senaryosunun amaci API'de karsilaniyor.
- **AUTH-013, AUTH-014, AUTH-015, PROD-001, PROD-003, PROD-004, PROD-006, AUTH-019, CART-001, CHK-002, AUTH-016 - AUTH-018:** Iki analizdeki karar ayni.
- **AUTH-001:** Iki analizde de Kismen; UI'ya ozgu kisim menude kullanici adi ve oturum durumu.

### UI ve API dogrulamalari arasindaki temel fark

- UI hata mesajlari ile API mesajlari ayni degil (ornek: UI "Your email or password is incorrect!", API "User not found!"). API testinde beklenen sonuc API dokumanina ve API'nin kendi davranisina gore yazilir; UI mesaji API'de aranmaz.
- UI'daki zorunlu alan engeli (form gonderilmez) tarayici davranisidir. API ayni girdiyi kabul edip is kuraliyla reddediyor. Bu, istemci tarafindaki kontrolun sunucuda ayrica yapilip yapilmadigini gosteren onemli bir fark: API bos e-posta ile istegi isliyor ve 404 donuyor.
