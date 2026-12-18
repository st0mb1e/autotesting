package qa.tests.mobile;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import qa.config.Config;
import qa.tests.UiTest;

import java.net.MalformedURLException;
import java.net.URI;

abstract class WikipediaTestBase extends UiTest {
    protected void startWikipedia(UiAutomator2Options options) throws MalformedURLException {
        String appPackage = Config.get("mobile.package");
        String udid = Config.get("mobile.udid");
        options.setUdid(udid)
                .setDeviceName(udid)
                .setAppPackage(appPackage)
                .setAppWaitActivity(appPackage + ".*")
                .setNoReset(false)
                .setFullReset(false);
        driver = new AndroidDriver(URI.create(Config.get("mobile.server")).toURL(), options);
    }
}
