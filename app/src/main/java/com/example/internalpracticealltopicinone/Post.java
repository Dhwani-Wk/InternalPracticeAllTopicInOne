package com.example.internalpracticealltopicinone;

import com.google.gson.annotations.SerializedName;

public class Post {
    // for serializedName you to make some changes in AndroidMainfest.xml and build.gradle(Module :app)
    @SerializedName("userId")
    private int userId;
    @SerializedName("id")
    private int id;
    @SerializedName("title")
    private String title;
    @SerializedName("body")
    private String body;

    public int getUserId() {
        return userId;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getBody() {
        return body;
    }
}
