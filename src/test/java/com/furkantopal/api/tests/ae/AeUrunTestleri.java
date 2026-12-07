package com.furkantopal.api.tests.ae;

import com.furkantopal.api.endpoints.AutomationExerciseApi;
import com.furkantopal.api.support.YanitOkuyucu;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

import static com.furkantopal.api.support.OrtakDogrulamalar.aeResponseCode;
import static com.furkantopal.api.support.OrtakDogrulamalar.httpDurumu;
import static com.furkantopal.api.support.OrtakDogrulamalar.yanitSuresiEsikAltinda;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

public class AeUrunTestleri {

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
    }
}
