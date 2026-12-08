# Employee Management with Selenium and TestNG

Build and test a small employee directory. HTML defines the forms and table, CSS styles them, and JavaScript handles sign-in, employee records, validation and search. Employee records live in browser localStorage. The demo uses hard-coded credentials and browser sessionStorage for sign-in. Use sample data in this local practice app.

## 1. Run the web app

1. Extract the ZIP and open the SeleniumEmployeeProject folder in VS Code.
2. Install the Live Server extension if needed.
3. Right-click application/index.html and choose **Open with Live Server**.
4. Open http://127.0.0.1:5500/application/index.html and sign in with username `admin` and password `admin123`.
5. Add a sample employee, refresh, search by department, edit the department, then delete the record. Try saving with blanks or a duplicate email.

If Python 3 is already installed, you can start the app from the project folder with `python3 -m http.server 5500 --bind 127.0.0.1` on macOS or `py -m http.server 5500 --bind 127.0.0.1` on Windows.

## 2. Run the automation

Install JDK 17 or later, Apache Maven and Google Chrome. In the VS Code terminal, run `java -version` and `mvn -version` to check that Java and Maven are on your PATH. Leave the web server running and open a second terminal in the folder containing pom.xml.

```sh
mvn test
```

Maven downloads the Java dependencies on the first run. Selenium Manager resolves ChromeDriver when one is unavailable locally and may need network access. To run in the background, use `mvn test "-Dheadless=true"`. If Live Server opened a different URL, pass the full address, for example `mvn test "-DbaseUrl=http://127.0.0.1:5501/application/index.html"`.

Open `target/extent-report.html` in a browser to view the Extent report. Maven's test output and XML reports are under `target/surefire-reports/`.

## 3. Learn one test at a time

Start with `mvn "-Dtest=EmployeeTest#validLoginAndLogout" test`. Read that method in EmployeeTest.java and follow the call into LoginPage.java. Compare `By.id("username")` with the username input in the HTML. TestNG runs the setup and cleanup around each test, and the page objects hold the Selenium locators and browser interactions. Assertions stay in EmployeeTest.java.

| File | What to look for |
| --- | --- |
| application/index.html | Forms, table and IDs that Selenium uses |
| application/app.js | Form events, validation, persistence and search |
| src/test/java/employee/LoginPage.java | Locators and sign-in actions |
| src/test/java/employee/EmployeePage.java | Form actions, visible rows, explicit waits and the delete confirmation |
| src/test/java/employee/EmployeeTest.java | Eight independent TestNG scenarios and browser setup |
| src/test/java/employee/ExtentListener.java | TestNG results written to the HTML report |

The eight tests cover sign-in and sign-out, invalid credentials, adding and viewing a record after refresh, search, edit, confirmed deletion, required fields and case-insensitive duplicate email validation. Each test starts a fresh browser session with isolated storage.

For a first exercise, add a test that enters an invalid email and checks that the app shows `Enter a valid email address.`. Use the required-field test as a template.
