# Kontrollu FAIL Ornegi

Hazirlayan: Furkan Topal
Tarih: 8 Aralik 2026

Odevin 7. maddesi: "Bir assertion'i kontrollu olarak boz, FAIL sonucunu raporda goster ve duzelt." Bu belgede bunu nasil yaptigimi ve sonucu raporda nasil okudugumu anlatiyorum.

## 1. Hangi testi sectim, neden?

**RB-P01** (`RbTemelTestler.rbP01_pingCalisiyor`): Restful Booker'in `GET /ping` endpoint'i dokumana gore HTTP 201 ve govdede `Created` doner.

- Kisa ve kararli bir test; o gune kadar hic fail olmamisti.
- Restful Booker'da o gun hic kesinti yoktu. Automation Exercise'tan bir test secseydim, yogunluk kaynakli bir 503 kontrollu fail ile karisabilirdi.

## 2. Adimlar

1. Bozma: `src/test/java/com/furkantopal/api/tests/rb/RbTemelTestler.java`, 30. satir

   ```java
   // Dogru hali:
   assertEquals(yanit.asString(), "Created", "Body");
   // Bilerek bozulmus hali:
   assertEquals(yanit.asString(), "OK", "Body");
   ```

2. Yalnizca bu testi kostum ve raporu actim:

   ```powershell
   mvn clean test "-Dtest=RbTemelTestler#rbP01_pingCalisiyor" "-Dmaven.test.failure.ignore=true"
   mvn allure:serve
   ```

3. Satiri tekrar `"Created"` yaptim ve ayni komutlari calistirdim.
4. `git status` ile kontrol ettim: dosya degismis gorunuyordu. `git diff` ile baktigimda tek farkin duzeltirken eklenen bir bos satir oldugunu gordum ve `git restore` ile dosyayi commit'teki haline dondurdum. Bozuk hal repoya hic girmedi.

## 3. Sonuc

### Bozuk hali: FAIL

![Kontrollu FAIL - bozuk](kanitlar/kontrollu-fail-1-bozuk.png)

Raporda okunanlar:

- Durum: **Failed** (kirmizi).
- Mesaj: `Body expected [OK] but found [Created]`. Uc parcasi var: hangi kontrolun fail ettigi (`Body`, assertion'a yazdigim aciklama), beklenen deger (`[OK]`) ve gelen deger (`[Created]`).
- Ekler: "Istek (maskeli): GET .../ping" ve "Yanit (maskeli): HTTP 201". Yanit ekini acinca servisin gercekten `Created` dondugunu raporun icinden dogrulayabiliyorum. Yani hata servis tarafinda degil, testin beklentisinde.
- Kategori: Allure varsayilani **Product defects**. Bu fail "Gercek defect (BUG-001 / BUG-002)" kategorisine dusmedi; o kategori yalnizca mesajinda "bkz. BUG-00x" gecen hatalari topluyor. Kategori kuralinin dogru calistiginin da kaniti.

### Duzeltilmis hali: PASSED

![Kontrollu FAIL - duzeltilmis](kanitlar/kontrollu-fail-2-duzeltilmis.png)

Ayni test **Passed**; yanit eki HTTP 201, govde `Created`.

## 4. Siniflandirma

Bu fail'i "test kodu hatasi" olarak siniflandiririm: servis dokumana uygun davrandi, yanlis olan testin beklentisiydi. Gercek bir projede de beklenen deger yanlis yazildiginda rapor ayni sekilde gorunur; ayirt etmenin yolu yanit ekine bakmak ve beklentiyi dokumanla karsilastirmaktir.

Yan gozlem: `-Dtest` ile tek test kostugumda Allure'da suite adi "Surefire suite / Surefire test" goruldu (normalde "API Otomasyon / Tum testler"). Sebep: `-Dtest` verilince Maven `testng.xml`'i kullanmiyor. Sorun degil, ama o kosuda `testng.xml`'deki ayarlarin (karisik sira dinleyicisi, `configfailurepolicy`) devrede olmadigini gosteriyor.
