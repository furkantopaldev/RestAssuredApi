package com.furkantopal.api.tests.rb;

import com.furkantopal.api.endpoints.RestfulBookerApi;
import com.furkantopal.api.endpoints.Yetki;
import com.furkantopal.api.support.RbOturum;
import com.furkantopal.api.support.RbRezervasyon;
import com.furkantopal.api.support.SemaDogrulama;
import com.furkantopal.api.support.TemizlikliTestTabani;
import com.furkantopal.api.support.TestVerisi;
import com.furkantopal.api.support.YanitOkuyucu;
import io.qameta.allure.Allure;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.util.List;
import java.util.Map;

import static com.furkantopal.api.support.OrtakDogrulamalar.httpDurumu;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

/**
 * Restful Booker rezervasyon testleri.
 * Her test kendi rezervasyonunu olusturur; yalnizca kendi kaydini siler (TemizlikliTestTabani).
 */
public class RbRezervasyonTestleri extends TemizlikliTestTabani {

    private final RestfulBookerApi rb = new RestfulBookerApi();

    // ---------- Pozitif ----------

    @Test(groups = {"rb", "positive"},
          description = "RB-P03: Rezervasyon ID listesi doner; her elemanda integer bookingid (+ JSON Schema)")
    public void rbP03_rezervasyonIdleriListelenir() {
        Response yanit = rb.rezervasyonIdleri();

        httpDurumu(yanit, 200);
        List<Object> idler = YanitOkuyucu.json(yanit).getList("bookingid");
        assertNotNull(idler, "Yanit bir dizi olmali");
        assertFalse(idler.isEmpty(), "Rezervasyon listesi bos");

        SemaDogrulama.semayaUyar(yanit, "rb-rezervasyon-idleri.json");
    }

    @Test(groups = {"rb", "positive"},
          description = "RB-P05: Rezervasyon olusturulur; bookingid integer, donen booking gonderilenle ayni")
    public void rbP05_rezervasyonOlusturulur() {
        Map<String, Object> govde = TestVerisi.rbRezervasyon();

        Response yanit = rb.rezervasyonOlustur(govde);
        Integer id = kayitOlustuysaTemizligeEkle(yanit, govde);

        httpDurumu(yanit, 200);
        assertNotNull(id, "Yanitta integer bookingid olmali");
        Map<String, Object> donen = YanitOkuyucu.json(yanit).getMap("booking");
        assertEquals(donen, govde, "Donen booking gonderilenle ayni olmali");
    }

    @Test(groups = {"rb", "positive"},
          description = "RB-P06: Kendi rezervasyonum ID ile getirilir; alanlar gonderilenle ayni (+ JSON Schema)")
    public void rbP06_rezervasyonIdIleGetirilir() {
        RbRezervasyon rezervasyon = RbRezervasyon.olusturVeTemizligeEkle(rb, temizlik);

        Response yanit = rb.rezervasyonGetir(rezervasyon.id());

        httpDurumu(yanit, 200);
        assertTrue(yanit.getContentType().contains("application/json"),
                "Content-Type application/json olmali; gelen: " + yanit.getContentType());
        Map<String, Object> donen = YanitOkuyucu.json(yanit).getMap("$");
        assertEquals(donen, rezervasyon.gonderilen(), "Getirilen kayit gonderilenle ayni olmali");

        SemaDogrulama.semayaUyar(yanit, "rb-rezervasyon.json");
    }

    @Test(groups = {"rb", "positive"},
          description = "RB-P07: Kendi rezervasyonum Cookie token ile PUT edilir; donen alanlar yeni degerler")
    public void rbP07_rezervasyonTokenIleGuncellenir() {
        RbRezervasyon rezervasyon = RbRezervasyon.olusturVeTemizligeEkle(rb, temizlik);
        Map<String, Object> yeni = TestVerisi.rbRezervasyon();

        Response yanit = rb.rezervasyonGuncelle(rezervasyon.id(), yeni, RbOturum.tokenYetkisi(rb));

        httpDurumu(yanit, 200);
        Map<String, Object> donen = YanitOkuyucu.json(yanit).getMap("$");
        assertEquals(donen, yeni, "Donen alanlar gonderilen yeni degerlerle ayni olmali");
    }

    // ---------- Negatif ----------

    @Test(groups = {"rb", "negative"},
          description = "RB-N03: Yetki header'i olmadan PUT reddedilir (403 Forbidden); kayit degismez")
    public void rbN03_yetkisizGuncellemeReddedilir() {
        yetkisizGuncellemeReddedilir(Yetki.yok());
    }

    @Test(groups = {"rb", "negative"},
          description = "RB-N04: Gecersiz token ile PUT reddedilir (403 Forbidden); kayit degismez")
    public void rbN04_gecersizTokenIleGuncellemeReddedilir() {
        yetkisizGuncellemeReddedilir(Yetki.token("gecersiz-bir-deger"));
    }

