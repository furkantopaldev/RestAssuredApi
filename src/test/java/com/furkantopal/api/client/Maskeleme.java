package com.furkantopal.api.client;

import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Loglarda ve raporlarda token ile sifrelerin gorunmemesi icin maskeleme kurallari.
 */
public final class Maskeleme {

    public static final String MASKE = "****";

    private static final Set<String> HASSAS_ALANLAR = Set.of("password", "token");
    private static final Set<String> HASSAS_HEADERLAR = Set.of("authorization", "cookie", "set-cookie");

    /** JSON metninde "password": "..." ve "token": "..." degerlerini bulur. */
    private static final Pattern JSON_ALANI = Pattern.compile(
            "(\"(?:password|token)\"\\s*:\\s*\")([^\"]*)(\")", Pattern.CASE_INSENSITIVE);

    private Maskeleme() {
    }

    public static String metin(String metin) {
        if (metin == null) {
            return null;
        }
        return JSON_ALANI.matcher(metin).replaceAll("$1" + MASKE + "$3");
    }

    public static String header(String ad, String deger) {
        return HASSAS_HEADERLAR.contains(ad.toLowerCase(Locale.ROOT)) ? MASKE : deger;
    }

    public static String alan(String ad, String deger) {
        return HASSAS_ALANLAR.contains(ad.toLowerCase(Locale.ROOT)) ? MASKE : deger;
    }
}
