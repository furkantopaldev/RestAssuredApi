package com.furkantopal.api.tests.ae;

import com.furkantopal.api.endpoints.AutomationExerciseApi;
import com.furkantopal.api.support.AeKullanici;
import com.furkantopal.api.support.TemizlikliTestTabani;
import com.furkantopal.api.support.TestVerisi;
import com.furkantopal.api.support.YanitOkuyucu;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.Map;

import static com.furkantopal.api.support.OrtakDogrulamalar.aeResponseCode;
import static com.furkantopal.api.support.OrtakDogrulamalar.aeSonucu;
import static com.furkantopal.api.support.OrtakDogrulamalar.httpDurumu;
import static org.testng.Assert.assertEquals;

/**
 * Automation Exercise hesap endpoint'leri.
 * Her test kendi kullanicisini olusturur ve silme islemini temizlik listesine ekler;
 * temizlik test fail olsa da calisir (TemizlikliTestTabani).
 */
public class AeHesapTestleri extends TemizlikliTestTabani {

    private static final String USER_NOT_FOUND = "User not found!";

    private final AutomationExerciseApi ae = new AutomationExerciseApi();

    @Test(groups = {"ae", "positive"},
          description = "AE-P06: Yeni kullanici olusturulur (responseCode 201, User created!)")
    public void aeP06_kullaniciOlusturulur() {
        AeKullanici kullanici = AeKullanici.yeni();

        Response yanit = ae.hesapOlustur(kullanici.alanlar());
        JsonPath json = YanitOkuyucu.json(yanit);

        // Kayit olustuysa, dogrulamalardan biri fail olsa bile silinsin diye temizlik hemen eklenir.
        if (Integer.valueOf(201).equals(json.get("responseCode"))) {
            temizlik.ekle("AE kullanicisini sil: " + kullanici.eposta(), () -> kullanici.sil(ae));
        }

        aeSonucu(yanit, 201, "User created!");
    }

    @Test(groups = {"ae", "positive"},
          description = "AE-P07: Kayitli kullanicinin e-posta ve sifresi dogrulanir (User exists!)")
    public void aeP07_kayitliKullaniciGirisDogrulanir() {
        AeKullanici kullanici = AeKullanici.olusturVeTemizligeEkle(ae, temizlik);

        aeSonucu(ae.girisDogrula(kullanici.eposta(), kullanici.sifre()), 200, "User exists!");
    }

    @Test(groups = {"ae", "positive"},
          description = "AE-P08: E-postaya gore kullanici detayi doner; e-posta ve ad gonderilenle ayni")
    public void aeP08_kullaniciDetayiDoner() {
        AeKullanici kullanici = AeKullanici.olusturVeTemizligeEkle(ae, temizlik);

        Response yanit = ae.kullaniciDetayi(kullanici.eposta());

        httpDurumu(yanit, 200);
        JsonPath json = YanitOkuyucu.json(yanit);
        aeResponseCode(json.get("responseCode"), 200);
        assertEquals(json.getString("user.email"), kullanici.eposta(), "user.email");
        assertEquals(json.getString("user.name"), kullanici.ad(), "user.name");
    }

    @Test(groups = {"ae", "negative"},
          description = "AE-N05: verifyLogin'e yalnizca password gonderilir (responseCode 400)")
    public void aeN05_girisDogrulamadaEpostaEksik() {
        aeSonucu(ae.girisDogrula(Map.of("password", "Test." + TestVerisi.benzersizEk())), 400,
                "Bad request, email or password parameter is missing in POST request.");
    }

    @Test(groups = {"ae", "negative"},
          description = "AE-N08: Kayitli olmayan e-postayla giris dogrulama (User not found!)")
    public void aeN08_kayitliOlmayanKullanici() {
        String kayitsizEposta = TestVerisi.benzersizEposta("kayitsiz");

        aeSonucu(ae.girisDogrula(kayitsizEposta, "Test." + TestVerisi.benzersizEk()), 404, USER_NOT_FOUND);
    }

    @Test(groups = {"ae", "negative"},
          description = "AE-N10: Ayni e-postayla ikinci kayit reddedilir (Email already exists!)")
    public void aeN10_ayniEpostaIleIkinciKayit() {
        AeKullanici kullanici = AeKullanici.olusturVeTemizligeEkle(ae, temizlik);

        aeSonucu(ae.hesapOlustur(kullanici.alanlar()), 400, "Email already exists!");
    }
}
