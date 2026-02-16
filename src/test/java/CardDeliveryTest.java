package src.test.java;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Configuration;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;

public class CardDeliveryTest {

    @BeforeAll
    static void setUp() {
        Configuration.browser = "chrome";
        Configuration.headless = true; // для CI
        Configuration.timeout = 10000; // 10 секунд
    }

    @Test
    void SuccessfullySubmitForm() {
        // Открываем страницу
        open("http://localhost:9999");

        // Город
        $("[data-test-id='city'] input").setValue("Москва");

        // Дата + 1
        LocalDate deliveryDate = LocalDate.now().plusDays(3);
        String formattedDate = deliveryDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));

        // Очищаем поле даты и вводим новую
        $("[data-test-id='date'] input").doubleClick().sendKeys(formattedDate);

        // Фамилия и имя (русские буквы, дефисы, пробелы)
        $("[data-test-id='name'] input").setValue("Иванов-Петров Иван");

        // Телефон (11 цифр с + на первом месте)
        $("[data-test-id='phone'] input").setValue("+79991234567");

        // Чекбокс согласия
        $("[data-test-id='agreement'] .checkbox__box").click();
        // Кнопка
        $$("button").find(Condition.text("Забронировать")).click();
        // Проверка успешного уведомления
        $("[data-test-id='notification']").shouldBe(Condition.visible, Duration.ofSeconds(25));

        // Проверка текста уведомления
        $("[data-test-id='notification'] .notification__title")
                .shouldHave(Condition.text("Успешно!"));

        $("[data-test-id='notification'] .notification__content")
                .shouldHave(Condition.text("Встреча успешно забронирована на " + formattedDate));
    }

    @Test
    void falseDateSubmitForm() {
        // Открываем страницу
        open("http://localhost:9999");

        // Город
        $("[data-test-id='city'] input").setValue("Москва");

        // Дата + 1
        LocalDate deliveryDate = LocalDate.now().minusDays(2);
        String formattedDate = deliveryDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));

        // Очищаем поле даты и вводим новую
        $("[data-test-id='date'] input").doubleClick().sendKeys(formattedDate);

        // Фамилия и имя (русские буквы, дефисы, пробелы)
        $("[data-test-id='name'] input").setValue("Иванов-Петров Иван");

        // Телефон (11 цифр с + на первом месте)
        $("[data-test-id='phone'] input").setValue("+79991234567");

        // Чекбокс согласия
        $("[data-test-id='agreement'] .checkbox__box").click();
        // Кнопка
        $$("button").find(Condition.text("Забронировать")).click();
        // Проверка ошибки даты
        $("[data-test-id='date'] .input__sub").shouldHave(Condition.exactText("Заказ на выбранную дату невозможен"));
    }
}