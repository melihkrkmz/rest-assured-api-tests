package com.apitest;

import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

// import static: given(), equalTo() gibi metotları başına sınıf adı yazmadan kullanmamızı sağlar.
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.not;

// GET isteklerinin testleri.
// Servisten yazı okuyup cevabın doğru geldiğini kontrol eder.
public class GetPostTests extends BaseTest {

    // Tek bir yazıyı id ile ister.
    // Cevabın status kodunu, içeriğini ve süresini kontrol eder.
    @Test
    @DisplayName("GET /posts/1 doğru yazıyı döndürür")
    void getSinglePost_returnsCorrectPost() {
        given()
        .when()
            .get("/posts/1")
        .then()
            // status kontrolü
            .statusCode(200)
            // body kontrolü
            .body("id", equalTo(1))
            .body("userId", equalTo(1))
            .body("title", not(emptyString()))
            // süre kontrolü
            .time(lessThan(MAX_RESPONSE_TIME_MS));
    }

    // Bütün yazıları ister.
    // Servis 100 yazı döndürüyor; cevabın JSON olduğunu ve listenin tam geldiğini kontrol eder.
    // "size()" cevaptaki listenin eleman sayısını verir.
    @Test
    @DisplayName("GET /posts 100 yazı döndürür")
    void getAllPosts_returns100Posts() {
        given()
        .when()
            .get("/posts")
        .then()
            // status kontrolü
            .statusCode(200)
            // body kontrolü
            .contentType(ContentType.JSON)
            .body("size()", equalTo(100))
            // süre kontrolü
            .time(lessThan(MAX_RESPONSE_TIME_MS));
    }

    // Yazıları userId ile süzerek ister.
    // Gelen listede yalnız 1 numaralı kullanıcının yazıları olmalı.
    @Test
    @DisplayName("GET /posts?userId=1 yalnız o kullanıcının yazılarını döndürür")
    void getPostsByUserId_returnsOnlyThatUsersPosts() {
        given()
            .queryParam("userId", 1)
        .when()
            .get("/posts")
        .then()
            // status kontrolü
            .statusCode(200)
            // body kontrolü
            .body("size()", equalTo(10))
            .body("userId", everyItem(equalTo(1)));
    }

    // 1 numaralı yazının yorumlarını ister.
    // Bütün yorumlar bu yazıya ait olmalı ve her yorumun e-posta adresi dolu olmalı.
    @Test
    @DisplayName("GET /posts/1/comments yazının yorumlarını döndürür")
    void getCommentsOfPost_returnsComments() {
        given()
        .when()
            .get("/posts/1/comments")
        .then()
            // status kontrolü
            .statusCode(200)
            // body kontrolü
            .body("size()", equalTo(5))
            .body("postId", everyItem(equalTo(1)))
            .body("email", everyItem(not(emptyString())));
    }

    // Olumsuz senaryo: olmayan bir yazı istenir.
    // Servis olmayan kayıt için doğru hatayı, yani 404 döndürüyor mu, onu kontrol eder.
    @Test
    @DisplayName("GET /posts/9999 olmayan yazı için 404 döndürür")
    void getNonExistingPost_returns404() {
        given()
        .when()
            .get("/posts/9999")
        .then()
            // status kontrolü
            .statusCode(404);
    }

    // Tek bir yazının cevabını JSON şemasıyla karşılaştırır.
    // Bir alan silinirse ya da tipi değişirse (örneğin id metne dönerse) bu test yakalar.
    // Şema dosyası src/test/resources/schemas klasöründen okunur.
    @Test
    @DisplayName("GET /posts/1 cevabı yazı şemasına uyar")
    void getSinglePost_matchesSchema() {
        given()
        .when()
            .get("/posts/1")
        .then()
            // status kontrolü
            .statusCode(200)
            // şema kontrolü
            .body(matchesJsonSchemaInClasspath("schemas/post-schema.json"));
    }
}
