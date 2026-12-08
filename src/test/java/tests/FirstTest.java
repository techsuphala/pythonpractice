
package tests;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.Test;

public class FirstTest {

    @Test
    public void verifyApplicationLaunch() {

        WebDriver driver = new ChromeDriver();

        try {

            driver.manage().window().maximize();

            driver.get("C:/Users/techs/OneDrive/Documents/SeleniumEmployeeProject/application/index.html");

            String actualTitle = driver.getTitle();

            System.out.println("Page Title: " + actualTitle);

            Assert.assertFalse(
                actualTitle.trim().isEmpty(),
                "Application page title is empty"
            );

            System.out.println(
                "Application launched successfully"
            );

        } finally {

            driver.quit();

        }
    }
}
