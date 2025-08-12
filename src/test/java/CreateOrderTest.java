import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import io.github.bonigarcia.wdm.WebDriverManager;
import pom.MainPage;
import popUpWindows.ConfirmOrderPopUpWindow;
import popUpWindows.SuccessPopUpWindow;

import static org.junit.jupiter.api.Assertions.*;

public class CreateOrderTest {
    private WebDriver driver;

    @BeforeEach
    public void init() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.setCapability("se:cdpVersion", "118");
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--no-sandbox", "--headless", "--disable-dev-shm-usage");
        driver = new ChromeDriver(options);
    }

    public static Object[][] testData() {
        return new Object[][] {
                {"Иван", "Игорев", "ул. Достоевского", 1, "Бульвар Рокоссовского", "+79173320401", "02.05.2025", "сутки"},
                {"Игорь", "Иванов", "ул. Селениума", 2, "Черкизовская", "+79173320402", "03.04.2025", "двое суток"}
        };
    }

    @ParameterizedTest
    @MethodSource("testData")
    public void createOrderWithUpperButtonTest(String name, String surname, String address,
                                           int metroNumber, String metroStation,
                                           String telephoneNumber, String date, String duration) {
        performOrderTest(name, surname, address, metroNumber, metroStation,
                telephoneNumber, date, duration, true);
    }

    @ParameterizedTest
    @MethodSource("testData")
    public void createOrderWithLowerButtonTest(String name, String surname, String address,
                                           int metroNumber, String metroStation,
                                           String telephoneNumber, String date, String duration) {
        performOrderTest(name, surname, address, metroNumber, metroStation,
                telephoneNumber, date, duration, false);
    }

    private void performOrderTest(String name, String surname, String address,
                                  int metroNumber, String metroStation,
                                  String telephoneNumber, String date, String duration,
                                  boolean useUpperButton) {
        try {
            MainPage mainPage = new MainPage(driver);
            mainPage.open().closeCookiePopUpWindow();

            if (useUpperButton) {
                mainPage.clickUpperOrderButton();
            } else {
                mainPage.clickLowerOrderButton();
            }

            OrderForm orderForm = new OrderForm(driver);
            orderForm.fieldFirstFormForOrder(name, surname, address, metroNumber, metroStation, telephoneNumber)
                    .clickNextButton()
                    .fieldSecondFormForOrder(date, duration)
                    .clickOrderButton();

            verifyOrderConfirmation();
        } catch (Exception e) {
            fail("Тест упал с ошибкой: " + e.getMessage());
        }
    }

    private void verifyOrderConfirmation() {
        ConfirmOrderPopUpWindow confirmWindow = new ConfirmOrderPopUpWindow(driver);
        assertTrue(confirmWindow.checkIsOpened(), "Подтверждающее окно не открылось");
        confirmWindow.clickAcceptButton();

        SuccessPopUpWindow successWindow = new SuccessPopUpWindow(driver);
        assertTrue(successWindow.checkIsOpened(), "Окно успеха не открылось");

        String statusText = successWindow.getStatusOrderText();
        System.out.println("Текст статуса заказа: " + statusText);

        assertTrue(successWindow.checkOrderState(),
                "Не удалось подтвердить статус заказа. Текст: " + statusText);
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}