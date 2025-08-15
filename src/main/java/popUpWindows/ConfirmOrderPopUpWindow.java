package popUpWindows;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class ConfirmOrderPopUpWindow extends PopUpWindow {
    private final By popUpWindow = By.xpath(
            "//div[contains(@class,'Order_Modal_')]");
    private final By acceptButton = By.xpath(
            "//div[contains(@class,'Order_Modal_')]//button[text()='Да']");
    private final WebDriver driver;
    private final WebDriverWait wait;

    public ConfirmOrderPopUpWindow(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }
    @Override
    public boolean checkIsOpened() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(popUpWindow))
                    .isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
    public ConfirmOrderPopUpWindow clickAcceptButton() {
        wait.until(ExpectedConditions.elementToBeClickable(acceptButton))
                .click();
        return this;
    }
}