package com.furkantopal.api.support;

import org.testng.annotations.AfterMethod;

/**
 * Veri olusturan testlerin taban sinifi.
 *
 * Test, olusturdugu her kayit icin {@code temizlik.ekle(...)} ile bir silme islemi kaydeder.
 * {@code alwaysRun = true} sayesinde temizlik, test fail olsa da calisir.
 * Temizlik hatasi ayri bir "yapilandirma hatasi" olarak raporlanir; asil test hatasini gizlemez.
 * (testng.xml'de configfailurepolicy="continue": bir temizlik hatasi sonraki testleri atlatmaz.)
 */
public abstract class TemizlikliTestTabani {

    protected final Temizlik temizlik = new Temizlik();

    @AfterMethod(alwaysRun = true, description = "Test verisi temizligi")
    public void testVerisiniTemizle() {
        temizlik.calistir();
    }
}
