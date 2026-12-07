package com.furkantopal.api.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

/**
 * Merkezi yapilandirma.
 *
 * - Ortam profili -Denv=... ile secilir (varsayilan: test). Dosya: src/test/resources/config/&lt;env&gt;.properties
 * - Hassas bilgiler (kullanici adi, sifre) dosyada TUTULMAZ; ortam degiskenlerinden okunur.
 * - Eksik bir ayar varsayilan degerle doldurulmaz; acik bir hata mesajiyla durdurulur.
 */
public final class Config {

    private static final String ORTAM = System.getProperty("env", "test");
    private static final Properties AYARLAR = yukle(ORTAM);

    private Config() {
    }

    private static Properties yukle(String ortam) {
        String dosya = "config/" + ortam + ".properties";
        Properties p = new Properties();
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream(dosya)) {
            if (in == null) {
                throw new IllegalStateException("Yapilandirma dosyasi bulunamadi: " + dosya
                        + " (secilen profil: -Denv=" + ortam + ")");
            }
            p.load(in);
        } catch (IOException e) {
            throw new UncheckedIOException("Yapilandirma dosyasi okunamadi: " + dosya, e);
        }
        return p;
    }

    public static String ortam() {
        return ORTAM;
    }

    public static String get(String anahtar) {
        String deger = AYARLAR.getProperty(anahtar);
        if (deger == null || deger.isBlank()) {
            throw new IllegalStateException("Yapilandirmada anahtar yok veya bos: " + anahtar
                    + " (profil: " + ORTAM + ")");
        }
        return deger.trim();
    }

    public static int getInt(String anahtar) {
        String deger = get(anahtar);
        try {
            return Integer.parseInt(deger);
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Yapilandirmadaki deger sayi degil: " + anahtar + "=" + deger, e);
        }
    }

    public static String aeBaseUrl() {
        return get("ae.baseUrl");
    }

    public static String rbBaseUrl() {
        return get("rb.baseUrl");
    }

    public static int httpTimeoutMs() {
        return getInt("http.timeoutMs");
    }

    public static int responseTimeLimitMs() {
        return getInt("responseTimeLimitMs");
    }

    /** Hassas bilgiyi ortam degiskeninden okur; yoksa acik hata verir. */
    public static String gizli(String ortamDegiskeni) {
        String deger = System.getenv(ortamDegiskeni);
        if (deger == null || deger.isBlank()) {
            throw new IllegalStateException("Ortam degiskeni tanimli degil: " + ortamDegiskeni
                    + ". README'deki 'Ortam ayarlari' bolumune bakin.");
        }
        return deger;
    }
}
