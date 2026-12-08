package employee;

import java.util.List;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

@Listeners(ExtentListener.class)
public final class EmployeeTest {
    private static final String ALEX_EMAIL = "alex@example.com";
    private WebDriver driver;
    private LoginPage login;
    private EmployeePage directory;

    @BeforeMethod
    public void openApp() {
        ChromeOptions options = new ChromeOptions();
        if (Boolean.getBoolean("headless")) {
            options.addArguments("--headless=new", "--window-size=1440,1000");
        }
        String browserBinary = System.getProperty("chrome.binary");
        if (browserBinary != null) {
            options.setBinary(browserBinary);
        }

        // A new browser profile per test keeps localStorage isolated.
        driver = new ChromeDriver(options);
        driver.get(System.getProperty("baseUrl", "http://127.0.0.1:5500/application/index.html"));
        login = new LoginPage(driver);
        directory = new EmployeePage(driver);
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    @Test
    public void validLoginAndLogout() {
        signIn();
        directory.signOut();
        assertTrue(login.isVisible());
    }

    @Test
    public void invalidLoginShowsError() {
        login.signIn("admin", "wrong-password");
        assertEquals(login.error(), "Invalid username or password.");
        assertTrue(login.isVisible());
    }

    @Test
    public void addedEmployeeIsVisibleAfterRefresh() {
        signIn();
        addAlex();
        driver.navigate().refresh();
        directory.waitUntilVisible();
        assertEquals(directory.visibleNames(), List.of("Alex Rivera"));
        assertEquals(directory.department(ALEX_EMAIL), "Engineering");
    }

    @Test
    public void searchFiltersEmployees() {
        signIn();
        addAlex();
        directory.save("Morgan Lee", "morgan@example.com", "Finance");
        directory.search("FINANCE");
        assertEquals(directory.visibleNames(), List.of("Morgan Lee"));
        directory.search("missing");
        assertTrue(directory.visibleNames().isEmpty());
    }

    @Test
    public void editUpdatesEmployee() {
        signIn();
        addAlex();
        directory.edit(ALEX_EMAIL);
        directory.save("Alex Rivera", ALEX_EMAIL, "Operations");
        assertEquals(directory.department(ALEX_EMAIL), "Operations");
        assertEquals(directory.visibleNames(), List.of("Alex Rivera"));
    }

    @Test
    public void confirmedDeleteRemovesEmployee() {
        signIn();
        addAlex();
        assertEquals(directory.visibleNames(), List.of("Alex Rivera"));
        directory.delete(ALEX_EMAIL);
        assertTrue(directory.visibleNames().isEmpty());
    }

    @Test
    public void missingRequiredFieldsShowError() {
        signIn();
        directory.save("", "", "");
        assertEquals(directory.error(), "Name, email and department are required.");
        assertTrue(directory.visibleNames().isEmpty());
    }

    @Test
    public void duplicateEmailIsRejectedRegardlessOfCase() {
        signIn();
        addAlex();
        directory.save("Morgan Lee", "ALEX@example.com", "Finance");
        assertEquals(directory.error(), "An employee with this email already exists.");
        assertEquals(directory.visibleNames(), List.of("Alex Rivera"));
    }

    private void signIn() {
        login.signIn("admin", "admin123");
        directory.waitUntilVisible();
    }

    private void addAlex() {
        directory.save("Alex Rivera", ALEX_EMAIL, "Engineering");
    }
}
