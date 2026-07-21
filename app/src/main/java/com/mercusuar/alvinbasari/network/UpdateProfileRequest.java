package com.mercusuar.alvinbasari.network;

public class UpdateProfileRequest {
    private String name;
    private String email;

    public UpdateProfileRequest(String name, String email) {
        this.name = name;
        this.email = email;
    }
}
