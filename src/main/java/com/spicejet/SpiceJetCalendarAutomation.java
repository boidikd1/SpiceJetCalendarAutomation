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

	public static void main(String[] args) {
		ChromeOptions chromeoptions=new ChromeOptions();
		chromeoptions.addArguments("--start-maximized");
		WebDriver wd=new ChromeDriver(chromeoptions);
		wd.get("https://www.spicejet.com/");
		//wd.manage().window().maximize();
		By source=By.xpath("//div[text()='From']/following-sibling::div/input");
		WebDriverWait wait=new WebDriverWait(wd, Duration.ofSeconds(30));
		WebElement fromCityTextbox=wait.until(ExpectedConditions.visibilityOfElementLocated(source));
		fromCityTextbox.sendKeys("Mum");
		By destination=By.xpath("//div[text()='To']/following-sibling::div/input");
		WebElement ToCityTextbox=wait.until(ExpectedConditions.visibilityOfElementLocated(destination));
		ToCityTextbox.sendKeys("Pun");
		
		By CalendarPickerLocator=By.xpath("//div[@data-testid=\"undefined-calendar-picker\"]");
		WebElement CalendarPicker=wait.until(ExpectedConditions.visibilityOfElementLocated(CalendarPickerLocator));
		
		By nextButtonLocator=By.xpath(".//*[local-name()='svg' and @data-testid=\"svg-img\"]");
		WebElement nextButton=CalendarPicker.findElement(nextButtonLocator);
		nextButton.click();
		
		LocalDate localDate=LocalDate.now();
		localDate=localDate.plusMonths(2);
		String month=localDate.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
		int year=localDate.getYear();
		
		By monthCalendarLocator=By.xpath("//div[@data-testid=\"undefined-month-"+month+"-"+year+"\"]");
		WebElement monthCalendar=wait.until(ExpectedConditions.visibilityOfElementLocated(monthCalendarLocator));
		By dateLocator=By.xpath(".//div[text()='10']");
		monthCalendar.findElement(dateLocator).click();
		
	}

}
