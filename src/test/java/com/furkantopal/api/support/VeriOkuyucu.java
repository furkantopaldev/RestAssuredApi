package com.furkantopal.api.support;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Parametrik testlerin veri dosyalarini okur (src/test/resources/data/).
 * Dosyalar 4. haftadaki Postman veri dosyalariyla ayni icerikte.
 *
 * Postman'deki kuralla ayni: bir satirda sutun eksikse deger sessizce bos kabul edilmez, acik hata verilir.
 * Bilerek bos birakilan hucreler ("bos e-posta" gibi) bos metin olarak okunur.
 */
public final class VeriOkuyucu {

    private VeriOkuyucu() {
    }

    /**
     * Basit CSV okuyucu: ilk satir baslik, ayirac virgul.
     * Verilerde tirnakli alan veya alan icinde virgul yok; varsa bu okuyucu yetersiz kalir.
     */
    public static List<Map<String, String>> csv(String dosya) {
        String icerik = oku(dosya);
        String[] satirlar = icerik.replace("\r", "").split("\n");
        String[] basliklar = satirlar[0].split(",", -1);

        List<Map<String, String>> sonuc = new ArrayList<>();
        for (int i = 1; i < satirlar.length; i++) {
            if (satirlar[i].isBlank()) {
                continue;
            }
            String[] hucreler = satirlar[i].split(",", -1);
            if (hucreler.length != basliklar.length) {
                throw new IllegalStateException(dosya + " satir " + (i + 1) + ": " + basliklar.length
                        + " sutun bekleniyordu, " + hucreler.length + " bulundu");
            }
            Map<String, String> satir = new LinkedHashMap<>();
            for (int j = 0; j < basliklar.length; j++) {
                satir.put(basliklar[j].trim(), hucreler[j]);
            }
            sonuc.add(satir);
        }
        return sonuc;
    }

    /** JSON dizisi: her eleman bir veri satiri. */
    public static List<Map<String, Object>> json(String dosya) {
        try {
            return new ObjectMapper().readValue(oku(dosya), new TypeReference<>() {
            });
        } catch (IOException e) {
            throw new IllegalStateException(dosya + " JSON olarak okunamadi: " + e.getMessage(), e);
        }
    }

    /** Satirdan zorunlu alani okur; alan yoksa acik hata verir. */
    public static Object zorunlu(Map<String, ?> satir, String alan) {
        if (!satir.containsKey(alan)) {
            throw new IllegalStateException("Veri satirinda '" + alan + "' alani yok: " + satir);
        }
        return satir.get(alan);
    }

    private static String oku(String dosya) {
        String yol = "data/" + dosya;
        try (InputStream girdi = VeriOkuyucu.class.getClassLoader().getResourceAsStream(yol)) {
            if (girdi == null) {
                throw new IllegalStateException("Veri dosyasi bulunamadi: src/test/resources/" + yol);
            }
            return new String(girdi.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException(yol + " okunamadi: " + e.getMessage(), e);
        }
    }
}
