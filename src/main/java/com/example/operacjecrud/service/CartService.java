package com.example.operacjecrud.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Service;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class CartService {

    private static final String COOKIE_NAME = "CART";
    private static final int COOKIE_MAX_AGE = 60 * 60 * 24 * 7;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public Map<Long, Integer> readCart(HttpServletRequest request) {
        Cookie cookie = findCookie(request, COOKIE_NAME);
        if (cookie == null || cookie.getValue() == null || cookie.getValue().isBlank()) {
            return new LinkedHashMap<>();
        }

        try {
            String json = URLDecoder.decode(cookie.getValue(), StandardCharsets.UTF_8);
            Map<String, Integer> raw = objectMapper.readValue(json, new TypeReference<>() {});
            Map<Long, Integer> result = new LinkedHashMap<>();
            for (var e : raw.entrySet()) {
                try {
                    long id = Long.parseLong(e.getKey());
                    int qty = Math.max(0, e.getValue() == null ? 0 : e.getValue());
                    if (qty > 0) result.put(id, qty);
                } catch (NumberFormatException ignored) {}
            }
            return result;
        } catch (Exception e) {
            return new LinkedHashMap<>();
        }
    }

    public void writeCart(HttpServletResponse response, Map<Long, Integer> cart) {
        try {
            Map<String, Integer> raw = new LinkedHashMap<>();
            for (var e : cart.entrySet()) {
                if (e.getKey() != null && e.getValue() != null && e.getValue() > 0) {
                    raw.put(String.valueOf(e.getKey()), e.getValue());
                }
            }
            String json = objectMapper.writeValueAsString(raw);
            String encoded = URLEncoder.encode(json, StandardCharsets.UTF_8);

            Cookie cookie = new Cookie(COOKIE_NAME, encoded);
            cookie.setPath("/");
            cookie.setMaxAge(raw.isEmpty() ? 0 : COOKIE_MAX_AGE);
            cookie.setHttpOnly(true);
            response.addCookie(cookie);
        } catch (Exception e) {
            Cookie cookie = new Cookie(COOKIE_NAME, "");
            cookie.setPath("/");
            cookie.setMaxAge(0);
            cookie.setHttpOnly(true);
            response.addCookie(cookie);
        }
    }

    public void add(HttpServletRequest req, HttpServletResponse res, long productId) {
        Map<Long, Integer> cart = readCart(req);
        cart.put(productId, cart.getOrDefault(productId, 0) + 1);
        writeCart(res, cart);
    }

    public void inc(HttpServletRequest req, HttpServletResponse res, long productId) {
        add(req, res, productId);
    }

    public void dec(HttpServletRequest req, HttpServletResponse res, long productId) {
        Map<Long, Integer> cart = readCart(req);
        int next = cart.getOrDefault(productId, 0) - 1;
        if (next <= 0) cart.remove(productId);
        else cart.put(productId, next);
        writeCart(res, cart);
    }

    public void remove(HttpServletRequest req, HttpServletResponse res, long productId) {
        Map<Long, Integer> cart = readCart(req);
        cart.remove(productId);
        writeCart(res, cart);
    }

    public void clear(HttpServletResponse res) {
        Cookie cookie = new Cookie(COOKIE_NAME, "");
        cookie.setPath("/");
        cookie.setMaxAge(0);
        cookie.setHttpOnly(true);
        res.addCookie(cookie);
    }

    private Cookie findCookie(HttpServletRequest req, String name) {
        Cookie[] cookies = req.getCookies();
        if (cookies == null) return null;
        for (Cookie c : cookies) {
            if (name.equals(c.getName())) return c;
        }
        return null;
    }
}
