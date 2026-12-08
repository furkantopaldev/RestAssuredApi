package com.furkantopal.api.support;

import io.restassured.response.Response;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * JSON Schema dogrulamasi. Sema dosyalari: src/test/resources/schemas/
 *
 * Yanit govdesi metin olarak dogrulanir; boylece Content-Type'i text/html olan
 * Automation Exercise yanitlari da (G-02) dogru sekilde JSON olarak ele alinir.
 */
public final class SemaDogrulama {

    private SemaDogrulama() {
    }

    public static void semayaUyar(Response yanit, String semaDosyasi) {
        YanitOkuyucu.json(yanit); // once JSON oldugunu acik mesajla dogrula
        assertThat("Yanit " + semaDosyasi + " semasina uymali",
                yanit.asString(), matchesJsonSchemaInClasspath("schemas/" + semaDosyasi));
    }
}
