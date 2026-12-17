import airline_system.AirlineSystem;
import exception.*;
import model.FamilyFlightTicket;
import model.FlightTicket;
import model.Option;
import model.SingleFlightTicket;
import model.Baggage;
import service.NotificationService;
import service.ConsoleNotificationService;

import net.datafaker.Faker;
import service.impl.EmailNotification;

import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        //NotificationService notificationService = new ConsoleNotificationService();
        //AirlineSystem airlineSystem = new AirlineSystem(notificationService);
        NotificationService emailService = new EmailNotification();
        AirlineSystem airlineSystem = new AirlineSystem(emailService);

        generateTestUsers(airlineSystem, 50);

        System.out.println("=== Аналитика Stream Api ===");
        System.out.println("Всего записей в базе: " + airlineSystem.getDatabase().size());
        System.out.println("Общая прогнозируемая выручка: " + airlineSystem.calculateTotalRevenue() + " руб.");
        System.out.println("Количество BUSINESS билетов: " + airlineSystem.countByPlan("BUSINESS"));

        List<FlightTicket> vipPassengers = airlineSystem.findVipPassenger(2000);
        System.out.println("VIP-пассажиров (чек > 2000 руб.): " + vipPassengers.size());
        vipPassengers.stream()
                .limit(5)
                .forEach(ticket -> System.out.printf("  * %s [%s] - %.2f руб. (опций: %d)%n",
                        ticket.getOwnerName(), ticket.getPlanName(), ticket.calculateFinalPrice(), ticket.getAppliedOptions().size()));

        System.out.println("\nРаспределение по тарифам: ");
        Map<String, List<FlightTicket>> grouped = airlineSystem.groupTicketsByPlan();
        grouped.forEach((plan, tickets) -> System.out.printf(" - Тариф %s: %d чел.%n", plan, tickets.size()));



        System.out.println("\n=== ПРОВЕРКА ОБРАБОТКИ ИСКЛЮЧЕНИЙ ===");
        try {
            String existingEmail = airlineSystem.getDatabase().keySet().iterator().next();
            airlineSystem.processPaymentByEmail(existingEmail);
            airlineSystem.processPaymentByEmail("fake_email@mail.ru");
        } catch (TicketNotFoundException e) {
            System.out.println("[Проверяемое исключение]: " + e.getMessage());
        }

        try {
            new SingleFlightTicket("Иванов И.И.", -2000, "COMFORT");
        } catch (InvalidTicketException e) {
            System.out.println("[Непроверяемое исключение]: " + e.getMessage());
        }

        try {
            Baggage bagTest = new Baggage(-20, 200);
        } catch (InvalidWeightException e) {
            System.out.println("[Непроверяемое исключение]: " + e.getMessage());
        }
        /*System.out.println("--- Запуск базы данных аэропорта ---\n");

        //------------------------------------------------------------------------
        System.out.println("=== Ситуация 1. Успешная оплата ===");
        try {
            airlineSystem.processPaymentByEmail("petr@mail.ru");
            airlineSystem.processPaymentByEmail("semenov_family@mail.ru");
        } catch (TicketNotFoundException e) {
            System.err.println("Это сообщение никто не увидит" + e.getMessage());
        }

        //------------------------------------------------------------------------
        System.out.println("=== Ситуация 2. Ввод несуществующего email ===");
        try {
            airlineSystem.processPaymentByEmail("wrong_petr@mail.ru");
        } catch (TicketNotFoundException e) {
            System.err.println("[Перехвачено исключение]: " + e.getMessage());
        }
        System.out.println("...Программа продолжила работу...");

        //------------------------------------------------------------------------
        System.out.println("=== Ситуация 3. Создание некорректной подписки (отрицательная цена) ===");
        try {
            FlightTicket wrongTicket = new SingleFlightTicket("Иванов И.И.", -2400);
        } catch (InvalidTicketException e) {
            System.err.println("[Перехвачено исключение]: " + e.getMessage());
        }

        //------------------------------------------------------------------------
        System.out.println("=== Ситуация 4. Создание некорректной подписки (пустое имя) ===");
        try {
            FlightTicket wrongTicket = new SingleFlightTicket(" ", 2400);
        } catch (InvalidTicketException e) {
            System.err.println("[Перехвачено исключение]: " + e.getMessage());
        }

        System.out.println("--- Успешное завершение работы программы");

        //------------------------------------------------------------------------
        System.out.println("=== Ситуация 5. Дублирование регистрации ===");
        try {
            airlineSystem.registerTicket("petr@mail.ru", tick1);
        } catch (DuplicateTicketException e) {
            System.err.println("[Перехвачено исключение]: " + e.getMessage());
        }

        //------------------------------------------------------------------------
        System.out.println("=== Ситуация 6. Проверка введённого email ===");
        try {
            FlightTicket tick3 = new SingleFlightTicket("Иванов И.И.", 3000);
            airlineSystem.registerTicket("petrmail.ru", tick3);
        } catch (InvalidEmailException | DuplicateTicketException e) {
            System.err.println("[Перехвачено исключение]: " + e.getMessage());
        }

        System.out.println("--- Успешное завершение работы программы");


        /*NotificationService smsService = new SmsNotification();
        NotificationService emailService = new EmailNotification();

        AirlineSystem smsAirport = new AirlineSystem(smsService);

        // Билет для одного пассажира
        FlightTicket ticketSingle = new SingleFlightTicket("Иванов И.И.", 2000);
        smsAirport.ticketPurchase(ticketSingle, "abc79819185510");

        System.out.println();

        AirlineSystem emailAirport = new AirlineSystem(emailService);

        // Билет для семьи
        FlightTicket ticketFamily = new FamilyFlightTicket("Петров П.П.", 1000,
                "comfort", 4);
        emailAirport.ticketPurchase(ticketFamily, "petrovy@");
        System.out.println();

        AirlineSystem.printGlobalStats();*/
    }

    private static void generateTestUsers(AirlineSystem airlineSystem, int count) {
        Faker faker = new Faker(new Locale("en"));
        String[] plans = {"ECONOMY", "COMFORT", "BUSINESS"};
        String[] availableOptions = {"Сок", "Лимонад", "Мясной ужин", "Рыбний ужин"};

        for (int i = 0; i < count; i++) {
            // Добавляем индекс i в начало, чтобы гарантировать 100% уникальность ключей в HashMap
            String email = i + "_" + faker.internet().emailAddress();
            String name = faker.name().fullName();
            String plan = plans[faker.random().nextInt(plans.length)];
            double basePrice = faker.number().randomDouble(2, 1000, 4000);

            FlightTicket ticket;
            // Каждый 5-й клиент — корпоративный (демонстрация @SuperBuilder)
            if (i % 5 == 0) {
                ticket = FamilyFlightTicket.builder()
                        .ownerName(faker.company().name())
                        .baseTicketPrice(basePrice)
                        .planName(plan)
                        .activePassengersCounts(faker.number().numberBetween(2, 15))
                        .build();
            } else {
                ticket = SingleFlightTicket.builder()
                        .ownerName(name)
                        .baseTicketPrice(basePrice)
                        .planName(plan)
                        .build();

                // Добавляем от 1 до 3 случайных опций (Option)
                int optionsCount = faker.number().numberBetween(1, 4);
                for (int j = 0; j < optionsCount; j++) {
                    String optName = availableOptions[faker.random().nextInt(availableOptions.length)];
                    double optPrice = faker.number().numberBetween(50, 150);
                    ticket.addOption(Option.builder()
                            .name(optName)
                            .price(optPrice)
                            .build());
                }

                if (faker.bool().bool()) {
                    ticket.setAppliedBaggage(Baggage.builder()
                            .registerBasePrice(faker.number().numberBetween(200, 700))
                            .weight(faker.number().numberBetween(10, 30))
                            .build());
                }
            }

            try {
                airlineSystem.registerTicket(email, ticket);
            } catch (DuplicateTicketException e) {
                System.out.println("[Проверяемое исключение]: " + e.getMessage());
            }

        }
    }
}
