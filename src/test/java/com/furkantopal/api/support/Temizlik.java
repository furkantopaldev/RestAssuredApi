package com.furkantopal.api.support;

import io.qameta.allure.Allure;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Bir testin olusturdugu verileri temizleme islemlerini tutar.
 *
 * - Islemler eklendigi sirayla degil, ters sirada (son eklenen once) calisir.
 * - Bir islem hata verse bile digerleri calismaya devam eder.
 * - Hatalar gizlenmez: konsola ve Allure'a yazilir, sonunda toplu bir AssertionError firlatilir.
 */
public class Temizlik {

    private final Deque<Islem> islemler = new ArrayDeque<>();

    public void ekle(String aciklama, Runnable islem) {
        islemler.push(new Islem(aciklama, islem));
    }

    public void calistir() {
        List<String> hatalar = new ArrayList<>();
        AssertionError ozet = null;

        while (!islemler.isEmpty()) {
            Islem islem = islemler.pop();
            try {
                islem.calistir.run();
                System.out.println("[TEMIZLIK] Tamam: " + islem.aciklama);
            } catch (Throwable hata) {
                String mesaj = islem.aciklama + " -> " + hata;
                hatalar.add(mesaj);
                System.out.println("[TEMIZLIK] BASARISIZ: " + mesaj);
                if (ozet == null) {
                    ozet = new AssertionError("Temizlik basarisiz");
                }
                ozet.addSuppressed(hata);
            }
        }

        if (ozet != null) {
            String rapor = String.join("\n", hatalar);
            Allure.addAttachment("Temizlik hatalari", "text/plain", rapor);
            AssertionError sonuc = new AssertionError("Temizlik basarisiz:\n" + rapor);
            for (Throwable t : ozet.getSuppressed()) {
                sonuc.addSuppressed(t);
            }
            throw sonuc;
        }
    }

    private record Islem(String aciklama, Runnable calistir) {
    }
}
