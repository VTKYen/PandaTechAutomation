package com.pandatech.base;

import com.pandatech.config.ConfigReader;
import com.pandatech.utils.DriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.time.Duration;

/**
 * Class BaseTest: Class cha cho tat ca cac test case
 * Muc dich: Tu dong mo browser truoc moi test va dong sau moi test
 * Moi class test khac se "extends" tu class nay
 */
public class BaseTest {

    // Bien driver dung chung trong tat ca test
    protected WebDriver driver;

    /**
     * @BeforeMethod: Ham nay tu dong chay TRUOC moi test case
     * Muc dich: Mo browser va vao trang chu
     */
    @BeforeMethod
    public void setUp() {
        // Khoi tao browser Chrome
        DriverManager.initDriver();
        driver = DriverManager.getDriver();

        // Vao trang chu PandaTech
        String baseUrl = ConfigReader.get("base.url");
        driver.get(baseUrl);

        System.out.println(">>> Mo browser va vao trang: " + baseUrl);
    }

    /**
     * Cho URL cua browser chuyen dung sang expectedUrl (toi da 10 giay)
     * Dung sau khi click Dang nhap, thay the cho Thread.sleep
     *
     * @param expectedUrl URL mong doi sau khi dang nhap
     */
    protected void waitForUrl(String expectedUrl) {
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlToBe(expectedUrl));
    }

    /**
     * @AfterMethod: Ham nay tu dong chay SAU moi test case
     * Muc dich: Dong browser de don dep
     */
    @AfterMethod
    public void tearDown() {
        System.out.println(">>> Dong browser");
        DriverManager.quitDriver();
    }
}