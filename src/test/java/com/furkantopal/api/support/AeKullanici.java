package com.furkantopal.api.support;

import com.furkantopal.api.endpoints.AutomationExerciseApi;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;

import java.util.Map;

import static org.testng.Assert.assertEquals;

/**
 * Testlerin on kosulu olarak olusturulan Automation Exercise kullanicisi.
 */
public record AeKullanici(String eposta, String sifre, String ad) {

    public static AeKullanici yeni() {
        return new AeKullanici(
                TestVerisi.benzersizEposta("furkan.test"),
                "Test." + TestVerisi.benzersizEk(),
                "user_" + TestVerisi.rastgeleMetin(6));
    }

    public Map<String, String> alanlar() {
        return TestVerisi.aeKullaniciAlanlari(eposta, sifre, ad);
    }

    /**
     * Kullaniciyi API ile olusturur ve silme islemini temizlik listesine ekler.
     * Olusturma basarisiz olursa test "on kosul" mesajiyla durur.
     */
    public static AeKullanici olusturVeTemizligeEkle(AutomationExerciseApi ae, Temizlik temizlik) {
        AeKullanici kullanici = yeni();
        Response yanit = ae.hesapOlustur(kullanici.alanlar());
        JsonPath json = YanitOkuyucu.json(yanit);
        Object kod = json.get("responseCode");
        assertEquals(kod, 201,
                "On kosul: test kullanicisi olusturulamadi. Mesaj: " + json.get("message"));

        temizlik.ekle("AE kullanicisini sil: " + kullanici.eposta(), () -> kullanici.sil(ae));
        return kullanici;
    }

    /** Kullaniciyi siler ve silindigini dogrular. */
    public void sil(AutomationExerciseApi ae) {
        JsonPath json = YanitOkuyucu.json(ae.hesapSil(eposta, sifre));
        Object kod = json.get("responseCode");
        assertEquals(kod, 200, "Kullanici silinemedi. Mesaj: " + json.get("message"));
    }
}
