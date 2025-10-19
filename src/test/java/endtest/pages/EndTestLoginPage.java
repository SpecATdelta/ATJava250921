package endtest.pages;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Selenide.$x;
import static com.codeborne.selenide.Selenide.open;

public class EndTestLoginPage {
    String url = "https://travel.agileway.net/login";
    String login = "agileway";
    String pass = "test$W1se";
    SelenideElement username = $x("//input[@id='username']")
            , password = $x("//input[@id='password']")
            , remember_me = $x("//input[@id='remember_me']")
            , submit = $x("//input[@type='submit']");

    public EndTestLoginPage login() {
        open(url);
        username.setValue(login);
        password.setValue(pass);
        remember_me.click();
        submit.click();
        return this;
    }
}
