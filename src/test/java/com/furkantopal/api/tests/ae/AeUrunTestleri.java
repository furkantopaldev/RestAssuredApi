package com.furkantopal.api.tests.ae;

import com.furkantopal.api.endpoints.AutomationExerciseApi;
import com.furkantopal.api.support.SemaDogrulama;
import com.furkantopal.api.support.YanitOkuyucu;
import io.restassured.http.Method;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

import static com.furkantopal.api.support.OrtakDogrulamalar.aeResponseCode;
import static com.furkantopal.api.support.OrtakDogrulamalar.aeSonucu;
import static com.furkantopal.api.support.OrtakDogrulamalar.httpDurumu;
import static com.furkantopal.api.support.OrtakDogrulamalar.yanitSuresiEsikAltinda;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

/**
 * Automation Exercise urun ve marka endpoint'leri. Veri olusturmaz, temizlik gerekmez.
 */
public class AeUrunTestleri {

    private static final String METOT_DESTEKLENMIYOR = "This request method is not supported.";

    private final AutomationExerciseApi ae = new AutomationExerciseApi();

    @Test(groups = {"ae", "positive"},
          description = "AE-P01: Tum urunler listelenir; her urunde id, name, price, brand ve category var")
    public void aeP01_tumUrunlerListelenir() {
        Response yanit = ae.urunListesi();

        httpDurumu(yanit, 200);
        yanitSuresiEsikAltinda(yanit);

        JsonPath json = YanitOkuyucu.json(yanit);
        aeResponseCode(json.get("responseCode"), 200);

        List<Map<String, Object>> urunler = json.getList("products");
        assertNotNull(urunler, "Yanitta products alani yok");
        assertFalse(urunler.isEmpty(), "products listesi bos");

        for (Map<String, Object> urun : urunler) {
            String tanim = "Urun: " + urun;
            assertTrue(urun.get("id") instanceof Integer, "id integer olmali. " + tanim);
            assertTrue(urun.get("name") instanceof String, "name string olmali. " + tanim);
            assertTrue(urun.get("price") instanceof String, "price string olmali. " + tanim);
            assertTrue(urun.get("brand") instanceof String, "brand string olmali. " + tanim);
            assertTrue(urun.get("category") instanceof Map, "category nesne olmali. " + tanim);
        }

        SemaDogrulama.semayaUyar(yanit, "ae-urun-listesi.json");
    }

    @Test(groups = {"ae", "positive"},
          description = "AE-P02: Tum markalar listelenir; brands bos olmayan bir dizi")
    public void aeP02_tumMarkalarListelenir() {
        Response yanit = ae.markaListesi();

        httpDurumu(yanit, 200);
        JsonPath json = YanitOkuyucu.json(yanit);
        aeResponseCode(json.get("responseCode"), 200);

        List<Object> markalar = json.getList("brands");
        assertNotNull(markalar, "Yanitta brands alani yok");
        assertFalse(markalar.isEmpty(), "brands listesi bos");
    }

    @Test(groups = {"ae", "positive"},
          description = "AE-P03: 'jeans' aramasi bilinen uc jeans urununu dondurur")
    public void aeP03_jeansAramasiBilinenUrunleriDondurur() {
        Response yanit = ae.urunAra("jeans");

        httpDurumu(yanit, 200);
        JsonPath json = YanitOkuyucu.json(yanit);
        aeResponseCode(json.get("responseCode"), 200);

        List<String> adlar = json.getList("products.name");
        assertNotNull(adlar, "Yanitta products alani yok");
        for (String beklenen : List.of("Soft Stretch Jeans", "Regular Fit Straight Jeans", "Grunt Blue Slim Fit Jeans")) {
            assertTrue(adlar.contains(beklenen), beklenen + " listede olmali. Donen adlar: " + adlar);
        }

        SemaDogrulama.semayaUyar(yanit, "ae-urun-listesi.json");
    }

    @Test(groups = {"ae", "negative"},
          description = "AE-N01: productsList'e POST desteklenmez (responseCode 405)")
    public void aeN01_urunListesineYanlisMetot() {
        aeSonucu(ae.metotla(Method.POST, "/productsList"), 405, METOT_DESTEKLENMIYOR);
    }

    @Test(groups = {"ae", "negative"},
          description = "AE-N02: brandsList'e PUT desteklenmez (responseCode 405)")
    public void aeN02_markaListesineYanlisMetot() {
        aeSonucu(ae.metotla(Method.PUT, "/brandsList"), 405, METOT_DESTEKLENMIYOR);
    }

    @Test(groups = {"ae", "negative"},
          description = "AE-N03: search_product parametresi olmadan arama (responseCode 400)")
    public void aeN03_aramaParametresiEksik() {
        aeSonucu(ae.urunAraParametresiz(), 400,
                "Bad request, search_product parameter is missing in POST request.");
    }
}
