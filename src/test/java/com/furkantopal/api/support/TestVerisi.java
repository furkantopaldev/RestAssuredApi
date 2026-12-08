package com.furkantopal.api.support;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Her kosuda benzersiz test verisi uretir. Sabit e-posta veya sabit ID kullanilmaz.
 */
public final class TestVerisi {

    private static final AtomicInteger SAYAC = new AtomicInteger();

    private TestVerisi() {
    }

    /** Zaman damgasi + sayac: ayni milisaniyede uretilen iki deger de farkli olur. */
    public static String benzersizEk() {
        return System.currentTimeMillis() + "" + SAYAC.incrementAndGet();
    }

    /** example.com test icin ayrilmis alan adidir; gercek birine e-posta gitmez. */
    public static String benzersizEposta(String onek) {
        return onek + "." + benzersizEk() + "@example.com";
    }

    public static String rastgeleMetin(int uzunluk) {
        String harfler = "abcdefghijklmnopqrstuvwxyz";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < uzunluk; i++) {
            sb.append(harfler.charAt(ThreadLocalRandom.current().nextInt(harfler.length())));
        }
        return sb.toString();
    }

    /** Automation Exercise createAccount / updateAccount alanlari. */
    public static Map<String, String> aeKullaniciAlanlari(String eposta, String sifre, String ad) {
        Map<String, String> alanlar = new LinkedHashMap<>();
        alanlar.put("name", ad);
        alanlar.put("email", eposta);
        alanlar.put("password", sifre);
        alanlar.put("title", "Mr");
        alanlar.put("birth_date", "10");
        alanlar.put("birth_month", "May");
        alanlar.put("birth_year", "1995");
        alanlar.put("firstname", "Furkan");
        alanlar.put("lastname", "Test");
        alanlar.put("company", "Testinium");
        alanlar.put("address1", "Test Sokak 1");
        alanlar.put("address2", "Daire 2");
        alanlar.put("country", "India");
        alanlar.put("zipcode", "34000");
        alanlar.put("state", "Istanbul");
        alanlar.put("city", "Istanbul");
        alanlar.put("mobile_number", "5551234567");
        return alanlar;
    }

    /** Restful Booker CreateBooking govdesi: dinamik ad, fiyat ve tarih. */
    public static Map<String, Object> rbRezervasyon() {
        Map<String, Object> tarihler = new LinkedHashMap<>();
        tarihler.put("checkin", LocalDate.now().plusDays(1).toString());
        tarihler.put("checkout", LocalDate.now().plusDays(3).toString());

        Map<String, Object> rezervasyon = new LinkedHashMap<>();
        rezervasyon.put("firstname", "Furkan" + rastgeleMetin(4));
        rezervasyon.put("lastname", "Test" + benzersizEk());
        rezervasyon.put("totalprice", ThreadLocalRandom.current().nextInt(100, 1000));
        rezervasyon.put("depositpaid", true);
        rezervasyon.put("bookingdates", tarihler);
        rezervasyon.put("additionalneeds", "Breakfast");
        return rezervasyon;
    }
}
