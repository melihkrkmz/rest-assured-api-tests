package com.apitest;

import com.apitest.model.Post;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

// import static: given(), equalTo() gibi metotları başına sınıf adı yazmadan kullanmamızı sağlar.
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

// POST isteklerinin testleri.
// Servis sahtedir: 201 döner, gönderdiğimiz alanları geri yollar ve id: 101 ekler, ama veriyi kaydetmez.
public class CreatePostTests extends BaseTest {

    // Yeni bir yazı gönderir ve cevabın gönderdiğimiz veriyle aynı olduğunu kontrol eder.
    // Request body'yi elle yazmıyoruz; Post nesnesi JSON'a kendiliğinden çevrilir.
    // given içindeki body() isteğe veri koyar, then içindeki body() ise cevaptaki alanı kontrol eder.
    @Test
    @DisplayName("POST /posts gönderilen yazıyı geri döndürür")
    void createPost_returnsCreatedPost() {
        // gönderilen veri
        int userId = 1;
        String title = "Yeni yazı";
        String body = "Bu yazı testten gönderildi.";
        Post newPost = new Post(userId, title, body);

        given()
            .contentType(ContentType.JSON)
            .body(newPost)
        .when()
            .post("/posts")
        .then()
            // status kontrolü
            .statusCode(201)
            // body kontrolü
            .body("title", equalTo(title))
            .body("body", equalTo(body))
            .body("userId", equalTo(userId))
            .body("id", notNullValue())
            // süre kontrolü
            .time(lessThan(MAX_RESPONSE_TIME_MS));
    }

    // Aynı isteği atar, ama cevabı bu sefer bir Post nesnesine çevirir.
    // Birinci testten farkı: alanları JSON yolu yerine Java nesnesinin getter'larıyla kontrol ederiz.
    @Test
    @DisplayName("POST /posts cevabı Post nesnesi olarak okunabilir")
    void createPost_responseCanBeReadAsObject() {
        // gönderilen veri
        int userId = 1;
        String title = "Yeni yazı";
        String body = "Bu yazı testten gönderildi.";
        Post newPost = new Post(userId, title, body);

        Post createdPost = given()
            .contentType(ContentType.JSON)
            .body(newPost)
        .when()
            .post("/posts")
        .then()
            // status kontrolü
            .statusCode(201)
            .extract().as(Post.class);

        assertEquals(userId, createdPost.getUserId());
        assertEquals(title, createdPost.getTitle());
        assertEquals(body, createdPost.getBody());
        assertNotNull(createdPost.getId());
    }

    // Türkçe karakterli bir yazı gönderir ve başlığın bozulmadan geri geldiğini kontrol eder.
    // Karakter kodlamasında bir sorun olursa harfler bozulur ya da servis hata döndürür; bu test kırmızı olur.
    @Test
    @DisplayName("POST /posts Türkçe karakterleri bozmadan döndürür")
    void createPost_keepsTurkishCharacters() {
        // gönderilen veri
        String title = "Yazılım testi öğreniyorum";
        String body = "Çalışma notları: ğ, ü, ş, ı, ö, ç";
        Post newPost = new Post(1, title, body);

        given()
            .contentType(ContentType.JSON)
            .body(newPost)
        .when()
            .post("/posts")
        .then()
            // status kontrolü
            .statusCode(201)
            // body kontrolü
            .body("title", equalTo(title))
            .body("body", equalTo(body));
    }
}
