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

/**
 * Class cha cho cac test yeu cau dang nhap.
 * Moi test method se: mo browser -> dang nhap bang UI -> chay test -> dong browser.
 */
public class BaseTestWithLogin {

    protected WebDriver driver;

    @BeforeMethod
    public void setUp() {
        DriverManager.initDriver();
        driver = DriverManager.getDriver();
        driver.get(ConfigReader.get("base.url"));
        dangNhap(driver);
    }

    /**
     * Khoi tao session browser moi va dang nhap bang UI.
     * Dung cho @BeforeClass (CartDataSetup) can driver truoc @BeforeMethod.
     * Caller phai goi DriverManager.quitDriver() khi xong.
     */
    protected static WebDriver createLoginSession() {
        DriverManager.initDriver();
        WebDriver d = DriverManager.getDriver();
        d.get(ConfigReader.get("base.url"));
        dangNhap(d);
        return d;
    }

    private static void dangNhap(WebDriver d) {
        new HomePage(d).clickDangKyDangNhap();
        new LoginPage(d).dangNhap(
                ConfigReader.get("user.username"),
                ConfigReader.get("user.password")
        );
        new WebDriverWait(d, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("/homepage/"));
        System.out.println(">>> Dang nhap thanh cong: " + ConfigReader.get("user.username"));
    }

    @AfterMethod
    public void tearDown() {
        DriverManager.quitDriver();
    }
}