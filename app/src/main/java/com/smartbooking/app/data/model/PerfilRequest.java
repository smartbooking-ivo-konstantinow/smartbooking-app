package com.smartbooking.app.data.model;

import com.google.gson.annotations.SerializedName;

public class PerfilRequest {
    @SerializedName("first_name")
    private String firstName;
    @SerializedName("last_name")
    private String lastName;

    public PerfilRequest(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName = lastName;
    }
}