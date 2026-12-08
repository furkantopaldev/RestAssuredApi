package com.furkantopal.api.endpoints;

import com.furkantopal.api.client.ApiIstemcisi;
import com.furkantopal.api.config.Config;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

/**
 * Restful Booker API endpoint islemleri.
 * Bu sinif yalnizca istegi kurar ve yaniti dondurur; dogrulama yapmaz.
 */
public class RestfulBookerApi {

    private final RequestSpecification temel = ApiIstemcisi.temelIstek(Config.rbBaseUrl());

    private RequestSpecification istek() {
        return RestAssured.given().spec(temel);
    }

    /**
     * Accept degeri bilerek duz metin "application/json" verilir.
     * RestAssured'in ContentType.JSON sabiti Accept'e birden fazla tip yazar
     * ("application/json, application/javascript, text/javascript, text/json");
     * 8 Aralik kosusunda bu degerle POST /booking 418 dondu; Postman'de duz "application/json" ile 200 alinmisti.
     */
    private static final String JSON = "application/json";

    private RequestSpecification jsonIstek() {
        return istek().contentType(JSON).accept(JSON);
    }

    /** HealthCheck: GET /ping */
    public Response ping() {
        return istek().get("/ping");
    }

    /** CreateToken: POST /auth */
    public Response tokenAl(String kullaniciAdi, String sifre) {
        return jsonIstek()
                .body(Map.of("username", kullaniciAdi, "password", sifre))
                .post("/auth");
    }

    /** GetBookingIds: GET /booking */
    public Response rezervasyonIdleri() {
        return istek().accept(JSON).get("/booking");
    }

    /** CreateBooking: POST /booking */
    public Response rezervasyonOlustur(Object govde) {
        return jsonIstek().body(govde).post("/booking");
    }

    /** GetBooking: GET /booking/{id}. Id String alinir; sayi olmayan id testleri (RB-N08) icin. */
    public Response rezervasyonGetir(Object id) {
        return istek().accept(JSON).get("/booking/{id}", id);
    }

    /** UpdateBooking: PUT /booking/{id} */
    public Response rezervasyonGuncelle(Object id, Object govde, Yetki yetki) {
        return yetki.uygula(jsonIstek()).body(govde).put("/booking/{id}", id);
    }

    /** PartialUpdateBooking: PATCH /booking/{id} */
    public Response rezervasyonKismiGuncelle(Object id, Object govde, Yetki yetki) {
        return yetki.uygula(jsonIstek()).body(govde).patch("/booking/{id}", id);
    }

    /** DeleteBooking: DELETE /booking/{id} */
    public Response rezervasyonSil(Object id, Yetki yetki) {
        return yetki.uygula(istek()).delete("/booking/{id}", id);
    }
}
