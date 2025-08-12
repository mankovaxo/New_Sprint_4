package pom;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class MainPage {
    private static final Duration DEFAULT_WAIT = Duration.ofSeconds(15);
    private static final String URL = "https://qa-scooter.praktikum-services.ru/";

    private final By orderUpperButton = By.xpath("//div[contains(@class, 'Header_Nav')]//button[contains(@class, 'Button_Button')]");
    private final By orderLowerButton = By.xpath("//div[contains(@class, 'Home_FinishButton')]//button[contains(@class, 'Button_Button')]");
    private final By popUpCookieWindow = By.xpath("//div[contains(@class,'App_CookieConsent')]");
    private final By acceptCookieButton = By.xpath("//button[contains(@class,'App_CookieButton')]");
    private final String accordionHeadingXpath = "//div[contains(@class, 'Home_FAQ')]/div[@class='accordion']//div[@id='accordion__heading-%d']";
    private final String accordionPanelXpath = "//div[contains(@class, 'Home_FAQ')]/div[@class='accordion']//div[@id='accordion__panel-%d']";

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final JavascriptExecutor jsExecutor;

    public MainPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, DEFAULT_WAIT);
        this.jsExecutor = (JavascriptExecutor) driver;
    }

    public MainPage open() {
        driver.get(URL);
        return this;
    }

    public MainPage closeCookiePopUpWindow() {
        try {
            // Ожидаем появления окна и кнопки
            WebElement button = wait.until(driver -> {
                WebElement btn = driver.findElement(acceptCookieButton);
                return (btn.isDisplayed() && btn.isEnabled()) ? btn : null;
            });

            // Клик через JavaScript для обхода перекрытия
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", button);
            return this;
        } catch (Exception e) {
            throw new RuntimeException("Не удалось закрыть окно кук", e);
        }
    }

    public void clickToExpandTextBySequenceNumber(int number) {
        By headingLocator = By.xpath(String.format(accordionHeadingXpath, number));
        WebElement heading = wait.until(ExpectedConditions.presenceOfElementLocated(headingLocator));

        if ("false".equals(heading.getAttribute("aria-expanded"))) {
            jsExecutor.executeScript("arguments[0].scrollIntoView(true);", heading);
            heading.click();
        }
    }

    public boolean checkExpandedText(int number, String expectedTextValue) {
        By panelLocator = By.xpath(String.format(accordionPanelXpath, number));
        By headingLocator = By.xpath(String.format(accordionHeadingXpath, number));

        clickToExpandTextBySequenceNumber(number);

        WebElement panel = wait.until(ExpectedConditions.visibilityOfElementLocated(panelLocator));
        String actualText = panel.getText().trim();

        if (!expectedTextValue.equals(actualText)) {
            throw new AssertionError(String.format(
                    "Текст не совпадает:\nОжидалось: %s\nФактически: %s",
                    expectedTextValue, actualText));
        }
        return true;
    }

    public void clickUpperOrderButton() {
        wait.until(ExpectedConditions.elementToBeClickable(orderUpperButton)).click();
    }

    public void clickLowerOrderButton() {
        WebElement button = wait.until(ExpectedConditions.presenceOfElementLocated(orderLowerButton));
        jsExecutor.executeScript("arguments[0].scrollIntoView(true);", button);
        wait.until(ExpectedConditions.elementToBeClickable(button)).click();
    }
}