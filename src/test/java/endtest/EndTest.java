package endtest;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.logevents.SelenideLogger;
import endtest.pages.EndTestDetailsPage;
import endtest.pages.EndTestLoginPage;
import endtest.pages.EndTestMainPage;
import io.qameta.allure.selenide.AllureSelenide;
import org.junit.jupiter.api.*;

import static com.codeborne.selenide.Selenide.$x;
import static com.codeborne.selenide.Selenide.closeWindow;

@TestMethodOrder(MethodOrderer.MethodName.class)
@DisplayName("EndTest")
public class EndTest {

    static String from = " Sydney";
    static String toDep = "New York";

    static String url = "https://travel.agileway.net/ -";
    static SelenideElement end = $x("//div[@id='searchMessage']");


    @BeforeAll
    static void before_all(TestInfo test_info) {
        Configuration.browser = (System.getenv("browser") != null) ? System.getenv("browser") : "firefox";
        Configuration.headless = false;
        SelenideLogger.addListener("allure", new AllureSelenide());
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

    @DisplayName("POM-0.1 login")
    @Test
    void test01() {
        EndTestLoginPage endTestLoginPage = new EndTestLoginPage();
        endTestLoginPage.login();
        EndTestMainPage endTestMainPage = new EndTestMainPage();
        endTestMainPage
                .checkLogin()
                .logout();
    }

    @DisplayName("POM-0.2 simple flight")
    @Test
    void test02() {
        EndTestLoginPage endTestLoginPage = new EndTestLoginPage();
        endTestLoginPage.login();
        EndTestMainPage endTestMainPage = new EndTestMainPage();
        endTestMainPage
                .checkLogin()
                .selectSimpleFlight()
                .logout();
    }

    @DisplayName("POM-0.3 Pax details")
    @Test
    void test03() {
        EndTestLoginPage endTestLoginPage = new EndTestLoginPage();
        endTestLoginPage.login();
        EndTestMainPage endTestMainPage = new EndTestMainPage();
        endTestMainPage
                .checkLogin()
                .selectSimpleFlight();
        EndTestDetailsPage endTestDetailsPage = new EndTestDetailsPage();
        endTestDetailsPage.checkPax(from, toDep);
        endTestMainPage.logout();
    }
}
