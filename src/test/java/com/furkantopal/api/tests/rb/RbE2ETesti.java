package com.furkantopal.api.tests.rb;

import com.furkantopal.api.config.Config;
import com.furkantopal.api.endpoints.RestfulBookerApi;
import com.furkantopal.api.endpoints.Yetki;
import com.furkantopal.api.support.RbRezervasyon;
import com.furkantopal.api.support.TemizlikliTestTabani;
import com.furkantopal.api.support.TestVerisi;
import com.furkantopal.api.support.YanitOkuyucu;
import io.qameta.allure.Allure;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static com.furkantopal.api.support.OrtakDogrulamalar.httpDurumu;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;

/**
 * RB-E2E: Rezervasyon yasam dongusu (4. haftadaki "02 - E2E Akis" klasorunun karsiligi).
 *
 * Postman'deki akis yonetiminin karsiligi:
 * - Bir adim fail olursa test orada durur (setNextRequest(null) yerine).
 * - Rezervasyon 02. adimda olustuysa, sonraki adimlardan biri fail olsa da temizlik onu siler
 *   (Postman'deki "03-05 basarisizsa 07'ye atla" dalinin karsiligi). 07. adimda silindiyse temizlik tekrar silmez.
 */
public class RbE2ETesti extends TemizlikliTestTabani {

    private final RestfulBookerApi rb = new RestfulBookerApi();

    @Test(groups = {"rb", "e2e"},
          description = "RB-E2E: token al, olustur, getir, PUT, PATCH, kalicilik, sil, silindigini dogrula")
    public void rbE2E_rezervasyonYasamDongusu() {

        Yetki yetki = Allure.step("01: POST /auth - token alinir", () -> {
            Response yanit = rb.tokenAl(Config.gizli("RB_USERNAME"), Config.gizli("RB_PASSWORD"));
            httpDurumu(yanit, 200);
            String token = YanitOkuyucu.json(yanit).get("token");
            assertNotNull(token, "01: token alinamadi (G-13: yanlis bilgide de HTTP 200 doner)");
            assertFalse(token.isBlank(), "01: token bos");
            return Yetki.token(token);
        });

        Map<String, Object> ilkVeri = TestVerisi.rbRezervasyon();
        RbRezervasyon rezervasyon = Allure.step("02: POST /booking - rezervasyon olusturulur", () -> {
            Response yanit = rb.rezervasyonOlustur(ilkVeri);
            httpDurumu(yanit, 200);
            JsonPath json = YanitOkuyucu.json(yanit);
            Integer id = json.get("bookingid");
            assertNotNull(id, "02: bookingid yok");
            RbRezervasyon olusan = RbRezervasyon.kayittan(id, ilkVeri, rb, temizlik);
            Map<String, Object> donen = json.getMap("booking");
            assertEquals(donen, ilkVeri, "02: donen booking gonderilenle ayni olmali");
            return olusan;
        });
        int id = rezervasyon.id();

        Allure.step("03: GET /booking/{id} - kayit gonderilenle ayni", () -> {
            Response yanit = rb.rezervasyonGetir(id);
            httpDurumu(yanit, 200);
            Map<String, Object> kayit = YanitOkuyucu.json(yanit).getMap("$");
            assertEquals(kayit, ilkVeri, "03: kayit gonderilenle ayni olmali");
        });

        Map<String, Object> putVerisi = TestVerisi.rbRezervasyon();
        Allure.step("04: PUT /booking/{id} - tum alanlar yeni degerlerle guncellenir", () -> {
            Response yanit = rb.rezervasyonGuncelle(id, putVerisi, yetki);
            httpDurumu(yanit, 200);
            Map<String, Object> donen = YanitOkuyucu.json(yanit).getMap("$");
            assertEquals(donen, putVerisi, "04: donen alanlar yeni degerlerle ayni olmali");
        });

        Map<String, Object> patchVerisi = new LinkedHashMap<>();
        patchVerisi.put("firstname", "Patch" + TestVerisi.rastgeleMetin(5));
        patchVerisi.put("totalprice", ((Integer) putVerisi.get("totalprice")) + 50);
        Allure.step("05: PATCH /booking/{id} - firstname ve totalprice degisir", () -> {
            Response yanit = rb.rezervasyonKismiGuncelle(id, patchVerisi, yetki);
            httpDurumu(yanit, 200);
            JsonPath json = YanitOkuyucu.json(yanit);
            String ad = json.get("firstname");
            Object fiyat = json.get("totalprice");
            assertEquals(ad, patchVerisi.get("firstname"), "05: firstname");
            assertEquals(fiyat, patchVerisi.get("totalprice"), "05: totalprice");
        });

        Allure.step("06: GET /booking/{id} - PATCH alanlari kalici, digerleri PUT degerinde", () -> {
            Map<String, Object> beklenen = new LinkedHashMap<>(putVerisi);
            beklenen.putAll(patchVerisi);
            Response yanit = rb.rezervasyonGetir(id);
            httpDurumu(yanit, 200);
            Map<String, Object> kayit = YanitOkuyucu.json(yanit).getMap("$");
            assertEquals(kayit, beklenen, "06: kalici kayit (PUT + PATCH)");
        });

        Allure.step("07: DELETE /booking/{id} - kendi rezervasyonum silinir (201)", () -> {
            rezervasyon.sil(rb);
        });

        Allure.step("08: GET /booking/{id} - silinen kayit bulunamaz (404)", () -> {
            Response yanit = rb.rezervasyonGetir(id);
            httpDurumu(yanit, 404);
            assertEquals(yanit.asString(), "Not Found", "08: Body");
        });
    }
}
