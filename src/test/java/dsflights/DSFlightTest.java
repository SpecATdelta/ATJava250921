package dsflights;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.SelenideElement;
import dsflights.assets.AssetUser;
import dsflights.pages.DSFlightSearchPage;
import dsflights.pages.DSFlightsFoundPage;
import dsflights.pages.DSFlightsLoginPage;
import dsflights.pages.DSFlightsRegPage;
import org.junit.jupiter.api.*;

import java.util.ArrayList;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.*;
import static dsflights.assets.AssetDate.getDateDayOfWeek;

@TestMethodOrder(MethodOrderer.MethodName.class)
@DisplayName("FlightTests")
public class DSFlightTest {

    static ArrayList<AssetUser> credentials = new ArrayList<>();

    static String url = "https://slqa.ru/cases/DeepSeekFlights/";
//    static String url = "http://localhost:8000/LoginForm.html";

    static SelenideElement flightForm;
    static SelenideElement departure;
    static SelenideElement departureCity;
    static SelenideElement arrivalCity;

    @BeforeAll
    static void before_all(TestInfo test_info) {
        credentials.add(new AssetUser("standard_user", "stand_pass1", "Иванов Иван Иванович", "1234 567890", "ivanov@example.com", "+7 (123) 456-7890"));
        credentials.add(new AssetUser("locked_out_user", "lock_pass2", "Петров Петр Петрович", "2345 678901", "petrov@example.com", "+7 (234) 567-8901"));
        credentials.add(new AssetUser("problem_user", "prob_pass3", "Сидорова Анна Владимировна", "3456 789012", " sidorova@example.com", "+7 (345) 678-9012"));
        credentials.add(new AssetUser("performance_glitch_user", "perf_pass4", "Кузнецов Дмитрий Сергеевич", "4567 890123", "kuznetsov@example.com", "+7 (456) 789-0123"));
        credentials.add(new AssetUser("error_user", "erro_pass5", "Смирнова Елена Александровна", "5678 901234", "smirnova@example.com", "+7 (567) 890-1234"));
        credentials.add(new AssetUser("visual_user", "visu_pass6", "Федоров Алексей Николаевич", "6789 012345", "fedorov@example.com", "+7 (678) 901-2345"));

        System.out.println(test_info.getDisplayName() + " -");
        Configuration.browser = (System.getenv("browser") != null) ? System.getenv("browser") : "firefox";
//        Configuration.headless = true;
        open(url);

        flightForm = $x("//div[@id='flightForm']");
        departure = $x("//input[@id='departureDate']");
        departureCity = $x("//select[@id='departureCity']");
        arrivalCity = $x("//select[@id='arrivalCity']");
    }

    @BeforeEach
    void beforeEach() {
    }

    @AfterEach
    void afterEach() {
//        closeWindow();
    }

    @AfterAll
    static void afterAll() {
        closeWindow();
    }

    @DisplayName("POM-0.1.1 Успешный логин")
    @Test
    void test011() {
        DSFlightsLoginPage dsFlightsLoginPage = new DSFlightsLoginPage(credentials)
                .login(credentials.getFirst().username(), credentials.getFirst().password())
                .verifyLogin("Вход в систему выполнен успешно! Загрузка...", false);
        flightForm.shouldBe(visible);
        dsFlightsLoginPage.logout();
    }

    @DisplayName("POM-0.1.2  Проверить вход с корректными данными")
    @Test
    void test012() {
        new DSFlightsLoginPage(credentials).login(credentials.getFirst().username(), "")
                .verifyLogin("Password is required.", true);
    }

    @DisplayName("POM-0.1.3 Проверить вход с пустыми полями")
    @Test
    void test013() {
        new DSFlightsLoginPage(credentials).login("", "")
                .verifyLogin("Username and Password are required.", true);
    }

