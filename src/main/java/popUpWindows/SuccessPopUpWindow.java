package popUpWindows;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class SuccessPopUpWindow extends PopUpWindow {
    private static final Duration DEFAULT_WAIT_TIMEOUT = Duration.ofSeconds(20);
    private final By popUpWindowLocator = By.xpath("//div[contains(@class,'Order_Modal_')]");
    private final By statusOrderTextLocator = By.xpath("//div[contains(text(),'Заказ оформлен')]");
    private final WebDriver driver;
    private final WebDriverWait wait;

    public SuccessPopUpWindow(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, DEFAULT_WAIT_TIMEOUT);
    }
    @Override
    public boolean checkIsOpened() {
        try {
            WebElement popup = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(popUpWindowLocator));
            return popup.isDisplayed();
        } catch (Exception e) {
            System.err.println("Окно успеха не открылось: " + e.getMessage());
            return false;
        }
    }
    public boolean checkOrderState() {
        try {
            WebElement statusElement = wait.until(d -> {
                WebElement el = d.findElement(statusOrderTextLocator);
                return el.isDisplayed() ? el : null;
            });
            return statusElement.getText().contains("Заказ оформлен");
        } catch (Exception e) {
            System.err.println("Диагностика: " + driver.findElement(popUpWindowLocator).getText());
            return false;
        }
    }

    public String getStatusOrderText() {
        try {
            WebElement statusElement = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(statusOrderTextLocator));
            return statusElement.getText();
        } catch (Exception e) {
            System.err.println("Не удалось получить текст статуса: " + e.getMessage());
            return "Текст статуса не доступен";
        }
    }
    public By getStatusOrderLocator() {
        return statusOrderTextLocator;
    }
}