package com.onlineedu.security;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class TokenStore {
    private final ConcurrentHashMap<String, Session> sessions = new ConcurrentHashMap<>();
    private final long expireMillis;

    public TokenStore(@Value("${app.auth.token-expire-minutes:120}") long expireMinutes) {
        this.expireMillis = expireMinutes * 60L * 1000L;
    }

    public String issue(LoginUser user) {
        String token = UUID.randomUUID().toString().replace("-", "");
        this.sessions.put(token, new Session(user, System.currentTimeMillis() + this.expireMillis));
        return token;
    }

    public Optional<LoginUser> resolve(String token) {
        if (token == null || token.isEmpty()) {
            return Optional.empty();
        }
        Session session = this.sessions.get(token);
        if (session == null) {
            return Optional.empty();
        }
        if (session.expireAt < System.currentTimeMillis()) {
            this.sessions.remove(token);
            return Optional.empty();
        }
        return Optional.of(session.user);
    }

    public void revoke(String token) {
        if (token != null) {
            this.sessions.remove(token);
        }
    }

    private static class Session {
        private final LoginUser user;
        private final long expireAt;

        private Session(LoginUser user, long expireAt) {
            this.user = user;
            this.expireAt = expireAt;
        }
    }
}
