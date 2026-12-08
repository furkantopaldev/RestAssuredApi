package com.furkantopal.api.support;

import com.furkantopal.api.config.Config;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

/**
 * Bircok testte tekrar eden dogrulamalar.
 */
public final class OrtakDogrulamalar {

    private OrtakDogrulamalar() {
    }

    public static void httpDurumu(Response yanit, int beklenen) {
        assertEquals(yanit.getStatusCode(), beklenen, "HTTP durum kodu");
    }

    /** Yanit suresi esigi bir test varsayimidir (config: responseTimeLimitMs). */
    public static void yanitSuresiEsikAltinda(Response yanit) {
        int esik = Config.responseTimeLimitMs();
        assertTrue(yanit.getTime() < esik,
                "Yanit suresi " + yanit.getTime() + " ms; esik " + esik + " ms (test varsayimi)");
    }

    /** Automation Exercise sonucu body'deki responseCode alaninda bildirir (G-01); HTTP kodundan ayri dogrulanir. */
    public static void aeResponseCode(Object responseCode, int beklenen) {
        assertNotNull(responseCode, "Yanitta responseCode alani yok");
        assertEquals(responseCode, beklenen, "Body'deki responseCode");
    }

    /**
     * Automation Exercise sonucunu tam olarak dogrular: HTTP 200 (G-01), body'deki responseCode ve mesaj.
     * JSON okunan govdeyi dondurur.
     */
    public static JsonPath aeSonucu(Response yanit, int beklenenKod, String beklenenMesaj) {
        httpDurumu(yanit, 200);
        JsonPath json = YanitOkuyucu.json(yanit);
        aeResponseCode(json.get("responseCode"), beklenenKod);
        assertEquals(json.get("message"), beklenenMesaj, "Body'deki message");
        return json;
    }
}
