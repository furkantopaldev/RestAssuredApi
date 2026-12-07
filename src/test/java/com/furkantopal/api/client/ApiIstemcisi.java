package com.furkantopal.api.client;

import com.furkantopal.api.config.Config;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.specification.RequestSpecification;

/**
 * Ortak istek yapilandirmasi: base URL, zaman asimi ve maskeli loglama.
 * Endpoint siniflari istekleri bu temel uzerine kurar.
 */
public final class ApiIstemcisi {

    private ApiIstemcisi() {
    }

    public static RequestSpecification temelIstek(String baseUri) {
        int zamanAsimi = Config.httpTimeoutMs();
        RestAssuredConfig ayar = RestAssuredConfig.config().httpClient(
                HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", zamanAsimi)
                        .setParam("http.socket.timeout", zamanAsimi));

        return new RequestSpecBuilder()
                .setBaseUri(baseUri)
                .setConfig(ayar)
                .addFilter(new MaskeliLogFilter())
                .build();
    }
}
