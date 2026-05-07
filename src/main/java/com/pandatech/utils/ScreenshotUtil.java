package com.pandatech.utils;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Class ScreenshotUtil: Chup anh man hinh khi test fail
 * Anh se duoc luu vao folder screenshots/ o goc project
 */
public class ScreenshotUtil {

    /**
     * Ham chup screenshot va luu file
     * @param driver Browser dang dung
     * @param testName Ten test case (de dat ten file)
     * @return Duong dan file anh da luu (dung de chen vao report)
     */
    public static String captureScreenshot(WebDriver driver, String testName) {
        try {
            // Tao ten file theo dinh dang: TenTest_yyyyMMdd_HHmmss.png
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String fileName = testName + "_" + timestamp + ".png";

            // Duong dan luu: goc project / screenshots / tenfile.png
            String destPath = System.getProperty("user.dir") + "/screenshots/" + fileName;

            // Thuc hien chup anh
            TakesScreenshot screenshot = (TakesScreenshot) driver;
            File sourceFile = screenshot.getScreenshotAs(OutputType.FILE);
            File destFile = new File(destPath);

            // Copy file tu temp sang thu muc screenshots
            FileUtils.copyFile(sourceFile, destFile);

            System.out.println(">>> Da chup screenshot: " + destPath);
            return destPath;

        } catch (IOException e) {
            System.out.println("Loi chup screenshot: " + e.getMessage());
            return null;
        }
    }
}