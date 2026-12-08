package com.furkantopal.api.tests.ae;

import com.furkantopal.api.endpoints.AutomationExerciseApi;
import com.furkantopal.api.support.AeKullanici;
import com.furkantopal.api.support.Temizlik;
import com.furkantopal.api.support.VeriOkuyucu;
import com.furkantopal.api.support.YanitOkuyucu;
import io.qameta.allure.Allure;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

import static com.furkantopal.api.support.OrtakDogrulamalar.aeResponseCode;
import static com.furkantopal.api.support.OrtakDogrulamalar.aeSonucu;
import static com.furkantopal.api.support.OrtakDogrulamalar.httpDurumu;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;

/**
 * Parametrik (veri gudumlu) testler. 4. haftadaki DD-01 ve DD-02'nin karsiligi.
 *
 * DD-01 (dd-login.csv, 6 satir): Sinif basinda bir kullanici olusturulur; CSV'deki
 * <GECERLI_EMAIL> ve <GECERLI_SIFRE> yer tutuculari bu kullanicinin bilgileriyle degistirilir.
 * Sinif sonunda kullanici silinir ve silindigi verifyLogin ile dogrulanir (alwaysRun: testler fail olsa da).
 *
 * DD-02 (dd-search.json, 5 satir).
 *
 * Satirlar beklenen sonuca gore iki metoda ayrilir; boylece positive / negative gruplari dogru olur.
 */
public class AeParametrikTestler {

    private static final String GECERLI_EMAIL = "<GECERLI_EMAIL>";
    private static final String GECERLI_SIFRE = "<GECERLI_SIFRE>";

    private final AutomationExerciseApi ae = new AutomationExerciseApi();
    private final Temizlik sinifTemizligi = new Temizlik();
    private AeKullanici kullanici;

    // alwaysRun: -Dgroups=positive / negative ile kosuda da calissin (gruba ait olmayan config metotlari
    // grup filtresinde varsayilan olarak atlanir; o zaman DD-01 kullanicisi olusmazdi).
    @BeforeClass(alwaysRun = true, description = "DD-01 on kosulu: giris testleri icin kullanici olustur")
    public void kullaniciOlustur() {
        AeKullanici yeni = AeKullanici.yeni();
        Object kod = YanitOkuyucu.json(ae.hesapOlustur(yeni.alanlar())).get("responseCode");
        assertEquals(kod, 201, "On kosul: DD-01 kullanicisi olusturulamadi");
        kullanici = yeni;

        // Silme ve silindiginin dogrulanmasi tek temizlik adimi: once sil, sonra giris denemesi 404 donmeli.
        sinifTemizligi.ekle("DD-01 kullanicisini sil ve silindigini dogrula: " + yeni.eposta(), () -> {
            yeni.sil(ae);
            aeSonucu(ae.girisDogrula(yeni.eposta(), yeni.sifre()), 404, "User not found!");
        });
    }

    @AfterClass(alwaysRun = true, description = "DD-01 temizligi: kullaniciyi sil ve silindigini dogrula")
    public void kullaniciyiSil() {
        sinifTemizligi.calistir();
    }

    /**
     * Allure'da her kombinasyonun liste satirinda kendi adiyla gorunmesi icin (odev: "her kombinasyon
     * raporda ayirt edilebilmeli"). Varsayilan olarak tum satirlar ayni metot aciklamasiyla gorunuyordu;
     * senaryo yalnizca detaydaki parametrelerde (arg0) okunabiliyordu.
     */
    private static void raporAdiniBelirle(String ad) {
        Allure.getLifecycle().updateTestCase(test -> test.setName(ad));
    }

    // ---------- DD-01: verifyLogin ----------

    @DataProvider(name = "basariliGiris")
    public Object[][] basariliGiris() {
        return girisSatirlari("basarili");
    }

    @DataProvider(name = "basarisizGiris")
    public Object[][] basarisizGiris() {
        return girisSatirlari("basarisiz");
    }

    @Test(dataProvider = "basariliGiris", groups = {"ae", "positive", "parametric"},
          description = "DD-01: verifyLogin, beklenen sonucu basarili olan satirlar (dd-login.csv)")
    public void dd01_girisBasarili(String senaryo, Map<String, String> satir) {
        girisSatiriniDogrula(senaryo, satir);
    }

