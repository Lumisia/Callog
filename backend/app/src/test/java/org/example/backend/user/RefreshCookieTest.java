package org.example.backend.user;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;

class RefreshCookieTest {
    private final RefreshCookie refreshCookie = new RefreshCookie("callog_refresh", "/callog/api/auth", true);

    @Test
    void loginAndLogoutSetTheSameHostOnlyCookieScope() {
        Cookie issued = refreshCookie.create("sample", 3600);
        Cookie expired = refreshCookie.create("", 0);
        for (Cookie cookie : new Cookie[] { issued, expired }) {
            assertThat(cookie.getName()).isEqualTo("callog_refresh");
            assertThat(cookie.getDomain()).isNull();
            assertThat(cookie.getPath()).isEqualTo("/callog/api/auth");
            assertThat(cookie.getSecure()).isTrue();
            assertThat(cookie.isHttpOnly()).isTrue();
            assertThat(cookie.getAttribute("SameSite")).isEqualTo("Lax");
        }
        assertThat(issued.getMaxAge()).isPositive();
        assertThat(expired.getMaxAge()).isZero();
    }

    @Test
    void reissueUsesOnlyTheCallogCookie() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        Cookie unrelated = new Cookie("refresh", "foreign");
        request.setCookies(unrelated);
        assertThat(refreshCookie.read(request)).isNull();
        request.setCookies(unrelated, refreshCookie.create("sample", 3600));
        assertThat(refreshCookie.read(request)).isEqualTo("sample");
    }
}
