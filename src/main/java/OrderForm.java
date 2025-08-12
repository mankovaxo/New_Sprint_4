import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class OrderForm {
    private static final Duration DEFAULT_WAIT = Duration.ofSeconds(10);
    private final By nameTextField = By.xpath("//div[contains(@class,'Input_InputContainer')]//input[@placeholder='* Имя']");
    private final By surnameTextField = By.xpath("//div[contains(@class,'Input_InputContainer')]//input[@placeholder='* Фамилия']");
    private final By deliveryAddressTextField = By.xpath("//div[contains(@class,'Input_InputContainer')]//input[@placeholder='* Адрес: куда привезти заказ']");
    private final By metroStationCombobox = By.className("select-search__input");
    private final By telephoneNumberTextField = By.xpath("//div[contains(@class,'Input_InputContainer')]//input[@placeholder='* Телефон: на него позвонит курьер']");
    private final By orderNextButton = By.xpath("//div[contains(@class,'Order_NextButton')]/button");
    private final By dateTextField = By.xpath("//div[contains(@class, 'react-datepicker')]//input");
    private final By durationComboboxDropDownArrow = By.xpath("//span[@class='Dropdown-arrow']");
    private final By orderButton = By.xpath("//div[contains(@class, 'Order_Buttons')]/button[contains(text(), 'Заказать')]");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public OrderForm(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, DEFAULT_WAIT);
    }

    public void enterOrderName(String name) {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(nameTextField));
        element.clear();
        element.sendKeys(name);
    }
    public void enterOrderSurname(String surname) {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(surnameTextField));
        element.clear();
        element.sendKeys(surname);
    }
    public void enterOrderDeliveryAddress(String address) {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(deliveryAddressTextField));
        element.clear();
        element.sendKeys(address);
    }

    public void enterOrderTelephoneNumber(String telephoneNumber) {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(telephoneNumberTextField));
        element.clear();
        element.sendKeys(telephoneNumber);
    }

    public void chooseMetroStation(int metroNumber, String metroStationName) {
        wait.until(ExpectedConditions.elementToBeClickable(metroStationCombobox)).click();

        By metroOptionLocator = By.xpath(String.format(
                "//button[@value=%d]//div[contains(text(), '%s')]",
                metroNumber, metroStationName));

        WebElement metroOption = wait.until(ExpectedConditions.elementToBeClickable(metroOptionLocator));
        ((JavascriptExecutor)driver).executeScript("arguments[0].scrollIntoView(true);", metroOption);
        metroOption.click();
    }

    public OrderForm fieldFirstFormForOrder(String name, String surname, String address,
                                            int metroNumber, String metroStation,
                                            String telephoneNumber) {
        enterOrderName(name);
        enterOrderSurname(surname);
        enterOrderDeliveryAddress(address);
        chooseMetroStation(metroNumber, metroStation);
        enterOrderTelephoneNumber(telephoneNumber);
        return this;
    }

    public OrderForm clickNextButton() {
        wait.until(ExpectedConditions.elementToBeClickable(orderNextButton)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(dateTextField));
        return this;
    }

    public void enterOrderDate(String date) {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(dateTextField));
        element.clear();
        element.sendKeys(date);
    }

    public void chooseDuration(String duration) {
        wait.until(ExpectedConditions.elementToBeClickable(durationComboboxDropDownArrow)).click();

        By durationOptionLocator = By.xpath(String.format(
                "//div[@class='Dropdown-menu']/div[contains(text(), '%s')]",
                duration));

        wait.until(ExpectedConditions.elementToBeClickable(durationOptionLocator)).click();
    }

    public OrderForm fieldSecondFormForOrder(String date, String duration) {
        enterOrderDate(date);
        chooseDuration(duration);
        return this;
    }
    public OrderForm clickOrderButton() {
        wait.until(ExpectedConditions.elementToBeClickable(orderButton)).click();
        return this;
    }
}