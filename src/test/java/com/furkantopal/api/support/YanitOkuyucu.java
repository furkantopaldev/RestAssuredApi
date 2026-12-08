package com.furkantopal.api.support;

import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;

/**
 * Yanit govdesini JSON olarak okur.
 *
 * JSON beklenen yerde JSON gelmezse (ornegin servis kesintisinde HTML sayfa) hatayi gizlemez;
 * HTTP kodu, Content-Type ve govdenin basini iceren acik bir hata verir. Boylece servis kesintisi
 * gercek bir defect'ten ayirt edilebilir.
 */
public final class YanitOkuyucu {

    private YanitOkuyucu() {
    }

    /** Govde JSON nesnesi/dizisi ile mi basliyor? (Hata yanitlari "Bad Request" gibi duz metin olabilir.) */
    public static boolean jsonMu(Response yanit) {
        String govde = yanit.asString();
        String bas = govde == null ? "" : govde.trim();
        return bas.startsWith("{") || bas.startsWith("[");
    }

    public static JsonPath json(Response yanit) {
        String govde = yanit.asString();
        String bas = govde == null ? "" : govde.trim();
        if (!jsonMu(yanit)) {
            throw new AssertionError("JSON beklenirken farkli icerik geldi (olasi servis kesintisi). "
                    + "HTTP " + yanit.getStatusCode()
                    + ", Content-Type: " + yanit.getContentType()
                    + ", govde basi: " + kisalt(bas, 200));
        }
        return new JsonPath(govde);
    }

    private static String kisalt(String metin, int sinir) {
        return metin.length() <= sinir ? metin : metin.substring(0, sinir) + "...";
    }
}
