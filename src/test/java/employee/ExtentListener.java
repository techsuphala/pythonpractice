package employee;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

public final class ExtentListener implements ITestListener {
    private final ExtentReports report = new ExtentReports();

    public ExtentListener() {
        report.attachReporter(new ExtentSparkReporter("target/extent-report.html"));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        report.createTest(result.getName()).pass("Passed");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        report.createTest(result.getName()).fail(result.getThrowable());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        var test = report.createTest(result.getName());
        if (result.getThrowable() == null) {
            test.skip("Skipped");
        } else {
            test.skip(result.getThrowable());
        }
    }

    @Override
    public void onFinish(ITestContext context) {
        report.flush();
    }
}
