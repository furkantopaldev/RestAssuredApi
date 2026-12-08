package com.furkantopal.api.support;

import org.testng.IMethodInstance;
import org.testng.IMethodInterceptor;
import org.testng.ITestContext;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Bagimsizlik (izolasyon) kontrolu: testleri karisik sirada calistirir.
 *
 * Varsayilan davranis degismez. Yalnizca -Dsira=karisik verilirse sira karistirilir.
 * Kullanilan tohum (seed) konsola yazilir; ayni sira -Dtohum=<deger> ile tekrar uretilebilir.
 * Testler birbirine bagimliysa (ornegin biri digerinin olusturdugu veriyi kullaniyorsa)
 * karisik sirada fail olur; bagimsizsa sonuc normal sirayla ayni kalir.
 */
public class KarisikSiraDinleyicisi implements IMethodInterceptor {

    @Override
    public List<IMethodInstance> intercept(List<IMethodInstance> metotlar, ITestContext baglam) {
        if (!"karisik".equalsIgnoreCase(System.getProperty("sira", "normal"))) {
            return metotlar;
        }
        String verilenTohum = System.getProperty("tohum", "");
        long tohum = verilenTohum.isBlank() ? System.currentTimeMillis() : Long.parseLong(verilenTohum);

        List<IMethodInstance> karisik = new ArrayList<>(metotlar);
        Collections.shuffle(karisik, new Random(tohum));

        StringBuilder sb = new StringBuilder("[SIRA] Karisik sira, tohum=" + tohum + "\n");
        for (int i = 0; i < karisik.size(); i++) {
            sb.append(String.format("[SIRA] %2d. %s%n", i + 1,
                    karisik.get(i).getMethod().getQualifiedName()));
        }
        System.out.print(sb);
        return karisik;
    }
}
