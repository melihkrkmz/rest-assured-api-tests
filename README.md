# Rest Assured API Testleri

Bu proje, bir REST servisi için yazılmış otomatik regresyon testlerinden oluşur. Testler JSONPlaceholder servisine (`https://jsonplaceholder.typicode.com`) istek atar ve Java, Maven, JUnit 5 ve Rest Assured ile yazılmıştır.

## Kullanılan araçlar

- Java 17 (daha yeni bir sürüm de olur)
- Maven 3.9.16 (Maven Wrapper ile gelir, ayrıca Maven kurmaya gerek yok)
- Rest Assured 6.3.0
- Rest Assured JSON Schema Validator 6.3.0
- JUnit 5 (junit-jupiter 5.14.4)
- Jackson Databind 2.23.0
- Maven Surefire Plugin 3.6.1

## Nasıl çalıştırılır

Gereken tek şey Java 17 ya da üstü ve internet bağlantısı. Testler canlı servise istek atar, bu yüzden bağlantı yoksa geçmez.

Proje klasöründe şu komutu çalıştırın.

Windows (PowerShell):

```
.\mvnw.cmd test
```

Linux / Mac:

```
./mvnw test
```

Yalnız tek bir test sınıfını çalıştırmak için:

```
.\mvnw.cmd test "-Dtest=GetPostTests"
./mvnw test -Dtest=GetPostTests
```

İlk çalıştırmada Maven ve kütüphaneler indirildiği için biraz uzun sürebilir.

## Beklenen çıktı

```
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0 -- in com.apitest.CreatePostTests
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0 -- in com.apitest.GetPostTests
[INFO] Tests run: 9, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

## Proje yapısı

```
rest-assured-api-tests/
├── .mvn/wrapper/maven-wrapper.properties
├── mvnw
├── mvnw.cmd
├── pom.xml
├── .gitignore
├── README.md
├── sunum/
│   └── Yazilim-Test-Muhendisligi-Sunum.pptx
└── src/test/
    ├── java/com/apitest/
    │   ├── BaseTest.java
    │   ├── GetPostTests.java
    │   ├── CreatePostTests.java
    │   └── model/
    │       └── Post.java
    └── resources/schemas/
        └── post-schema.json
```

| Dosya | Görevi |
|---|---|
| `.mvn/wrapper/maven-wrapper.properties` | Maven Wrapper'ın hangi Maven sürümünü indireceğini söyler. |
| `mvnw`, `mvnw.cmd` | Maven Wrapper betikleri (Linux / Mac ve Windows için). |
| `pom.xml` | Bağımlılıklar, sürümler ve Java sürümü. |
| `.gitignore` | `target/` ve IDE dosyalarını depoya almamak için. |
| `BaseTest.java` | Ortak ayarlar: servis adresi (`BASE_URL`) ve süre sınırı (`MAX_RESPONSE_TIME_MS`, 3000 ms). Test sınıfları bundan türer. |
| `GetPostTests.java` | GET isteklerinin testleri. |
| `CreatePostTests.java` | POST isteklerinin testleri. |
| `model/Post.java` | Bir yazıyı temsil eden sınıf (`userId`, `id`, `title`, `body`). POST isteğinin gövdesi bu sınıftan oluşur. |
| `post-schema.json` | Tek bir yazı cevabının JSON şeması. |
| `sunum/` | Proje sunumunun PowerPoint dosyası. |

## Testler

| Test metodu | İstek | Ne kontrol ediyor |
|---|---|---|
| `getSinglePost_returnsCorrectPost` | `GET /posts/1` | Status 200; `id` 1, `userId` 1, `title` boş değil; cevap süresi 3000 ms altında. |
| `getAllPosts_returns100Posts` | `GET /posts` | Status 200; cevap JSON; listede 100 yazı var; cevap süresi 3000 ms altında. |
| `getPostsByUserId_returnsOnlyThatUsersPosts` | `GET /posts?userId=1` | Status 200; listede 10 yazı var; hepsinin `userId` değeri 1. |
| `getCommentsOfPost_returnsComments` | `GET /posts/1/comments` | Status 200; 5 yorum var; hepsinin `postId` değeri 1; hiçbir `email` boş değil. |
| `getNonExistingPost_returns404` | `GET /posts/9999` | Olmayan yazı için status 404. |
| `getSinglePost_matchesSchema` | `GET /posts/1` | Status 200; cevap `post-schema.json` şemasına uyuyor. |
| `createPost_returnsCreatedPost` | `POST /posts` (JSON body) | Status 201; `title`, `body`, `userId` gönderilenle aynı; `id` dolu; cevap süresi 3000 ms altında. |
| `createPost_responseCanBeReadAsObject` | `POST /posts` (JSON body) | Status 201; cevap `Post` nesnesine çevriliyor; alanlar getter'larla kontrol ediliyor, `id` dolu. |
| `createPost_keepsTurkishCharacters` | `POST /posts` (JSON body) | Status 201; Türkçe karakterli `title` ve `body` bozulmadan geri geliyor. |

## Ödev gereksinimleri

| Gereksinim | Karşılayan test |
|---|---|
| Status code kontrolü | Dokuz testin hepsi (`statusCode(...)`) |
| Response body kontrolü | `getSinglePost_returnsCorrectPost`, `createPost_returnsCreatedPost` ve diğerleri |
| Cevap süresi kontrolü | `getSinglePost_returnsCorrectPost`, `getAllPosts_returns100Posts`, `createPost_returnsCreatedPost` |
| GET örneği | `GetPostTests` sınıfındaki altı test |
| POST örneği | `CreatePostTests` sınıfındaki üç test |
| Request body olan istek | `createPost_returnsCreatedPost`, `createPost_responseCanBeReadAsObject`, `createPost_keepsTurkishCharacters` |

Status, body ve süre kontrolünün üçü birlikte `getSinglePost_returnsCorrectPost` ve `createPost_returnsCreatedPost` testlerinde var.

## Örnek test

`GetPostTests.java` içinden:

```java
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
```

Rest Assured testleri `given / when / then` yapısıyla yazılır. `given()` isteğin hazırlığıdır; burada başlık, parametre ya da gövde eklenir. Bu testte ek bir şey gerekmediği için boş bırakıldı. `when()` isteğin atıldığı yerdir; burada `/posts/1` adresine GET isteği gider. `then()` ise gelen cevabın kontrol edildiği kısımdır: status kodunun 200 olması, gövdedeki alanların beklenen değerlerde olması ve cevabın `MAX_RESPONSE_TIME_MS` (3000 ms) içinde gelmesi kontrol edilir.

## Not

JSONPlaceholder sahte bir servistir. POST isteğine 201 ve `id: 101` ile cevap verir ama gönderilen veriyi gerçekten kaydetmez. Bu yüzden POST testleri yalnız cevabı kontrol eder; oluşturulan yazıyı sonra GET ile okumaya çalışmaz.
