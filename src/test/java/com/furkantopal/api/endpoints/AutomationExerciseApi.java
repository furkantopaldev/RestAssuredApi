package com.furkantopal.api.endpoints;

import com.furkantopal.api.client.ApiIstemcisi;
import com.furkantopal.api.config.Config;
import io.restassured.RestAssured;
import io.restassured.http.Method;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

/**
 * Automation Exercise API endpoint islemleri.
 * Bu sinif yalnizca istegi kurar ve yaniti dondurur; dogrulama yapmaz (dogrulamalar testlerde).
 * Parametreler, 4. haftada Postman'de calisan sekliyle form-data (multipart) olarak gonderilir.
 */
public class AutomationExerciseApi {

    private final RequestSpecification temel = ApiIstemcisi.temelIstek(Config.aeBaseUrl());

    private RequestSpecification istek() {
        return RestAssured.given().spec(temel);
    }

    private RequestSpecification formIle(Map<String, String> alanlar) {
        RequestSpecification istek = istek();
        alanlar.forEach(istek::multiPart);
        return istek;
    }

    /** API 1: GET /productsList */
    public Response urunListesi() {
        return istek().get("/productsList");
    }

    /** API 3: GET /brandsList */
    public Response markaListesi() {
        return istek().get("/brandsList");
    }

    /** API 5: POST /searchProduct (search_product) */
    public Response urunAra(String aramaKelimesi) {
        return formIle(Map.of("search_product", aramaKelimesi)).post("/searchProduct");
    }

    /** API 6: POST /searchProduct, parametre olmadan */
    public Response urunAraParametresiz() {
        return istek().post("/searchProduct");
    }

    /** API 7, 8, 10: POST /verifyLogin. Yalnizca verilen alanlar gonderilir (eksik parametre testleri icin). */
    public Response girisDogrula(Map<String, String> alanlar) {
        return formIle(alanlar).post("/verifyLogin");
    }

    public Response girisDogrula(String eposta, String sifre) {
        return girisDogrula(Map.of("email", eposta, "password", sifre));
    }

    /** API 11: POST /createAccount */
    public Response hesapOlustur(Map<String, String> alanlar) {
        return formIle(alanlar).post("/createAccount");
    }

    /** API 12: DELETE /deleteAccount */
    public Response hesapSil(String eposta, String sifre) {
        return formIle(Map.of("email", eposta, "password", sifre)).delete("/deleteAccount");
    }

    /** API 13: PUT /updateAccount */
    public Response hesapGuncelle(Map<String, String> alanlar) {
        return formIle(alanlar).put("/updateAccount");
    }

    /** API 14: GET /getUserDetailByEmail */
    public Response kullaniciDetayi(String eposta) {
        return istek().queryParam("email", eposta).get("/getUserDetailByEmail");
    }

    /** Yanlis metot testleri icin: istenen metotla istenen yola istek (ornegin POST /productsList). */
    public Response metotla(Method metot, String yol) {
        return istek().request(metot, yol);
    }
}
