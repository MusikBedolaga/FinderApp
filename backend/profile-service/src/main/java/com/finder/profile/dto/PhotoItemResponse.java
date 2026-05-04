package com.finder.profile.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "ProfilePhotoItem")
public class PhotoItemResponse {

    private String id;
    private String url;

    public PhotoItemResponse() {}

    public PhotoItemResponse(String id, String url) {
        this.id = id;
        this.url = url;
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