    @Test(groups = {"rb", "negative"},
          description = "RB-N07: Silinmis kendi rezervasyonum getirilemez (404 Not Found)")
    public void rbN07_silinmisRezervasyonBulunamaz() {
        RbRezervasyon rezervasyon = RbRezervasyon.olusturVeTemizligeEkle(rb, temizlik);
        rezervasyon.sil(rb); // on kosul: kaydi sil (temizlik tekrar silmeye calismaz)

        Response yanit = rb.rezervasyonGetir(rezervasyon.id());

        httpDurumu(yanit, 404);
        assertEquals(yanit.asString(), "Not Found", "Body");
    }

    @Test(groups = {"rb", "negative"},
          description = "RB-N08: Sayi olmayan ID ile rezervasyon getirilemez (404 Not Found)")
    public void rbN08_sayiOlmayanIdBulunamaz() {
        Response yanit = rb.rezervasyonGetir("abc");

        httpDurumu(yanit, 404);
        assertEquals(yanit.asString(), "Not Found", "Body");
    }

    @Test(groups = {"rb", "negative"},
          description = "RB-N09: firstname olmadan rezervasyon 400 ile reddedilmeli (BUG-002: 500 donuyor)")
    public void rbN09_firstnameEksikReddedilir() {
        Map<String, Object> govde = TestVerisi.rbRezervasyon();
        govde.remove("firstname");

        Response yanit = rb.rezervasyonOlustur(govde);
        Integer id = kayitOlustuysaTemizligeEkle(yanit, govde);

        SoftAssert soft = new SoftAssert();
        soft.assertEquals(yanit.getStatusCode(), 400,
                "Eksik zorunlu alan istemci hatasi (400) olmali; bkz. BUG-002. HTTP kodu");
        soft.assertNull(id, "Rezervasyon olusturulmamali (bookingid olmamali)");
        soft.assertAll();
    }

    @Test(groups = {"rb", "negative"},
          description = "RB-N10: totalprice='abc' ile rezervasyon 400 ile reddedilmeli (BUG-001: olusuyor, fiyat null)")
    public void rbN10_gecersizTotalpriceReddedilir() {
        Map<String, Object> govde = TestVerisi.rbRezervasyon();
        govde.put("totalprice", "abc");

        Response yanit = rb.rezervasyonOlustur(govde);
        Integer id = kayitOlustuysaTemizligeEkle(yanit, govde);

        // Kayit olustuysa, kalici durumu GET ile dogrula (yalnizca yanit govdesine guvenme).
        Object kaliciFiyat = null;
        if (id != null) {
            Response kalici = rb.rezervasyonGetir(id);
            kaliciFiyat = YanitOkuyucu.json(kalici).get("totalprice");
            Allure.addAttachment("BUG-001 kalici durum", "text/plain",
                    "bookingid " + id + " olustu; GET ile kalici totalprice = " + kaliciFiyat);
        }

        SoftAssert soft = new SoftAssert();
        soft.assertEquals(yanit.getStatusCode(), 400,
                "Tipe uymayan totalprice istemci hatasi (400) olmali; bkz. BUG-001. HTTP kodu");
        soft.assertNull(id, "Rezervasyon olusturulmamali (bookingid olmamali)");
        if (id != null) {
            soft.assertTrue(kaliciFiyat instanceof Number,
                    "Kayit olustuysa kalici totalprice Number olmali; GET ile gelen: " + kaliciFiyat);
        }
        soft.assertAll();
    }

    // ---------- Yardimcilar ----------

    /**
     * Ortak akis (RB-N03, RB-N04): kendi kaydimi olustur, verilen yetkiyle PUT et,
     * 403 Forbidden bekle ve GET ile kaydin degismedigini dogrula.
     */
    private void yetkisizGuncellemeReddedilir(Yetki yetki) {
        RbRezervasyon rezervasyon = RbRezervasyon.olusturVeTemizligeEkle(rb, temizlik);

        Response yanit = rb.rezervasyonGuncelle(rezervasyon.id(), TestVerisi.rbRezervasyon(), yetki);

        httpDurumu(yanit, 403);
        assertEquals(yanit.asString(), "Forbidden", "Body");

        Response kalici = rb.rezervasyonGetir(rezervasyon.id());
        httpDurumu(kalici, 200);
        Map<String, Object> kayit = YanitOkuyucu.json(kalici).getMap("$");
        assertEquals(kayit, rezervasyon.gonderilen(), "Yetkisiz istekten sonra kayit degismemeli");
    }

    /**
     * Yanitta bookingid varsa (yani kayit olustuysa) kaydi temizlige ekler ve id'yi dondurur.
     * Dogrulamalardan once cagrilir; boylece test fail olsa da kendi kaydim silinir.
     */
    private Integer kayitOlustuysaTemizligeEkle(Response yanit, Map<String, Object> govde) {
        if (!YanitOkuyucu.jsonMu(yanit)) {
            return null;
        }
        JsonPath json = YanitOkuyucu.json(yanit);
        Object id = json.get("bookingid");
        if (id instanceof Integer kayitId) {
            RbRezervasyon.kayittan(kayitId, govde, rb, temizlik);
            return kayitId;
        }
        return null;
    }
}
