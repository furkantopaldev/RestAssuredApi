package com.furkantopal.api.endpoints;

import com.furkantopal.api.client.ApiIstemcisi;
import com.furkantopal.api.config.Config;
import io.restassured.RestAssured;
import io.restassured.http.Method;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

/**
 * Automation Exercise API endpoint islemleri.
 * Bu sinif yalnizca istegi kurar ve yaniti dondurur; dogrulama yapmaz (dogrulamalar testlerde).
 * Gun 3'te diger endpoint'ler (arama, giris, hesap islemleri) eklenecek.
 */
public class AutomationExerciseApi {

    private final RequestSpecification temel = ApiIstemcisi.temelIstek(Config.aeBaseUrl());

    private RequestSpecification istek() {
        return RestAssured.given().spec(temel);
    }

    /** API 1: GET /productsList */
    public Response urunListesi() {
        return istek().get("/productsList");
    }

    /** API 3: GET /brandsList */
    public Response markaListesi() {
        return istek().get("/brandsList");
    }

    /** Yanlis metot testleri icin: istenen metotla istenen yola istek (ornegin POST /productsList). */
    public Response metotla(Method metot, String yol) {
        return istek().request(metot, yol);
    }
}
