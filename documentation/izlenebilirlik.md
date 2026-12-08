# Izlenebilirlik Tablosu: Postman Test Case'leri ve Otomasyon Senaryolari

Bu tablo, 4. haftada Postman'de hazirladigim test case'leri (ID'ler `test-case-listesi.md` ile ayni) ile bu projedeki otomasyon testlerini eslestirir. Otomasyon testi yazildikca satir eklenir.

Durum sutunu, otomasyon testinin son kosudaki sonucunu gosterir.

| Postman ID | Senaryo | Otomasyon testi (sinif.metot) | Gruplar | Durum |
|---|---|---|---|---|
| AE-P01 | Tum urunler listelenir (+ JSON Schema) | `AeUrunTestleri.aeP01_tumUrunlerListelenir` | ae, positive | - |
| AE-P02 | Tum markalar listelenir | `AeUrunTestleri.aeP02_tumMarkalarListelenir` | ae, positive | - |
| AE-P03 | jeans aramasi bilinen urunleri dondurur (+ JSON Schema) | `AeUrunTestleri.aeP03_jeansAramasiBilinenUrunleriDondurur` | ae, positive | - |
| AE-P06 | Kullanici olusturulur | `AeHesapTestleri.aeP06_kullaniciOlusturulur` | ae, positive | - |
| AE-P07 | Kayitli kullanici giris dogrulama | `AeHesapTestleri.aeP07_kayitliKullaniciGirisDogrulanir` | ae, positive | - |
| AE-P08 | E-postaya gore kullanici detayi | `AeHesapTestleri.aeP08_kullaniciDetayiDoner` | ae, positive | - |
| AE-N01 | productsList'e POST (405) | `AeUrunTestleri.aeN01_urunListesineYanlisMetot` | ae, negative | - |
| AE-N02 | brandsList'e PUT (405) | `AeUrunTestleri.aeN02_markaListesineYanlisMetot` | ae, negative | - |
| AE-N03 | search_product eksik (400) | `AeUrunTestleri.aeN03_aramaParametresiEksik` | ae, negative | - |
| AE-N05 | verifyLogin'de email eksik (400) | `AeHesapTestleri.aeN05_girisDogrulamadaEpostaEksik` | ae, negative | - |
| AE-N08 | Kayitli olmayan kullanici (404) | `AeHesapTestleri.aeN08_kayitliOlmayanKullanici` | ae, negative | - |
| AE-N10 | Ayni e-postayla ikinci kayit (400) | `AeHesapTestleri.aeN10_ayniEpostaIleIkinciKayit` | ae, negative | - |
| DD-01 | verifyLogin, dd-login.csv (6 satir: 1 basarili, 5 basarisiz) | `AeParametrikTestler.dd01_girisBasarili`, `dd01_girisBasarisiz` | ae, positive / negative, parametric | - |
| DD-02 | searchProduct, dd-search.json (5 satir: 4 sonuclu, 1 sonucsuz) | `AeParametrikTestler.dd02_aramaSonucDoner`, `dd02_aramaSonucDonmez` | ae, positive / negative, parametric | - |
| RB-P01 | Health check 201 Created | `RbTemelTestler.rbP01_pingCalisiyor` | rb, positive | - |
| RB-P02 | Token alinir | `RbTemelTestler.rbP02_tokenAlinir` | rb, positive | - |
| RB-P03 | Rezervasyon ID listesi (+ JSON Schema) | `RbRezervasyonTestleri.rbP03_rezervasyonIdleriListelenir` | rb, positive | - |
| RB-P05 | Rezervasyon olusturulur | `RbRezervasyonTestleri.rbP05_rezervasyonOlusturulur` | rb, positive | - |
| RB-P06 | Rezervasyon ID ile getirilir (+ JSON Schema) | `RbRezervasyonTestleri.rbP06_rezervasyonIdIleGetirilir` | rb, positive | - |
| RB-P07 | Cookie token ile PUT | `RbRezervasyonTestleri.rbP07_rezervasyonTokenIleGuncellenir` | rb, positive | - |
| RB-N01 | Yanlis sifre, Bad credentials | `RbTemelTestler.rbN01_yanlisSifreIleTokenAlinamaz` | rb, negative | - |
| RB-N03 | Yetkisiz PUT (403), kayit degismez | `RbRezervasyonTestleri.rbN03_yetkisizGuncellemeReddedilir` | rb, negative | - |
| RB-N04 | Gecersiz token ile PUT (403), kayit degismez | `RbRezervasyonTestleri.rbN04_gecersizTokenIleGuncellemeReddedilir` | rb, negative | - |
| RB-N07 | Silinmis rezervasyon (404) | `RbRezervasyonTestleri.rbN07_silinmisRezervasyonBulunamaz` | rb, negative | - |
| RB-N08 | Sayi olmayan ID (404) | `RbRezervasyonTestleri.rbN08_sayiOlmayanIdBulunamaz` | rb, negative | - |
| RB-N09 | firstname eksik, 400 beklenir (BUG-002) | `RbRezervasyonTestleri.rbN09_firstnameEksikReddedilir` | rb, negative | - |
| RB-N10 | totalprice "abc", 400 beklenir; GET ile kalici durum (BUG-001) | `RbRezervasyonTestleri.rbN10_gecersizTotalpriceReddedilir` | rb, negative | - |
| AE-E2E (01-07) | Kullanici yasam dongusu | `AeE2ETesti.aeE2E_kullaniciYasamDongusu` | ae, e2e | - |
| RB-E2E (01-08) | Rezervasyon yasam dongusu | `RbE2ETesti.rbE2E_rezervasyonYasamDongusu` | rb, e2e | - |
