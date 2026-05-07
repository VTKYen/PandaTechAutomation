package com.pandatech.utils;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.WebDriver;

import java.io.*;
import java.lang.reflect.Type;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

/**
 * Class CookieManager: Luu & Load cookies sau khi dang nhap
 * Muc dich: Tai su dung session login cho nhieu test, khong can login lai
 *
 * CACH DUNG:
 * 1. Lan dau: Login -> goi saveCookies()
 * 2. Lan sau: Goi loadCookies() -> refresh trang -> da login san
 */
public class CookieManager {

    // Duong dan file luu cookie
    private static final String COOKIES_PATH = System.getProperty("user.dir")
            + File.separator + "src" + File.separator + "test"
            + File.separator + "resources" + File.separator + "cookies.json";

    // Thoi han cookie - phai ngan hon JWT access token (90 phut)
    private static final long COOKIE_MAX_AGE_MS = 80 * 60 * 1000L;

    /**
     * Luu toan bo cookies tu browser ra file json
     * Goi sau khi dang nhap thanh cong
     */
    public static void saveCookies(WebDriver driver) {
        try {
            Set<Cookie> cookies = driver.manage().getCookies();

            // Chuyen Cookie -> dang Map de serialize
            Set<CookieData> cookieDataSet = new HashSet<>();
            for (Cookie cookie : cookies) {
                cookieDataSet.add(new CookieData(cookie));
            }

            // Ghi ra file json
            Gson gson = new Gson();
            String json = gson.toJson(cookieDataSet);

            File file = new File(COOKIES_PATH);
            try (FileWriter writer = new FileWriter(file)) {
                writer.write(json);
            }

            System.out.println(">>> Da luu " + cookies.size() + " cookies vao: " + COOKIES_PATH);

        } catch (Exception e) {
            System.out.println("Loi luu cookie: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Load cookies tu file va inject vao browser
     * Goi TRUOC khi muon vao trang can login (browser da mo sang url goc)
     *
     * @return true neu load thanh cong, false neu can login lai
     */
    public static boolean loadCookies(WebDriver driver) {
        try {
            File file = new File(COOKIES_PATH);

            // Check: File khong ton tai
            if (!file.exists()) {
                System.out.println(">>> Chua co file cookie, can login lan dau");
                return false;
            }

            // Check: File qua cu (coi nhu het han)
            long fileAge = System.currentTimeMillis() - file.lastModified();
            if (fileAge > COOKIE_MAX_AGE_MS) {
                System.out.println(">>> Cookie qua cu (" + (fileAge / 60000) + " phut), can login lai");
                return false;
            }

            // Doc file json
            Gson gson = new Gson();
            Type setType = new TypeToken<HashSet<CookieData>>() {}.getType();
            Set<CookieData> cookieDataSet;

            try (FileReader reader = new FileReader(file)) {
                cookieDataSet = gson.fromJson(reader, setType);
            }

            if (cookieDataSet == null || cookieDataSet.isEmpty()) {
                return false;
            }

            // Inject tung cookie vao browser
            for (CookieData data : cookieDataSet) {
                try {
                    Cookie cookie = data.toCookie();
                    driver.manage().addCookie(cookie);
                } catch (Exception e) {
                    // Mot so cookie co the khong set duoc do domain mismatch, bo qua
                    System.out.println("Skip cookie: " + data.name + " - " + e.getMessage());
                }
            }

            System.out.println(">>> Da load " + cookieDataSet.size() + " cookies tu file");
            return true;

        } catch (Exception e) {
            System.out.println("Loi load cookie: " + e.getMessage());
            return false;
        }
    }

    /**
     * Xoa file cookie (khi can force login lai)
     */
    public static void clearCookies() {
        File file = new File(COOKIES_PATH);
        if (file.exists() && file.delete()) {
            System.out.println(">>> Da xoa file cookie");
        }
    }

    /**
     * Inner class de serialize Cookie (vi Selenium Cookie khong serialize duoc truc tiep)
     */
    private static class CookieData {
        String name;
        String value;
        String domain;
        String path;
        Date expiry;
        boolean isSecure;
        boolean isHttpOnly;

        CookieData(Cookie cookie) {
            this.name = cookie.getName();
            this.value = cookie.getValue();
            this.domain = cookie.getDomain();
            this.path = cookie.getPath();
            this.expiry = cookie.getExpiry();
            this.isSecure = cookie.isSecure();
            this.isHttpOnly = cookie.isHttpOnly();
        }

        Cookie toCookie() {
            return new Cookie.Builder(name, value)
                    .domain(domain)
                    .path(path)
                    .expiresOn(expiry)
                    .isSecure(isSecure)
                    .isHttpOnly(isHttpOnly)
                    .build();
        }
    }
}