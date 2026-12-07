package com.furkantopal.api.client;

import io.qameta.allure.Allure;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import io.restassured.specification.MultiPartSpecification;

import java.util.Map;

/**
 * Her istegi ve yaniti maskeleyerek konsola yazar ve Allure raporuna ek olarak koyar.
 * Istek hic gonderilemezse (zaman asimi, baglanti hatasi) bunu da loglayip hatayi yukari firlatir.
 */
public class MaskeliLogFilter implements Filter {

    private static final int KONSOL_GOVDE_SINIRI = 1500;

    @Override
    public Response filter(FilterableRequestSpecification istek,
                           FilterableResponseSpecification yanitSpec,
                           FilterContext ctx) {
        String istekMetni = istekMetni(istek);
        String baslik = istek.getMethod() + " " + istek.getURI();

        Response yanit;
        try {
            yanit = ctx.next(istek, yanitSpec);
        } catch (RuntimeException e) {
            System.out.println("[HTTP] " + baslik + " -> ISTEK BASARISIZ: " + e);
            Allure.addAttachment("Istek (maskeli): " + baslik, "text/plain", istekMetni);
            Allure.addAttachment("Istek hatasi", "text/plain", e.toString());
            throw e;
        }

        String yanitMetni = yanitMetni(yanit);
        System.out.println("[HTTP] " + baslik + " -> " + yanit.getStatusCode()
                + " (" + yanit.getTime() + " ms)");
        System.out.println(kisalt(yanitMetni, KONSOL_GOVDE_SINIRI));

        Allure.addAttachment("Istek (maskeli): " + baslik, "text/plain", istekMetni);
        Allure.addAttachment("Yanit (maskeli): HTTP " + yanit.getStatusCode(), "text/plain", yanitMetni);
        return yanit;
    }

    private static String istekMetni(FilterableRequestSpecification istek) {
        StringBuilder sb = new StringBuilder();
        sb.append(istek.getMethod()).append(' ').append(istek.getURI()).append('\n');
        istek.getHeaders().forEach(h ->
                sb.append(h.getName()).append(": ").append(Maskeleme.header(h.getName(), h.getValue())).append('\n'));
        for (Map.Entry<String, String> e : istek.getFormParams().entrySet()) {
            sb.append("form ").append(e.getKey()).append(" = ")
              .append(Maskeleme.alan(e.getKey(), e.getValue())).append('\n');
        }
        for (MultiPartSpecification p : istek.getMultiPartParams()) {
            sb.append("multipart ").append(p.getControlName()).append(" = ")
              .append(Maskeleme.alan(p.getControlName(), String.valueOf(p.getContent()))).append('\n');
        }
        Object govde = istek.getBody();
        if (govde != null) {
            sb.append('\n').append(Maskeleme.metin(String.valueOf(govde)));
        }
        return sb.toString();
    }

    private static String yanitMetni(Response yanit) {
        StringBuilder sb = new StringBuilder();
        sb.append("HTTP ").append(yanit.getStatusCode()).append(" (").append(yanit.getTime()).append(" ms)\n");
        yanit.getHeaders().forEach(h ->
                sb.append(h.getName()).append(": ").append(Maskeleme.header(h.getName(), h.getValue())).append('\n'));
        sb.append('\n').append(Maskeleme.metin(yanit.asString()));
        return sb.toString();
    }

    private static String kisalt(String metin, int sinir) {
        if (metin == null || metin.length() <= sinir) {
            return metin;
        }
        return metin.substring(0, sinir) + "\n... (" + (metin.length() - sinir) + " karakter kisaltildi)";
    }
}
