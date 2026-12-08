package com.furkantopal.api.support;

import com.furkantopal.api.config.Config;
import com.furkantopal.api.endpoints.RestfulBookerApi;
import com.furkantopal.api.endpoints.Yetki;
import io.restassured.response.Response;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;

/**
 * Restful Booker token'ini bir kez alir ve kosu boyunca kullanir.
 * Kullanici adi ve sifre yalnizca ortam degiskenlerinden okunur (RB_USERNAME, RB_PASSWORD).
 */
public final class RbOturum {

    private static String token;

    private RbOturum() {
    }

    public static synchronized Yetki tokenYetkisi(RestfulBookerApi rb) {
        if (token == null) {
            Response yanit = rb.tokenAl(Config.gizli("RB_USERNAME"), Config.gizli("RB_PASSWORD"));
            assertEquals(yanit.getStatusCode(), 200, "On kosul: token alinamadi (HTTP kodu)");
            String alinan = YanitOkuyucu.json(yanit).get("token");
            assertNotNull(alinan, "On kosul: token alinamadi. RB_USERNAME / RB_PASSWORD degerlerini kontrol et.");
            token = alinan;
        }
        return Yetki.token(token);
    }
}
