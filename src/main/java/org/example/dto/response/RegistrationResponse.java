package org.example.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class RegistrationResponse {
    private String userName;
    private String password;
    private String token;

    public RegistrationResponse() {
    }
    public RegistrationResponse(String userName, String password) {
        this.userName = userName;
        this.password = password;
    }

    public RegistrationResponse(String userName, String password, String token) {
        this.userName = userName;
        this.password = password;
        this.token = token;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}