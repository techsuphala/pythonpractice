package employee;

import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

final class EmployeePage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    EmployeePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(5));
    }

    void waitUntilVisible() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("directory")));
    }

    void save(String name, String email, String department) {
        fill("name", name);
        fill("email", email);
        fill("department", department);
        driver.findElement(By.id("save")).click();
    }

    void search(String query) {
        fill("search", query);
    }

    List<String> visibleNames() {
        return driver.findElements(By.cssSelector("#employee-rows tr td:first-child"))
                .stream().map(WebElement::getText).toList();
    }

    void edit(String email) {
        row(email).findElement(By.xpath(".//button[.='Edit']")).click();
    }

    void delete(String email) {
        row(email).findElement(By.xpath(".//button[.='Delete']")).click();
        wait.until(ExpectedConditions.alertIsPresent()).accept();
    }

    String department(String email) {
        return row(email).findElements(By.tagName("td")).get(2).getText();
    }

    String error() {
        return driver.findElement(By.id("employee-error")).getText();
    }

    void signOut() {
        driver.findElement(By.id("logout")).click();
    }

    private WebElement row(String email) {
        return driver.findElements(By.cssSelector("#employee-rows tr")).stream()
                .filter(row -> row.findElements(By.tagName("td")).get(1).getText().equals(email))
                .findFirst().orElseThrow(() -> new AssertionError("No employee row for " + email));
    }

    private void fill(String id, String value) {
        WebElement input = driver.findElement(By.id(id));
        input.clear();
        if (!value.isEmpty()) {
            input.sendKeys(value);
        }
    }
}
