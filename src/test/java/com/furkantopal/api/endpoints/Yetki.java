package com.furkantopal.api.endpoints;

import io.restassured.specification.RequestSpecification;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.function.UnaryOperator;

/**
 * Restful Booker'da guncelleme/silme isteklerine eklenecek yetki bilgisi.
 *
 * Token ve Basic Auth header olarak eklenir; MaskeliLogFilter "Cookie" ve "Authorization"
 * header'larini maskeledigi icin loglarda gercek deger gorunmez.
 */
public final class Yetki {

    private final String ad;
    private final UnaryOperator<RequestSpecification> uygulayici;

    private Yetki(String ad, UnaryOperator<RequestSpecification> uygulayici) {
        this.ad = ad;
        this.uygulayici = uygulayici;
    }

    /** Cookie: token=... (dokumandaki birinci yontem). Gecersiz token testleri icin de kullanilir. */
    public static Yetki token(String token) {
        return new Yetki("Cookie token", s -> s.header("Cookie", "token=" + token));
    }

    /** Authorization: Basic ... (dokumandaki ikinci yontem). */
    public static Yetki basic(String kullaniciAdi, String sifre) {
        String kodlu = Base64.getEncoder()
                .encodeToString((kullaniciAdi + ":" + sifre).getBytes(StandardCharsets.UTF_8));
        return new Yetki("Basic Auth", s -> s.header("Authorization", "Basic " + kodlu));
    }

    /** Hic yetki header'i gonderilmez (yetkisiz istek testleri). */
    public static Yetki yok() {
        return new Yetki("Yetkisiz", s -> s);
    }

    RequestSpecification uygula(RequestSpecification istek) {
        return uygulayici.apply(istek);
    }

    @Override
    public String toString() {
        return ad;
    }
}
