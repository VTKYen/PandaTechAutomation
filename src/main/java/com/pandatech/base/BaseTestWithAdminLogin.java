package com.pandatech.base;

import com.pandatech.config.ConfigReader;
import com.pandatech.pages.common.HomePage;
import com.pandatech.pages.auth.LoginPage;
import com.pandatech.utils.DriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.time.Duration;

public class BaseTestWithAdminLogin {

    protected WebDriver driver;

    @BeforeMethod
    public void setUp() {
        DriverManager.initDriver();
        driver = DriverManager.getDriver();
        driver.get(ConfigReader.get("base.url"));
        dangNhapAdmin(driver);
    }

    protected static WebDriver createAdminSession() {
        DriverManager.initDriver();
        WebDriver d = DriverManager.getDriver();
        d.get(ConfigReader.get("base.url"));
        dangNhapAdmin(d);
        return d;
    }

    private static void dangNhapAdmin(WebDriver d) {
        new HomePage(d).clickDangKyDangNhap();
        new LoginPage(d).dangNhap(
                ConfigReader.get("admin.username"),
                ConfigReader.get("admin.password")
        );
        new WebDriverWait(d, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("/homepage/"));
        System.out.println(">>> Dang nhap admin thanh cong: " + ConfigReader.get("admin.username"));
    }

    @AfterMethod
    public void tearDown() {
        DriverManager.quitDriver();
    }
}
