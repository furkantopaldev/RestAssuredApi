package com.furkantopal.api.tests.rb;

import com.furkantopal.api.config.Config;
import com.furkantopal.api.endpoints.RestfulBookerApi;
import com.furkantopal.api.support.YanitOkuyucu;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static com.furkantopal.api.support.OrtakDogrulamalar.httpDurumu;
import static com.furkantopal.api.support.OrtakDogrulamalar.yanitSuresiEsikAltinda;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

public class RbTemelTestler {

    private final RestfulBookerApi rb = new RestfulBookerApi();

    @Test(groups = {"rb", "positive"},
          description = "RB-P01: Health check 201 Created doner (dokumana gore)")
    public void rbP01_pingCalisiyor() {
        Response yanit = rb.ping();

        httpDurumu(yanit, 201);
        yanitSuresiEsikAltinda(yanit);
        assertEquals(yanit.asString(), "Created", "Body");
    }

    @Test(groups = {"rb", "positive"},
          description = "RB-P02: Gecerli kullanici bilgileriyle token alinir")
    public void rbP02_tokenAlinir() {
        Response yanit = rb.tokenAl(Config.gizli("RB_USERNAME"), Config.gizli("RB_PASSWORD"));

        httpDurumu(yanit, 200);
        yanitSuresiEsikAltinda(yanit);
        assertTrue(yanit.getContentType().contains("application/json"),
                "Content-Type application/json olmali; gelen: " + yanit.getContentType());

        String token = YanitOkuyucu.json(yanit).get("token");
        assertNotNull(token, "Yanitta token alani yok");
        assertFalse(token.isBlank(), "token bos");
    }
}
