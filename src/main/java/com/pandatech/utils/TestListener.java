package com.pandatech.utils;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * Class TestListener: Tu dong lang nghe su kien PASS/FAIL cua test
 * - Khi test START: tao entry trong report
 * - Khi test PASS: log xanh vao report
 * - Khi test FAIL: chup screenshot + log do vao report
 */
public class TestListener implements ITestListener {

    /**
     * Duoc goi truoc khi chay ca bo test
     */
    @Override
    public void onStart(ITestContext context) {
        System.out.println("========== BAT DAU BO TEST: " + context.getName() + " ==========");
        ExtentReportManager.initReport();
    }

    /**
     * Duoc goi khi 1 test case bat dau
     */
    @Override
    public void onTestStart(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String description = result.getMethod().getDescription();

        // Tao entry trong report
        ExtentReportManager.createTest(testName, description);
        System.out.println("\n---------- Bat dau: " + testName + " ----------");
    }

    /**
     * Duoc goi khi test PASS
     */
    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentTest test = ExtentReportManager.getTest();
        test.log(Status.PASS, "Test PASS thanh cong!");
        System.out.println("✅ PASS: " + result.getMethod().getMethodName());
    }

    /**
     * Duoc goi khi test FAIL - day la phan quan trong nhat
     * Tu dong chup screenshot va dinh kem vao report
     */
    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getMethod().getMethodName();

        // Lay browser hien tai tu DriverManager
        WebDriver driver = DriverManager.getDriver();
        ExtentTest test = ExtentReportManager.getTest();

        // Log loi vao report
        test.log(Status.FAIL, "Test FAIL: " + result.getThrowable().getMessage());

        // Chup screenshot va dinh kem vao report
        if (driver != null) {
            try {
                String screenshotPath = ScreenshotUtil.captureScreenshot(driver, testName);
                if (screenshotPath != null) {
                    // Dinh kem anh vao report
                    test.addScreenCaptureFromPath(screenshotPath, "Anh loi");
                    System.out.println("❌ FAIL: " + testName + " - Da chup screenshot");
                }
            } catch (Exception e) {
                System.out.println("Khong chup duoc screenshot: " + e.getMessage());
            }
        }

        // In stack trace loi ra console
        System.out.println("Chi tiet loi: " + result.getThrowable());
    }

    /**
     * Duoc goi khi test SKIP (bi bo qua)
     */
    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = ExtentReportManager.getTest();
        test.log(Status.SKIP, "Test bi bo qua: " + result.getThrowable());
        System.out.println("⏭️ SKIP: " + result.getMethod().getMethodName());
    }

    /**
     * Duoc goi khi ca bo test ket thuc
     * Luu report ra file HTML
     */
    @Override
    public void onFinish(ITestContext context) {
        System.out.println("\n========== KET THUC BO TEST ==========");
        System.out.println("Tong: " + context.getAllTestMethods().length);
        System.out.println("Pass: " + context.getPassedTests().size());
        System.out.println("Fail: " + context.getFailedTests().size());
        System.out.println("Skip: " + context.getSkippedTests().size());

        // Ghi report ra file HTML
        ExtentReportManager.flushReport();
    }
}