    @DisplayName("POM-0.1.4 Проверить вход заблокированного пользователя")
    @Test
    void test014() {
        AssetUser lockedUser = credentials.stream().filter(u -> u.username().equals("locked_out_user")).toList().getFirst();
        new DSFlightsLoginPage(credentials).login(lockedUser.username(), lockedUser.password())
                .verifyLogin("Пользователь заблокирован", true);
    }

    @DisplayName("POM-0.1.5 Проверить кнопку выхода")
    @Test
    void test015() {
        new DSFlightsLoginPage(credentials).login(credentials.getFirst().username(), credentials.getFirst().password())
                .logout();
        flightForm.shouldNotBe(visible);
    }

    @DisplayName("POM-0.2.1 Тестирование формы поиска. Проверить поиск с валидными данными")
    @Test
    void test021() {
        DSFlightsLoginPage dsFlightsLoginPage = new DSFlightsLoginPage(credentials)
                .login(credentials.getFirst().username(), credentials.getFirst().password());
        new DSFlightSearchPage()
                .findFlight("Казань", "Париж", getDateDayOfWeek(2));
        new DSFlightsFoundPage()
                .verifySuccessfullFound()
                .verifyFlightFound();

        dsFlightsLoginPage.logout();
    }

    @DisplayName("POM-0.2.2 Проверить поиск без указания даты && POM-0.2.3 Проверить поиск с прошедшей датой")
    @Test
    void test022_023() {
        DSFlightsLoginPage dsFlightsLoginPage = new DSFlightsLoginPage(credentials)
                .login(credentials.getFirst().username(), credentials.getFirst().password());
        new DSFlightSearchPage()
                .findFlight("Казань", "Париж", "")
                .dateLess()
                .findFlight("Казань", "Париж", "2025-10-14")
                .datePass();

        dsFlightsLoginPage.logout();
    }

    @DisplayName("POM-0.2.4 Проверить отображение сообщения Рейсов не найдено")
    @Test
    void test024() {
        DSFlightsLoginPage dsFlightsLoginPage = new DSFlightsLoginPage(credentials)
                .login(credentials.getFirst().username(), credentials.getFirst().password());
        new DSFlightSearchPage()
                .findFlight("Казань", "Париж", getDateDayOfWeek(1));
        new DSFlightsFoundPage()
                .verifyUnSuccessFound();

        dsFlightsLoginPage.logout();
    }

    @DisplayName("POM-0.3.1 Проверить отображение найденных рейсов")
    @Test
    void test031() {
        DSFlightsLoginPage dsFlightsLoginPage = new DSFlightsLoginPage(credentials)
                .login(credentials.getFirst().username(), credentials.getFirst().password());
        new DSFlightSearchPage()
                .findFlight("Казань", "Париж", getDateDayOfWeek(2));
        new DSFlightsFoundPage()
                .countSuccessFound();

        dsFlightsLoginPage.logout();
    }

    @DisplayName("POM-0.3.2 Проверить сортировку по времени")
    @Test
    void test032() {
        DSFlightsLoginPage dsFlightsLoginPage = new DSFlightsLoginPage(credentials)
                .login(credentials.getFirst().username(), credentials.getFirst().password());
        new DSFlightSearchPage()
                .findFlight("Казань", "Париж", getDateDayOfWeek(2));
        new DSFlightsFoundPage()
                .sortTimeFound();

        dsFlightsLoginPage.logout();
    }

    @DisplayName("POM-0.3.3 Проверить сортировку по цене")
    @Test
    void test033() {
        DSFlightsLoginPage dsFlightsLoginPage = new DSFlightsLoginPage(credentials)
                .login(credentials.getFirst().username(), credentials.getFirst().password());
        new DSFlightSearchPage()
                .findFlight("Казань", "Париж", getDateDayOfWeek(2));
        new DSFlightsFoundPage()
                .sortPriceFound();

        dsFlightsLoginPage.logout();
    }

