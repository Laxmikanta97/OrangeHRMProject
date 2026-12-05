package com.orangehrm.base;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.asserts.SoftAssert;

import com.orangehrm.actiondriver.ActionDriver;
import com.orangehrm.utilities.ExtentManager;
import com.orangehrm.utilities.LoggerManager;

public class BaseClass {
	protected static Properties prop;
	private static ThreadLocal<WebDriver> driver = new ThreadLocal<>();
	private static ThreadLocal<ActionDriver> actionDriver = new ThreadLocal<>();
	public static final Logger logger = LoggerManager.getLogger(BaseClass.class);
	protected ThreadLocal<SoftAssert> softAssert = ThreadLocal.withInitial(SoftAssert::new);

	// Getter method for soft assert
	public SoftAssert getSoftAssert() {
		return softAssert.get();
	}

	// load the congif file
	@BeforeSuite
	public void loadConfig() throws IOException {
		// Load the configuration file
		prop = new Properties();
		FileInputStream fis = new FileInputStream(
				System.getProperty("user.dir") + "/src/main/resources/config.properties");
		prop.load(fis);
		logger.info("config.properties file loaded");
		// start the extent report
		// ExtentManager.getRepoerter(); --This has been implemented in TestListener
	}

	@BeforeMethod
	public synchronized void setup() throws IOException {
		System.out.println("Setting up webDriver for:" + this.getClass().getSimpleName());
		launchBrowser();
		configureBrowser();
		staticWait(2);
		logger.info("WebDriver Initialized and Browser Maximized");
		logger.trace("This is a Trace message");
		logger.error("This is a error message");
		logger.debug("This is a debug message");
		logger.fatal("This is a fatal message");
		logger.warn("This is a warm message");

		// initialize ActionDriver for the current thread
		actionDriver.set(new ActionDriver(getDriver()));
		logger.info("Action driver initialised for thread :" + Thread.currentThread().getId());

	}

	// Intialise the webdriver based on browser defined in config.properties
	private synchronized void launchBrowser() {
		String browser = prop.getProperty("browser");

		if (browser.equalsIgnoreCase("chrome")) {
			ChromeOptions options = new ChromeOptions();
			options.addArguments("--headless=new");
		    //options.addArguments("--window-size=1920,1080");
		    options.addArguments("--disable-notifications");
		    options.addArguments("--disable-dev-shm-usage");
		    options.addArguments("--no-sandbox");
		    options.addArguments("--disable-gpu");
		    driver.set(new ChromeDriver(options));
			ExtentManager.registerDriver(getDriver());
			logger.info("ChromeDriver Instance is created.");
		} else if (browser.equalsIgnoreCase("firefox")) {
			FirefoxOptions options = new FirefoxOptions();
			options.addArguments("--headless"); // run firefox in headless mode
			options.addArguments("--disable-gpu"); // Disable GPU rendering( in headless mode )
			options.addArguments("--window-size=1920,1080");// set window size
			options.addArguments("--disable-notifications"); // Disable browser notification
			options.addArguments("--no-sandbox"); // Required for some CI/CD environments
			options.addArguments("--disable-dev-shm-usage"); // Prevent crashes in container
			// driver.set(new FirefoxDriver());
			driver.set(new FirefoxDriver(options));
			ExtentManager.registerDriver(getDriver());
			logger.info("FirefoxDriver Instance is created.");
		} else if (browser.equalsIgnoreCase("edge")) {
			EdgeOptions options = new EdgeOptions();
			options.addArguments("--headless"); // run Edge in headless mode
			options.addArguments("--disable-gpu"); // Disable GPU accelaration
			options.addArguments("--window-size=1920,1080");// set window size
			options.addArguments("--disable-notifications"); // Disable browser notification
			options.addArguments("--no-sandbox"); // Required for some CI/CD environments
			options.addArguments("--disable-dev-shm-usage"); // Prevent crashes in container
			// driver.set(new EdgeDriver());
			driver.set(new EdgeDriver(options));
			ExtentManager.registerDriver(getDriver());
			logger.info("EdgeDriver Instance is created.");

		} else {
			throw new IllegalArgumentException("Erro in browser config" + browser);
		}
	}

	// method is to configure browser settings as implicitwait,maximize the browser
	// and naviagte to url
	private void configureBrowser() {
		// Implicit wait
		int implicitwait = Integer.parseInt(prop.getProperty("implicitwait"));
		getDriver().manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitwait));

		// Maximize windows
		getDriver().manage().window().maximize();

		// Navigate to url
		try {
			getDriver().get(prop.getProperty("url"));
		} catch (Exception e) {

			System.out.println("Failed to navigate to url:" + e.getMessage());
		}
	}

	@AfterMethod
	public synchronized void tearDown() {
		if (getDriver() != null) {
			try {
				getDriver().quit();
			} catch (Exception e) {
				System.out.println("Unable to quit the driver" + e.getMessage());
			}
		}
		logger.info("WebDriver instance is closed");
		driver.remove();
		actionDriver.remove();
		// ExtentManager.endTest(); --This has been implemented in TestListener
	}

	// Getter method for webdriver
	public static WebDriver getDriver() {
		if (driver.get() == null) {
			System.out.println("Webdriver is not intialized");
			throw new IllegalStateException("webDriver is not initialised");
		}
		return driver.get();
	}

	// Getter method for ActionDriver
	public static ActionDriver getActionDriver() {
		if (actionDriver.get() == null) {
			System.out.println("actionDriver is not intialized");
			throw new IllegalStateException("actionDriver is not initialised");
		}
		return actionDriver.get();
	}

	/*
	 * public void setDriver(ThreadLocal<WebDriver> driver) { this.driver = driver;
	 * }
	 */

	// static wait for pause
	public void staticWait(int seconds) {
		LockSupport.parkNanos(TimeUnit.SECONDS.toNanos(seconds));
	}

	// prop getter method
	public static Properties getProp() {
		return prop;
	}

	// prop setter method
	public void setProp() {

	}
}
