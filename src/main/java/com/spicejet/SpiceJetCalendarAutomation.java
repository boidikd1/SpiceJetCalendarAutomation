package com.spicejet;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class SpiceJetCalendarAutomation {

	private static final String URL = "https://www.spicejet.com/";
	private static final Duration TIMEOUT = Duration.ofSeconds(30);

	public static void main(String[] args) {
		ChromeOptions options = new ChromeOptions();
		options.addArguments("--start-maximized");
		if ("true".equalsIgnoreCase(System.getenv("CI"))) {
			String chromeBinary = System.getenv("CHROME_BIN");
			if (chromeBinary != null && !chromeBinary.isBlank()) {
				options.setBinary(chromeBinary);
			}
			options.addArguments("--headless=new", "--window-size=1920,1080",
					"--disable-gpu", "--no-sandbox", "--disable-dev-shm-usage");
		}
		WebDriver driver = new ChromeDriver(options);

		try {
			WebDriverWait wait = new WebDriverWait(driver, TIMEOUT);
			driver.get(URL);

			selectCity(wait, "From", "Mum", "Mumbai");
			selectCity(wait, "To", "Pun", "Pune");
			selectDate(driver, wait, LocalDate.now().plusMonths(2), 10);
		} finally {
			driver.quit();
		}
	}

	private static void selectCity(WebDriverWait wait, String fieldName,
			String searchText, String cityName) {
		By inputLocator = By.xpath("//div[text()='" + fieldName
				+ "']/following-sibling::div/input");

		WebElement cityInput = wait.until(
				ExpectedConditions.elementToBeClickable(inputLocator));
		cityInput.clear();
		cityInput.sendKeys(searchText);

		By cityOption = By.xpath("//div[contains(normalize-space(), '" + cityName + "')]"
				+ "[.//div or @role='option']");
		wait.until(ExpectedConditions.elementToBeClickable(cityOption)).click();
	}

	private static void selectDate(WebDriver driver, WebDriverWait wait,
			LocalDate targetDate, int day) {
		By calendarLocator = By.xpath("//div[@data-testid='undefined-calendar-picker']");
		wait.until(ExpectedConditions.visibilityOfElementLocated(calendarLocator));

		String targetMonth = targetDate.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
		int targetYear = targetDate.getYear();
		By targetMonthLocator = By.xpath(
				"//div[@data-testid='undefined-month-" + targetMonth + "-" + targetYear + "']");

		for (int i = 0; i < 12 && driver.findElements(targetMonthLocator).isEmpty(); i++) {
			WebElement calendar = wait.until(
					ExpectedConditions.visibilityOfElementLocated(calendarLocator));
			java.util.List<WebElement> nextButtons = calendar.findElements(
					By.xpath(".//*[local-name()='svg' and @data-testid='svg-img']"));
			if (nextButtons.isEmpty()) {
				throw new IllegalStateException("Calendar next button was not found");
			}
			wait.until(ExpectedConditions.elementToBeClickable(
					nextButtons.get(nextButtons.size() - 1))).click();
		}

		WebElement monthCalendar = wait.until(
				ExpectedConditions.visibilityOfElementLocated(targetMonthLocator));
		By dateLocator = By.xpath(".//div[normalize-space(text())='" + day + "']");
		WebElement targetDateElement = wait.until(driverToWait -> monthCalendar.findElements(dateLocator)
				.stream()
				.filter(WebElement::isDisplayed)
				.filter(WebElement::isEnabled)
				.findFirst()
				.orElse(null));
		targetDateElement.click();
	}
}