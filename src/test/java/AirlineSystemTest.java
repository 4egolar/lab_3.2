import exception.*;
import model.FamilyFlightTicket;
import model.Option;
import model.Baggage;
import model.FlightTicket;
import model.SingleFlightTicket;
import airline_system.AirlineSystem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import service.impl.EmailNotification;

import java.security.InvalidParameterException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AirlineSystemTest {

    private AirlineSystem airlineSystem;

    // Этот метод выполняется автоматически ПЕРЕД каждым тестом, создавая чистую базу
    @BeforeEach
    void setUp() {
        airlineSystem = new AirlineSystem(new EmailNotification());
    }

    @Test
    @DisplayName("1. Расчет цены: тариф COMFORT + 2 опции + регистрация багажа")
    void shouldCalculatePriceWithOptionsAndBaggage() {
        // Arrange (Подготовка данных)
        // Базовая стоимость: 2500 руб., тариф  (коэф. 1.5) -> 3750 руб.
        SingleFlightTicket ticket = SingleFlightTicket.builder()
                .ownerName("Иван Иванов")
                .baseTicketPrice(2500.0)
                .planName("COMFORT")
                .build();

        // Добавляем 2 опции: 80 + 120 = 200 руб. (Итого: 3750 + 200 = 3950 руб.)
        ticket.addOption(Option.builder().name("Качество 4K").price(80.0).build());
        ticket.addOption(Option.builder().name("Спорт-пакет").price(120.0).build());

        // Регистрируем багаж (200 руб. за услугу. Итого 3950 + 200 = 4150 руб.)
        ticket.setAppliedBaggage(Baggage.builder().weight(10).registerBasePrice(200).build());

        // Act (Выполнение тестируемого действия)
        double actualPrice = ticket.calculateFinalPrice();

        // Assert (Проверка результата с допустимой погрешностью 0.01 для double)
        assertEquals(4150.0, actualPrice, 0.01, "Итоговая цена должна учитывать тариф, опции и цену регистрации багажа");
    }

    @Test
    @DisplayName("2. Исключение: отрицательная цена при создании подписки")
    void shouldThrowExceptionWhenPriceIsNegative() {
        // Arrange
        double invalidPrice = -1500.0;

        // Act & Assert (Для проверки исключений действие оборачивается внутрь assertThrows)
        assertThrows(InvalidTicketException.class, () -> {
            new SingleFlightTicket("Петр Петров", invalidPrice, "ECONOMY");
        }, "Регистрация билета с отрицательной ценой должно вызывать InvalidSubscriptionException");
    }

    @Test
    @DisplayName("3. Исключение: попытка оплаты несуществующего Email")
    void shouldThrowExceptionWhenEmailNotFound() {
        // Arrange
        String nonExistentEmail = "unknown_email@mail.ru";

        // Act & Assert
        assertThrows(TicketNotFoundException.class, () -> {
            airlineSystem.processPaymentByEmail(nonExistentEmail);
        }, "Оплата по отсутствующему в базе email должна выбрасывать TicketNotFoundException");
    }

    @Test
    @DisplayName("4. Stream API: фильтрация VIP-пассажиров выше заданного порога")
    void shouldFindOnlyVipPassengersAboveThreshold() {
        // Arrange
        // Клиент 1: ECONOMY 1300 руб. (чек = 1300.0) -> НЕ VIP
        FlightTicket regularPassenger = new SingleFlightTicket("Обычный Клиент", 1300.0, "ECONOMY");
        // Клиент 2: BUSINESS 3000 руб. (2000 * 3 = 6000.0) -> VIP
        FlightTicket vipPassenger = new SingleFlightTicket("VIP Клиент",3000.0, "BUSINESS");
        // Клиент 3: Семейный, 5 билетов по 1400 руб. (чек = 7000.0) -> VIP
        FlightTicket familyPassengers = new FamilyFlightTicket("Семья Ивановых", 1400.0, "ECONOM", 5);

        try {
            airlineSystem.registerTicket("user1@test.ru", regularPassenger);
            airlineSystem.registerTicket("user2@test.ru", vipPassenger);
            airlineSystem.registerTicket("family@test.ru", familyPassengers);
        } catch(DuplicateTicketException e) {
            System.out.println("[Проверяемое исключение]: " + e.getMessage());
        }

        // Act (Ищем клиентов с чеком строго больше 1000 руб.)
        List<FlightTicket> vipPassengers = airlineSystem.findVipPassenger(5000.0);

        // Assert
        assertEquals(2, vipPassengers.size(), "В списке должно быть ровно 2 VIP-клиента");
        assertFalse(vipPassengers.contains(regularPassenger), "Обычный клиент с чеком 300 руб. не должен попасть в VIP");
        assertTrue(vipPassengers.contains(vipPassenger), "VIP-клиент должен быть в списке");
    }

    @Test
    @DisplayName("5. Stream API: подсчет общей прогнозируемой выручки")
    void shouldCalculateTotalRevenueCorrectly() {
        // Arrange
        // Билет 1: ECONOMY 1400 руб. -> 1400.0
        FlightTicket ticket1 = new SingleFlightTicket("Клиент 1", 1400.0, "ECONOMY");
        // Билет 2: ECONOMY 1600 руб. + опция 200 руб. -> 1800.0
        FlightTicket ticket2 = new SingleFlightTicket("Клиент 2", 1600.0, "BASIC");
        ticket2.addOption(new Option("Лимонад", 200.0));

        try {
            airlineSystem.registerTicket("a@test.ru", ticket1);
            airlineSystem.registerTicket("b@test.ru", ticket2);
        } catch(DuplicateTicketException e) {
            System.out.println("[Проверяемое исключение]: " + e.getMessage());
        }

        // Act
        double totalRevenue = airlineSystem.calculateTotalRevenue();

        // Assert (Ожидаем 1400.0 + 1800.0 = 3200.0)
        assertEquals(3200.0, totalRevenue, 0.01, "Общая выручка должна быть равна сумме чеков всех подписок");
    }

    @Test
    @DisplayName("6. Ввод некорректного email")
    void shouldThrowExceptionWhenEmailIncorrect() {
        // Arrange
        String falseEmail = "false_emailmail.ru";
        FlightTicket falseEmailTicket = new SingleFlightTicket("Пассажир 1", 100, "ECONOMY");
        // Act & Assert
        assertThrows(InvalidEmailException.class, () -> {
            airlineSystem.registerTicket(falseEmail, falseEmailTicket);
        }, "Некорректный email должен выбрасывать InvalidEmailException");
    }

    @Test
    @DisplayName("7. Исключение: отрицательный вес при регистрации багажа")
    void shouldThrowExceptionWhenWeightIsNegative() {
        // Arrange
        double invalidWeight = -15.0;

        //FlightTicket ticketNegativeWeight = new SingleFlightTicket("Пассажир", 10, "ECONOMY");

        // Act & Assert (Для проверки исключений действие оборачивается внутрь assertThrows)
        assertThrows(InvalidWeightException.class, () -> {
            Baggage negativeWeightBaggage = new Baggage(invalidWeight, 200);
            //ticketNegativeWeight.setAppliedBaggage(negativeWeightBaggage);
        }, "Регистрация багажа с отрицательным весом должно вызывать InvalidWeightException");
    }
}