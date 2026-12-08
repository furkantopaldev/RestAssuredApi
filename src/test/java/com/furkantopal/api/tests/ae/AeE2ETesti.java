package com.furkantopal.api.tests.ae;

import com.furkantopal.api.endpoints.AutomationExerciseApi;
import com.furkantopal.api.support.AeKullanici;
import com.furkantopal.api.support.TemizlikliTestTabani;
import com.furkantopal.api.support.YanitOkuyucu;
import io.qameta.allure.Allure;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import static com.furkantopal.api.support.OrtakDogrulamalar.aeResponseCode;
import static com.furkantopal.api.support.OrtakDogrulamalar.aeSonucu;
import static com.furkantopal.api.support.OrtakDogrulamalar.httpDurumu;
import static org.testng.Assert.assertEquals;

/**
 * AE-E2E: Kullanici yasam dongusu (4. haftadaki "02 - E2E Akis" klasorunun karsiligi).
 *
 * Postman'deki akis yonetiminin karsiligi:
 * - Bir adim fail olursa test orada durur.
 * - Kullanici 01. adimda olustuysa, sonraki adimlardan biri fail olsa da temizlik onu siler
 *   (Postman'deki "02-04 basarisizsa 06'ya atla" dalinin karsiligi). 06. adimda silindiyse temizlik tekrar silmez.
 */
public class AeE2ETesti extends TemizlikliTestTabani {

    private final AutomationExerciseApi ae = new AutomationExerciseApi();

    @Test(groups = {"ae", "e2e"},
          description = "AE-E2E: olustur, giris, detay, guncelle, guncellemeyi dogrula, sil, silindigini dogrula")
    public void aeE2E_kullaniciYasamDongusu() {
        AeKullanici kullanici = AeKullanici.yeni();
        AtomicBoolean silindi = new AtomicBoolean(false);

        Allure.step("01: POST /createAccount - kullanici olusturulur", () -> {
            Response yanit = ae.hesapOlustur(kullanici.alanlar());
            Object kod = YanitOkuyucu.json(yanit).get("responseCode");
            if (Integer.valueOf(201).equals(kod)) {
                temizlik.ekle("AE-E2E kullanicisini sil: " + kullanici.eposta(), () -> {
                    if (!silindi.get()) {
                        kullanici.sil(ae);
                    }
                });
            }
            aeSonucu(yanit, 201, "User created!");
        });

        Allure.step("02: POST /verifyLogin - giris bilgileri dogrulanir", () -> {
            aeSonucu(ae.girisDogrula(kullanici.eposta(), kullanici.sifre()), 200, "User exists!");
        });

        Allure.step("03: GET /getUserDetailByEmail - e-posta ve ad olusturulanla ayni", () -> {
            JsonPath json = kullaniciDetayi(kullanici.eposta());
            assertEquals(json.getString("user.email"), kullanici.eposta(), "03: user.email");
            assertEquals(json.getString("user.name"), kullanici.ad(), "03: user.name");
        });

        String yeniAd = kullanici.ad() + "_guncel";
        Allure.step("04: PUT /updateAccount - name ve city degisir", () -> {
            Map<String, String> alanlar = kullanici.alanlar();
            alanlar.put("name", yeniAd);
            alanlar.put("city", "Ankara");
            aeSonucu(ae.hesapGuncelle(alanlar), 200, "User updated!");
        });

        Allure.step("05: GET /getUserDetailByEmail - user.name guncellenen degerde", () -> {
            JsonPath json = kullaniciDetayi(kullanici.eposta());
            assertEquals(json.getString("user.name"), yeniAd, "05: user.name");
        });

        Allure.step("06: DELETE /deleteAccount - kullanici silinir", () -> {
            aeSonucu(ae.hesapSil(kullanici.eposta(), kullanici.sifre()), 200, "Account deleted!");
            silindi.set(true);
        });

        Allure.step("07: POST /verifyLogin - silinen kullaniciyla giris yapilamaz", () -> {
            aeSonucu(ae.girisDogrula(kullanici.eposta(), kullanici.sifre()), 404, "User not found!");
        });
    }

    private JsonPath kullaniciDetayi(String eposta) {
        Response yanit = ae.kullaniciDetayi(eposta);
        httpDurumu(yanit, 200);
        JsonPath json = YanitOkuyucu.json(yanit);
        aeResponseCode(json.get("responseCode"), 200);
        return json;
    }
}