    @Test(dataProvider = "basarisizGiris", groups = {"ae", "negative", "parametric"},
          description = "DD-01: verifyLogin, beklenen sonucu basarisiz olan satirlar (dd-login.csv)")
    public void dd01_girisBasarisiz(String senaryo, Map<String, String> satir) {
        girisSatiriniDogrula(senaryo, satir);
    }

    private void girisSatiriniDogrula(String senaryo, Map<String, String> satir) {
        raporAdiniBelirle("DD-01 [" + senaryo + "]: verifyLogin");
        // Form alanlarinin ikisi de her satirda gonderilir; bos hucre bos deger olarak gider (Postman'deki gibi).
        String eposta = yerTutucuDoldur((String) VeriOkuyucu.zorunlu(satir, "email"));
        String sifre = yerTutucuDoldur((String) VeriOkuyucu.zorunlu(satir, "password"));
        int beklenenKod = Integer.parseInt((String) VeriOkuyucu.zorunlu(satir, "beklenenKod"));
        String beklenenMesaj = (String) VeriOkuyucu.zorunlu(satir, "beklenenMesaj");

        aeSonucu(ae.girisDogrula(Map.of("email", eposta, "password", sifre)), beklenenKod, beklenenMesaj);
    }

    private Object[][] girisSatirlari(String beklenenSonuc) {
        return VeriOkuyucu.csv("dd-login.csv").stream()
                .filter(s -> beklenenSonuc.equals(VeriOkuyucu.zorunlu(s, "beklenenSonuc")))
                .map(s -> new Object[]{s.get("senaryo"), s})
                .toArray(Object[][]::new);
    }

    private String yerTutucuDoldur(String deger) {
        return deger
                .replace(GECERLI_EMAIL, kullanici.eposta())
                .replace(GECERLI_SIFRE, kullanici.sifre());
    }

    // ---------- DD-02: searchProduct ----------

    @DataProvider(name = "sonucluArama")
    public Object[][] sonucluArama() {
        return aramaSatirlari(false);
    }

    @DataProvider(name = "sonucsuzArama")
    public Object[][] sonucsuzArama() {
        return aramaSatirlari(true);
    }

    @Test(dataProvider = "sonucluArama", groups = {"ae", "positive", "parametric"},
          description = "DD-02: searchProduct, sonuc donmesi beklenen aramalar (dd-search.json)")
    public void dd02_aramaSonucDoner(String senaryo, Map<String, Object> satir) {
        aramaSatiriniDogrula(senaryo, satir);
    }

    @Test(dataProvider = "sonucsuzArama", groups = {"ae", "negative", "parametric"},
          description = "DD-02: searchProduct, sonuc donmemesi beklenen aramalar (dd-search.json)")
    public void dd02_aramaSonucDonmez(String senaryo, Map<String, Object> satir) {
        aramaSatiriniDogrula(senaryo, satir);
    }

    private void aramaSatiriniDogrula(String senaryo, Map<String, Object> satir) {
        raporAdiniBelirle("DD-02 [" + senaryo + "]: searchProduct");
        String kelime = (String) VeriOkuyucu.zorunlu(satir, "aramaKelimesi");
        int beklenenKod = (Integer) VeriOkuyucu.zorunlu(satir, "beklenenKod");
        boolean sonucBos = (Boolean) VeriOkuyucu.zorunlu(satir, "sonucBos");

        Response yanit = ae.urunAra(kelime);

        httpDurumu(yanit, 200);
        JsonPath json = YanitOkuyucu.json(yanit);
        aeResponseCode(json.get("responseCode"), beklenenKod);

        List<Object> urunler = json.getList("products");
        assertNotNull(urunler, "Yanitta products alani yok (" + senaryo + ")");
        assertEquals(urunler.isEmpty(), sonucBos,
                "'" + kelime + "' aramasinda sonuc listesinin bos olmasi beklenen: " + sonucBos
                        + ", donen urun sayisi: " + urunler.size());
    }

    private Object[][] aramaSatirlari(boolean sonucBos) {
        return VeriOkuyucu.json("dd-search.json").stream()
                .filter(s -> Boolean.valueOf(sonucBos).equals(VeriOkuyucu.zorunlu(s, "sonucBos")))
                .map(s -> new Object[]{s.get("senaryo"), s})
                .toArray(Object[][]::new);
    }
}