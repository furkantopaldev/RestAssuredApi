package com.furkantopal.api.support;

import com.furkantopal.api.endpoints.RestfulBookerApi;
import io.restassured.response.Response;

import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;

/**
 * Testin kendi olusturdugu Restful Booker rezervasyonu.
 * Yalnizca bu sekilde olusturulan (yani bize ait) kayitlar silinir; baskasinin kaydina dokunulmaz.
 */
public final class RbRezervasyon {

    private final int id;
    private final Map<String, Object> gonderilen;
    private boolean silindi;

    private RbRezervasyon(int id, Map<String, Object> gonderilen) {
        this.id = id;
        this.gonderilen = gonderilen;
    }

    public int id() {
        return id;
    }

    public Map<String, Object> gonderilen() {
        return gonderilen;
    }

    /** On kosul: dinamik verili rezervasyon olusturur, silme islemini temizlik listesine ekler. */
    public static RbRezervasyon olusturVeTemizligeEkle(RestfulBookerApi rb, Temizlik temizlik) {
        Map<String, Object> govde = TestVerisi.rbRezervasyon();
        Response yanit = rb.rezervasyonOlustur(govde);
        assertEquals(yanit.getStatusCode(), 200, "On kosul: rezervasyon olusturulamadi (HTTP kodu)");
        Integer id = YanitOkuyucu.json(yanit).get("bookingid");
        assertNotNull(id, "On kosul: yanitta bookingid yok");

        RbRezervasyon rezervasyon = new RbRezervasyon(id, govde);
        rezervasyon.temizligeEkle(rb, temizlik);
        return rezervasyon;
    }

    /** Test icinde (ornegin hatali veriyle) olusmus kendi kaydimizi temizlige eklemek icin. */
    public static RbRezervasyon kayittan(int id, Map<String, Object> gonderilen, RestfulBookerApi rb, Temizlik temizlik) {
        RbRezervasyon rezervasyon = new RbRezervasyon(id, gonderilen);
        rezervasyon.temizligeEkle(rb, temizlik);
        return rezervasyon;
    }

    private void temizligeEkle(RestfulBookerApi rb, Temizlik temizlik) {
        temizlik.ekle("RB rezervasyonunu sil: " + id, () -> {
            if (!silindi) {
                sil(rb);
            }
        });
    }

    /** Kaydi siler ve silindigini dogrular (dokumana gore 201 Created). */
    public void sil(RestfulBookerApi rb) {
        Response yanit = rb.rezervasyonSil(id, RbOturum.tokenYetkisi(rb));
        assertEquals(yanit.getStatusCode(), 201, "Rezervasyon " + id + " silinemedi");
        silindi = true;
    }
}
