package com.apitest.model;

import com.fasterxml.jackson.annotation.JsonInclude;

// Servisteki bir yazıyı (post) temsil eden sade sınıf.
// id alanı Integer ve boş (null) olabilir; @JsonInclude sayesinde boş alanlar JSON'a yazılmaz,
// böylece POST isteğinde id gönderilmez (id'yi servis kendisi verir).
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Post {

    private int userId;
    private Integer id;
    private String title;
    private String body;

    // Boş kurucu: JSON cevabı Post nesnesine çevrilirken Jackson bunu kullanır.
    public Post() {
    }

    public Post(int userId, String title, String body) {
        this.userId = userId;
        this.title = title;
        this.body = body;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }
}
