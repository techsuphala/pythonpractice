package employee;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

final class LoginPage {
    private final WebDriver driver;

    LoginPage(WebDriver driver) {
        this.driver = driver;
    }

    void signIn(String username, String password) {
        driver.findElement(By.id("username")).clear();
        driver.findElement(By.id("username")).sendKeys(username);
        driver.findElement(By.id("password")).clear();
        driver.findElement(By.id("password")).sendKeys(password);
        driver.findElement(By.id("login")).click();
    }

    String error() {
        return driver.findElement(By.id("login-error")).getText();
    }

    boolean isVisible() {
        return driver.findElement(By.id("login-panel")).isDisplayed();
    }
}
