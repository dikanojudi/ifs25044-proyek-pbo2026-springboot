package org.delcom.ifs25044springbootcvlens.framework.auth;

import org.delcom.ifs25044springbootcvlens.domain.entity.User;
import org.delcom.ifs25044springbootcvlens.domain.repository.IUserRepository;
import com.vaadin.flow.server.VaadinRequest;
import com.vaadin.flow.server.VaadinResponse;
import com.vaadin.flow.server.VaadinService;
import com.vaadin.flow.server.VaadinServletRequest;
import com.vaadin.flow.server.VaadinSession;
import jakarta.servlet.http.Cookie;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Menyimpan siapa yang sedang login: VaadinSession + HTTP session + cookie bertanda tangan.
 * Cookie membuat sesi bertahan setelah refresh/sesi server kedaluwarsa; flag LOGGED_OUT_KEY
 * mencegah auto-login kembali setelah pengguna menekan Keluar.
 */
public final class AuthSession {

    private static final String USER_ID_KEY = "cvlens.userId";
    private static final String LOGGED_OUT_KEY = "cvlens.loggedOut";
    private static final String COOKIE_NAME = "cvlens_uid";
    private static final int COOKIE_MAX_AGE = 7 * 24 * 60 * 60;
    /** Kunci penanda tangan cookie: APP_SECRET dari .env, jika kosong dibuat acak per start. */
    private static final String SIGNING_KEY = resolveSigningKey();

    private AuthSession() {
    }

    public static void login(User user) {
        VaadinSession session = VaadinSession.getCurrent();
        session.setAttribute(USER_ID_KEY, user.getId());
        session.setAttribute(LOGGED_OUT_KEY, Boolean.FALSE);
        session.getSession().setAttribute(USER_ID_KEY, user.getId());
        writeCookie(user.getId() + "." + sign(user.getId()), COOKIE_MAX_AGE);
    }

    public static void logout() {
        VaadinSession session = VaadinSession.getCurrent();
        session.setAttribute(LOGGED_OUT_KEY, Boolean.TRUE);
        session.setAttribute(USER_ID_KEY, null);
        session.getSession().removeAttribute(USER_ID_KEY);
        writeCookie("", 0);
    }

    /** Pengguna yang sedang login, atau null. Memulihkan sesi setelah refresh. */
    public static User currentUser(IUserRepository users) {
        VaadinSession session = VaadinSession.getCurrent();
        if (session == null || Boolean.TRUE.equals(session.getAttribute(LOGGED_OUT_KEY))) {
            return null;
        }
        Integer id = (Integer) session.getAttribute(USER_ID_KEY);
        if (id == null) {
            id = (Integer) session.getSession().getAttribute(USER_ID_KEY);
        }
        if (id == null) {
            id = idFromCookie();
        }
        if (id == null) {
            return null;
        }
        session.setAttribute(USER_ID_KEY, id);
        return users.findById(id).orElse(null);
    }

    // ------------------------------------------------------------------ cookie
    private static Integer idFromCookie() {
        VaadinRequest request = VaadinService.getCurrentRequest();
        if (!(request instanceof VaadinServletRequest servletRequest) || servletRequest.getCookies() == null) {
            return null;
        }
        for (Cookie cookie : servletRequest.getCookies()) {
            if (COOKIE_NAME.equals(cookie.getName())) {
                return parse(cookie.getValue());
            }
        }
        return null;
    }

    private static Integer parse(String value) {
        if (value == null) {
            return null;
        }
        int dot = value.indexOf('.');
        if (dot <= 0) {
            return null;
        }
        try {
            int id = Integer.parseInt(value.substring(0, dot));
            byte[] given = value.substring(dot + 1).getBytes(StandardCharsets.UTF_8);
            byte[] expected = sign(id).getBytes(StandardCharsets.UTF_8);
            return MessageDigest.isEqual(given, expected) ? id : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static void writeCookie(String value, int maxAge) {
        VaadinResponse response = VaadinService.getCurrentResponse();
        if (response == null) {
            return;
        }
        Cookie cookie = new Cookie(COOKIE_NAME, value);
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setMaxAge(maxAge);
        response.addCookie(cookie);
    }

    private static String resolveSigningKey() {
        String configured = System.getProperty("APP_SECRET");
        return configured == null || configured.isBlank() ? UUID.randomUUID().toString() : configured;
    }

    /** HMAC-SHA256(userId) agar cookie tidak bisa dipalsukan hanya dengan mengganti angka. */
    private static String sign(int userId) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(SIGNING_KEY.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(String.valueOf(userId).getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
