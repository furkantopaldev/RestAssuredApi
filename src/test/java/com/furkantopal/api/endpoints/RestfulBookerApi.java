package com.furkantopal.api.endpoints;

import com.furkantopal.api.client.ApiIstemcisi;
import com.furkantopal.api.config.Config;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

/**
 * Restful Booker API endpoint islemleri.
 * Bu sinif yalnizca istegi kurar ve yaniti dondurur; dogrulama yapmaz.
 * Gun 3-4'te rezervasyon islemleri (GET, POST, PUT, PATCH, DELETE) eklenecek.
 */
public class RestfulBookerApi {

    private final RequestSpecification temel = ApiIstemcisi.temelIstek(Config.rbBaseUrl());

    private RequestSpecification istek() {
        return RestAssured.given().spec(temel);
    }

    /** HealthCheck: GET /ping */
    public Response ping() {
        return istek().get("/ping");
    }

    /** CreateToken: POST /auth */
    public Response tokenAl(String kullaniciAdi, String sifre) {
        return istek()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(Map.of("username", kullaniciAdi, "password", sifre))
                .post("/auth");
    }
}
