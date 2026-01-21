package com.example.operacjecrud.controller;

import com.example.operacjecrud.dto.CartLineVm;
import com.example.operacjecrud.dto.ShopProductVm;
import com.example.operacjecrud.repo.ProductRepository;
import com.example.operacjecrud.service.CartService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.*;

@Controller
public class ShopController {

    private final ProductRepository productRepository;
    private final CartService cartService;

    public ShopController(ProductRepository productRepository, CartService cartService) {
        this.productRepository = productRepository;
        this.cartService = cartService;
    }

    @GetMapping("/shop")
    public String shop(Model model, HttpServletRequest request) {
        var products = productRepository.findAll();

        List<ShopProductVm> items = new ArrayList<>();
        for (Object p : products) {
            Long id = readLong(p, "getId");
            String label = readString(p, "getName", "getTitle", "getProductName");
            if (label == null || label.isBlank()) label = "Produkt #" + id;
            BigDecimal price = readBigDecimal(p, "getPrice", "getCost");
            items.add(new ShopProductVm(id, label, price));
        }

        Map<Long, Integer> cart = cartService.readCart(request);
        int cartCount = cart.values().stream().mapToInt(Integer::intValue).sum();

        model.addAttribute("products", items);
        model.addAttribute("cartCount", cartCount);

        return "shop/list";
    }

    @PostMapping("/cart/add/{id}")
    public String addToCart(@PathVariable long id, HttpServletRequest req, HttpServletResponse res) {
        cartService.add(req, res, id);
        return "redirect:/shop";
    }

    @GetMapping("/cart")
    public String cartSummary(Model model, HttpServletRequest request) {
        Map<Long, Integer> cart = cartService.readCart(request);
        if (cart.isEmpty()) {
            model.addAttribute("lines", List.of());
            model.addAttribute("total", null);
            model.addAttribute("totalQty", 0);
            return "cart/summary";
        }

        List<Long> ids = new ArrayList<>(cart.keySet());

        var found = productRepository.findAllById(ids);
        Map<Long, Object> byId = new HashMap<>();
        for (Object p : found) {
            Long id = readLong(p, "getId");
            if (id != null) byId.put(id, p);
        }

        List<CartLineVm> lines = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        boolean hasAllPrices = true;
        int totalQty = 0;

        for (Long id : ids) {
            int qty = cart.getOrDefault(id, 0);
            if (qty <= 0) continue;

            totalQty += qty;

            Object p = byId.get(id);
            String label;
            BigDecimal price;

            if (p == null) {
                label = "Produkt #" + id + " (brak w bazie)";
                price = null;
                hasAllPrices = false;
            } else {
                label = readString(p, "getName", "getTitle", "getProductName");
                if (label == null || label.isBlank()) label = "Produkt #" + id;
                price = readBigDecimal(p, "getPrice", "getCost");
                if (price == null) hasAllPrices = false;
            }

            BigDecimal lineTotal = null;
            if (price != null) {
                lineTotal = price.multiply(BigDecimal.valueOf(qty));
                total = total.add(lineTotal);
            }

            lines.add(new CartLineVm(id, label, price, qty, lineTotal));
        }

        model.addAttribute("lines", lines);
        model.addAttribute("totalQty", totalQty);
        model.addAttribute("total", hasAllPrices ? total : null);

        return "cart/summary";
    }

    @PostMapping("/cart/inc/{id}")
    public String inc(@PathVariable long id, HttpServletRequest req, HttpServletResponse res) {
        cartService.inc(req, res, id);
        return "redirect:/cart";
    }

    @PostMapping("/cart/dec/{id}")
    public String dec(@PathVariable long id, HttpServletRequest req, HttpServletResponse res) {
        cartService.dec(req, res, id);
        return "redirect:/cart";
    }

    @PostMapping("/cart/remove/{id}")
    public String remove(@PathVariable long id, HttpServletRequest req, HttpServletResponse res) {
        cartService.remove(req, res, id);
        return "redirect:/cart";
    }

    @PostMapping("/cart/clear")
    public String clear(HttpServletResponse res) {
        cartService.clear(res);
        return "redirect:/cart";
    }

    private Long readLong(Object target, String methodName) {
        Object v = invoke(target, methodName);
        if (v instanceof Long l) return l;
        if (v instanceof Integer i) return i.longValue();
        if (v instanceof Number n) return n.longValue();
        return null;
    }

    private String readString(Object target, String... methodNames) {
        for (String m : methodNames) {
            Object v = invoke(target, m);
            if (v != null) return String.valueOf(v);
        }
        return null;
    }

    private BigDecimal readBigDecimal(Object target, String... methodNames) {
        for (String m : methodNames) {
            Object v = invoke(target, m);
            if (v == null) continue;
            if (v instanceof BigDecimal bd) return bd;
            if (v instanceof Integer i) return BigDecimal.valueOf(i);
            if (v instanceof Long l) return BigDecimal.valueOf(l);
            if (v instanceof Double d) return BigDecimal.valueOf(d);
            if (v instanceof Float f) return BigDecimal.valueOf(f.doubleValue());
            if (v instanceof Number n) return BigDecimal.valueOf(n.doubleValue());
            try { return new BigDecimal(v.toString()); } catch (Exception ignored) {}
        }
        return null;
    }

    private Object invoke(Object target, String methodName) {
        if (target == null) return null;
        try {
            Method m = target.getClass().getMethod(methodName);
            return m.invoke(target);
        } catch (Exception e) {
            return null;
        }
    }
}
