package com.pandatech.utils;

import com.pandatech.config.ConfigReader;
import com.pandatech.pages.common.HomePage;
import com.pandatech.pages.auth.LoginPage;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.Test;

/**
 * Class CookieSetup: Khoi tao cookie bang cach login thu cong 1 lan
 * CHAY FILE NAY DAU TIEN TRUOC KHI CHAY CAC TEST CO DUNG COOKIE
 *
 * Cach chay:
 * - Right-click method setupCookie -> Run
 * - Sau khi chay xong, file cookies.json se duoc tao o src/test/resources/
 */
public class CookieSetup {

    @Test(description = "Setup cookie tu login thu cong - CHAY TRUOC KHI TEST")
    public void setupCookie() {
        DriverManager.initDriver();
        WebDriver driver = DriverManager.getDriver();

        try {
            // Vao trang goc
            String baseUrl = ConfigReader.get("base.url");
            driver.get(baseUrl);

            // Login thu cong
            HomePage homePage = new HomePage(driver);
            homePage.clickDangKyDangNhap();

            LoginPage loginPage = new LoginPage(driver);
            loginPage.dangNhap(ConfigReader.get("user.username"),
                    ConfigReader.get("user.password"));

            // Cho 5s cho login xong
            Thread.sleep(5000);

            // Verify da dang nhap (URL la /homepage/)
            String currentUrl = driver.getCurrentUrl();
            if (!currentUrl.contains("/homepage")) {
                throw new RuntimeException("Login that bai! Hien tai o URL: " + currentUrl);
            }

            // Luu cookie
            CookieManager.saveCookies(driver);
            System.out.println("\n=== SETUP COOKIE THANH CONG ===");
            System.out.println("File cookies.json da duoc tao");
            System.out.println("Gio co the chay cac test Module 2 ma khong can login lai");

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DriverManager.quitDriver();
        }
    }
}