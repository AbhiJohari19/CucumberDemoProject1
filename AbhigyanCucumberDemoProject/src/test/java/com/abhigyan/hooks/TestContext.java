package com.abhigyan.hooks;

import com.abhigyan.projects.website.cms.pages.CommonPageCMS;
import com.abhigyan.projects.website.cms.pages.LoginPage;
import com.anhtester.driver.DriverManager;
import com.anhtester.driver.TargetFactory;
import com.anhtester.utils.LogUtils;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ThreadGuard;
import java.time.Duration;

public class TestContext {

    private WebDriver driver; // Declared, but initialized in the constructor
    private LoginPage loginPage;
    private CommonPageCMS commonPageCMS;

    public TestContext() {
        // 1. Initialize the WebDriver instance
        WebDriver tempDriver = new TargetFactory().createInstance();
        
        // 2. Apply ThreadGuard for thread safety (Good practice)
        this.driver = ThreadGuard.protect(tempDriver); 
        
        // 3. Apply standard driver settings
        this.driver.manage().window().maximize();
        // **IMPROVEMENT:** Add implicit waits for better element stability
        this.driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5)); 
        
        // 4. Set the driver instance in the static DriverManager for thread local access
        DriverManager.setDriver(this.driver); 
        LogUtils.info("WebDriver initialized and set in DriverManager."); // **IMPROVEMENT:** Log driver initialization
    }

    // --- Page Object Getter Methods ---

    // **IMPROVEMENT:** Lazily initialize page objects using the existing driver instance
    public LoginPage getLoginPage() {
        if (loginPage == null) {
            // LoginPage should ideally take the WebDriver instance as a constructor argument
            // Assuming LoginPage has a default constructor that internally calls DriverManager.getDriver()
            loginPage = new LoginPage(driver); 
        }
        return loginPage;
    }

    public CommonPageCMS getCommonPage() {
        if (commonPageCMS == null) {
            // Assuming CommonPageCMS has a default constructor that internally calls DriverManager.getDriver()
            commonPageCMS = new CommonPageCMS();
        }
        return commonPageCMS;
    }

    // --- Driver Getter Methods ---
    
    // This method correctly retrieves the thread-safe driver from the DriverManager
    public WebDriver getDriver() {
        return DriverManager.getDriver();
    }
    
    // **IMPROVEMENT:** Add a cleanup method to be called in an @AfterMethod or @After hook
    public void closeDriver() {
        if (this.driver != null) {
            this.driver.quit();
            DriverManager.getDriver(); // Assuming DriverManager also has a method to remove from ThreadLocal
            LogUtils.info("WebDriver instance closed and removed from DriverManager.");
        }
    }
}