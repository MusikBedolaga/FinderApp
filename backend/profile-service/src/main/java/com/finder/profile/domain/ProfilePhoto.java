package com.finder.profile.domain;

public class ProfilePhoto {

    private String id;
    private String url;

    public static ProfilePhoto of(String id, String url) {
        var p = new ProfilePhoto();
        p.id = id;
        p.url = url;
        return p;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
