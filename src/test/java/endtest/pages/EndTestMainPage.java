package endtest.pages;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$x;

public class EndTestMainPage {
    SelenideElement userNav = $x("//div[@id='user_nav']"),
            flashNotice = $x("//div[@id='flash_notice']"),
            tripType = $x("//input[@name='tripType']"),
            fromPort = $x("//select[@name='fromPort']"),
            toPort = $x("//select[@name='toPort']"),
            departDay = $x("//select[@id='departDay']"),
            departMonth = $x("//select[@id='departMonth']"),
            returnDay = $x("//select[@id='returnDay']"),
            returnMonth = $x("//select[@id='returnMonth']"),
            submit = $x("//input[@type='submit']"),
            flights = $x("//table[@id='flights']"),
            logOut = $x("//a[@href='/logout']");

    public EndTestMainPage checkLogin() {
        userNav.shouldHave(text("agileway "));
        flashNotice.shouldHave(text("Signed in!"));
        return this;
    }

    public EndTestMainPage selectSimpleFlight() {
        tripType.selectRadio("return");
        fromPort.selectOption("Sydney");
        toPort.selectOption("New York");
        departDay.selectOption("27");
        departMonth.selectOptionByValue("102025");
        returnDay.selectOption("29");
        returnMonth.selectOptionByValue("102025");
        assert (flights.$$("tr").size() > 1);
        flights.$("input").click();
        submit.click();
        return this;
    }

    public EndTestMainPage logout() {
        logOut.click();
        return this;
    }
}
