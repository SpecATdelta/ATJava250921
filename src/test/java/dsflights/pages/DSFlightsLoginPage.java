package dsflights.pages;

import com.codeborne.selenide.SelenideElement;
import dsflights.assets.AssetUser;

import java.util.ArrayList;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$x;

public class DSFlightsLoginPage {
    SelenideElement
            username = $x("//input[@id='username']"),
            password = $x("//input[@id='password']"),
            loginButton = $x("//button[@id='loginButton']"),
            logout = $x("//button[@id='logoutButton']"),
            message = $x("//div[@id='message']"),
            greeting = $x("//span[@id='greeting']");

    static ArrayList<AssetUser> credentials;

    public DSFlightsLoginPage(ArrayList<AssetUser> credentials) {
        DSFlightsLoginPage.credentials = credentials;
    }


    public DSFlightsLoginPage login(String userName, String pass) {
        username.setValue(userName);
        password.setValue(pass);
        loginButton.click();
        return this;
    }

    public DSFlightsLoginPage logout() {
        logout.click();
        return this;
    }

    public DSFlightsLoginPage verifyLogin(String msg, boolean err) {
        message.shouldHave(text(msg));
        if (!err) {
            greeting.shouldHave(text("Добро пожаловать, " + credentials.getFirst().fio() + "!"));
        }
        return this;
    }


}
