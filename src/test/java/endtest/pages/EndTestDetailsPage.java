package endtest.pages;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$x;

public class EndTestDetailsPage {
    SelenideElement container = $x("//div[@id='container']");

    public EndTestDetailsPage checkPax(String from, String toDep) {
        container.shouldHave(text(from));
        container.shouldHave(text(toDep));
        return this;
    }
}
