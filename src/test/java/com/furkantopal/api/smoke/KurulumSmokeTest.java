package com.furkantopal.api.smoke;

import io.restassured.RestAssured;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.equalTo;

/**
 * Kurulum kontrolu: Maven, TestNG ve RestAssured'in birlikte calistigini gosterir.
 * Not: Adres burada gecici olarak sabit; Gun 2'de merkezi yapilandirmaya tasinacak.
 */
public class KurulumSmokeTest {

    @Test(groups = "smoke", description = "Kurulum kontrolu: Restful Booker /ping 201 Created doner")
    public void restfulBookerPingDonuyor() {
        RestAssured
            .given()
                .baseUri("https://restful-booker.herokuapp.com")
            .when()
                .get("/ping")
            .then()
                .statusCode(201)
                .body(equalTo("Created"));
    }
}
