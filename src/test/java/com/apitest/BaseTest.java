package com.apitest;

import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeAll;

// Bütün test sınıflarının ortak ayarları burada.
// Servis adresi ve süre sınırı yalnız bu sınıfta yazılır; test sınıfları bu sınıftan türer.
public class BaseTest {

    protected static final String BASE_URL = "https://jsonplaceholder.typicode.com";
    protected static final long MAX_RESPONSE_TIME_MS = 3000;

    // Testler başlamadan önce bir kez çalışır.
    // Adresi ayarlar ve bir test başarısız olursa istek ile cevabı konsola yazdırır.
    @BeforeAll
    static void setUp() {
        RestAssured.baseURI = BASE_URL;
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }
}
