import com.codeborne.selenide.Configuration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;

public class CSpecTest {

    @BeforeAll
    static void beforeAll() {
        Configuration.baseUrl = "https://www.specialist.ru/";
        Configuration.browser = "firefox";
        Configuration.pageLoadStrategy = "eager";
        Configuration.browserSize = "1440x1024";
    }

    @BeforeEach
    void setUp() {
        open("");
    }

    @AfterEach
    void tearDown() {
        closeWindow();
    }

    @Test
    void test00() {
        $("#cookieConsent").shouldBe(visible);
        $("#cookieConsent__ok").click();
        $x("//a[@href='/learning-formats']").click(); //Форматы обучения
        $x("//a[@href='/free-learning-new']").click(); //Свободное обучение
        $x("//a[@href='#selectCourse']").click(); //Выбрать курс
        $x("//select[@id='Filter_CategoriesDirectionFilter']").selectOptionByValue("ПРГ"); //Программирование
        $("#sendBtn").click();
        $("body").shouldHave(text("Тестирование ПО"));
    }
}
