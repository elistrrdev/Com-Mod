package dev.elistrr.com.account;

public final class Account {
    public final String username;
    public final String uuid;
    final String accessToken;
    final String refreshToken;

    Account(String username, String uuid, String accessToken, String refreshToken) {
        this.username = username;
        this.uuid = uuid;
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
    }
}