    @DisplayName("POM-0.3.4 Проверить кнопку Новый поиск")
    @Test
    void test034() {
        DSFlightsLoginPage dsFlightsLoginPage = new DSFlightsLoginPage(credentials)
                .login(credentials.getFirst().username(), credentials.getFirst().password());
        new DSFlightSearchPage()
                .findFlight("Казань", "Париж", getDateDayOfWeek(2));
        new DSFlightsFoundPage()
                .newSearchBtn();

        dsFlightsLoginPage.logout();
    }

    @DisplayName("POM-0.4.1 Проверить переход к форме регистрации")
    @Test
    void test041() {
        DSFlightsLoginPage dsFlightsLoginPage = new DSFlightsLoginPage(credentials)
                .login(credentials.getFirst().username(), credentials.getFirst().password());
        new DSFlightSearchPage()
                .findFlight("Казань", "Париж", getDateDayOfWeek(2));
        new DSFlightsFoundPage()
                .regBtnClick();

        dsFlightsLoginPage.logout();
    }

    @DisplayName("POM-0.4.2  Проверить автозаполнение данных пользователя")
    @Test
    void test042() {
        DSFlightsLoginPage dsFlightsLoginPage = new DSFlightsLoginPage(credentials)
                .login(credentials.getFirst().username(), credentials.getFirst().password());
        new DSFlightSearchPage()
                .findFlight("Казань", "Париж", getDateDayOfWeek(2));
        new DSFlightsFoundPage()
                .regBtnClick();
        new DSFlightsRegPage(credentials, 0)
                .checkFields();

        dsFlightsLoginPage.logout();
    }

    @DisplayName("POM-0.4.3   Проверить валидацию полей: 4.3.1. ФИО (только русские буквы),  4.3.2. Паспорт (только цифры и пробелы)")
    @Test
    void test043() {
        DSFlightsLoginPage dsFlightsLoginPage = new DSFlightsLoginPage(credentials)
                .login(credentials.getFirst().username(), credentials.getFirst().password());
        new DSFlightSearchPage()
                .findFlight("Казань", "Париж", getDateDayOfWeek(2));
        new DSFlightsFoundPage()
                .regBtnClick();
        new DSFlightsRegPage(credentials, 0)
                .checkFieldsValidChars()
                .checkFieldsValidNumbers()
                .checkFieldsInValidChars()
                .checkFieldsInValidNumbers();

        dsFlightsLoginPage.logout();
    }

    @DisplayName("POM-0.4.4   Проверить отправку формы с пустыми полями")
    @Test
    void test044() {
        DSFlightsLoginPage dsFlightsLoginPage = new DSFlightsLoginPage(credentials)
                .login(credentials.getFirst().username(), credentials.getFirst().password());
        new DSFlightSearchPage()
                .findFlight("Казань", "Париж", getDateDayOfWeek(2));
        new DSFlightsFoundPage()
                .regBtnClick();
        new DSFlightsRegPage(credentials, 0)
                .checkEmptyFields();

        dsFlightsLoginPage.logout();
    }

    @DisplayName("POM-0.4.5 Проверить успешную регистрацию  Проверить кнопку Вернуться к найденным рейсам")
    @Test
    void test045() {
        DSFlightsLoginPage dsFlightsLoginPage = new DSFlightsLoginPage(credentials)
                .login(credentials.getFirst().username(), credentials.getFirst().password());
        new DSFlightSearchPage()
                .findFlight("Казань", "Париж", getDateDayOfWeek(2));
        DSFlightsFoundPage dsFlightsFoundPage = new DSFlightsFoundPage()
                .regBtnClick();
        new DSFlightsRegPage(credentials, 0)
                .checkFields()
                .checkSuccessfulReg()
                .checkSuccessfulRegBack();
        dsFlightsFoundPage
                .verifySuccessfullFound();
        dsFlightsLoginPage.logout();
    }
}
