
package com.sksharma.automation.reporting;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;

import java.util.function.Consumer;

public final class TestLogger {

    private static final ThreadLocal<ExtentTest> EXTENT_TEST =
            new ThreadLocal<>();

    private TestLogger() {
        // Prevent object creation.
    }

    public static void setTest(ExtentTest test) {
        EXTENT_TEST.set(test);
    }

    public static void info(String message) {
        log("info", test -> test.log(Status.INFO, message));
    }

    public static void pass(String message) {
        log("pass", test -> test.pass(message));
    }

    public static void fail(String message) {
        log("failure", test -> test.fail(message));
    }

    public static void fail(Throwable throwable) {
        log("failure", test -> test.fail(throwable));
    }

    public static void skip(String message) {
        log("skip", test -> test.skip(message));
    }

    public static void skip(Throwable throwable) {
        log("skip", test -> test.skip(throwable));
    }

    public static void attachScreenshot(String path) {
        log("screenshot", test ->
                test.addScreenCaptureFromPath(path, "Failure screenshot"));
    }

    public static void removeTest() {
        EXTENT_TEST.remove();
    }

    public static boolean hasTest() {
        return EXTENT_TEST.get() != null;
    }

    private static void log(String event, Consumer<ExtentTest> operation) {
        ExtentTest test = EXTENT_TEST.get();
        if (test == null) {
            recordLoggingFailure(
                    event,
                    new IllegalStateException(
                            "No ExtentTest is associated with the current thread."
                    )
            );
            return;
        }

        try {
            operation.accept(test);
        } catch (RuntimeException | AssertionError loggingFailure) {
            recordLoggingFailure(event, loggingFailure);
        }
    }

    private static void recordLoggingFailure(String event,
                                             Throwable loggingFailure) {
        System.err.println("Unable to write '" + event + "' to Extent report: " + loggingFailure.getMessage());
    }
}
