package org.example.backend.user;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class RefreshCookie {
    private final String name;
    private final String path;
    private final boolean secure;

    public RefreshCookie(
            @Value("${app.refresh-cookie-name:refresh}") String name,
            @Value("${app.refresh-cookie-path:/}") String path,
            @Value("${app.secure-cookie}") boolean secure) {
        this.name = name;
        this.path = path;
        this.secure = secure;
    }

    public Cookie create(String value, int maxAge) {
        Cookie cookie = new Cookie(name, value);
        cookie.setPath(path);
        cookie.setMaxAge(maxAge);
        cookie.setHttpOnly(true);
        cookie.setSecure(secure);
        cookie.setAttribute("SameSite", "Lax");
        return cookie;
    }

    public String read(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (name.equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }
}
