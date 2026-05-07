package com.pandatech.utils;

import com.pandatech.config.ConfigReader;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;

/**
 * Class DriverManager: Quan ly viec mo va dong trinh duyet Chrome
 * Muc dich: Tap trung logic khoi tao browser o 1 cho duy nhat
 */
public class DriverManager {

    // ThreadLocal: moi luong test (thread) se co browser RIENG, khong bi loi khi chay song song
    // final: khong cho phep gan lai bien nay ve sau
    private static final ThreadLocal<WebDriver> driver = new ThreadLocal<>();

    /**
     * Ham khoi tao browser Chrome
     * Tu dong tai ChromeDriver phu hop voi phien ban Chrome dang co tren may
     */
    public static void initDriver() {
        // WebDriverManager tu dong tai ChromeDriver phu hop
        WebDriverManager.chromedriver().setup();

        // Cau hinh cho Chrome
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");           // Mo Chrome toan man hinh
        options.addArguments("--disable-notifications");     // Tat popup thong bao
        options.addArguments("--remote-allow-origins=*");    // Fix loi khi Chrome moi

        // Tao browser Chrome voi cac cau hinh tren
        WebDriver chromeDriver = new ChromeDriver(options);

        // Cai dat thoi gian cho mac dinh khi tim element (10 giay)
        int implicitWait = Integer.parseInt(ConfigReader.get("implicit.wait"));
        chromeDriver.manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWait));

        // Cai dat thoi gian cho trang tai xong (30 giay)
        int pageLoadTimeout = Integer.parseInt(ConfigReader.get("page.load.timeout"));
        chromeDriver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(pageLoadTimeout));

        // Luu browser vao ThreadLocal
        driver.set(chromeDriver);
    }

    /**
     * Ham lay browser hien tai
     * @return Doi tuong WebDriver de thao tac
     */
    public static WebDriver getDriver() {
        return driver.get();
    }

    /**
     * Ham dong browser va don dep bo nho
     */
    public static void quitDriver() {
        if (driver.get() != null) {
            driver.get().quit();    // Dong browser
            driver.remove();        // Xoa khoi ThreadLocal
        }
    }
}