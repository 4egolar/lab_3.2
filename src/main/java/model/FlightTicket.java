package model;
import exception.InvalidTicketException;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.OptionalInt;
import java.util.regex.Pattern;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

@Getter
@ToString
@SuperBuilder

abstract public class FlightTicket {
    private final String ownerName;
    private final double baseTicketPrice;
    private final String planName;

    @Builder.Default
    private final List<Option> appliedOptions = new ArrayList<>();

    private static final Pattern EMPTY_PATTERN = Pattern.compile("^\\s*$");

    @Setter
    private Baggage appliedBaggage;

    protected FlightTicket(String ownerName, double baseTicketPrice, String planName) {
        if (baseTicketPrice <= 0 || ownerName == null || ownerName.isBlank()) {
            throw new InvalidTicketException("Некорректные данные билета");
        }
        this.ownerName = ownerName;
        this.baseTicketPrice = baseTicketPrice;
        this.planName = planName != null ? planName.toUpperCase() : "ECONOMY";
        this.appliedOptions = new ArrayList<>();
    }

    /*public FlightTicket(String ownerName, double baseTicketPrice, String planName) { //String planName) {
        if (baseTicketPrice <= 0) {
            throw new InvalidTicketException("Базовая стоимость билеты должна быть положительной. Передано: " + baseTicketPrice);
        }
        if (ownerName == null || EMPTY_PATTERN.matcher(ownerName).matches()) {
            throw new InvalidTicketException("Имя владельца билета не может быть путым");
        }
        /*if (planName.toUpperCase().equals("ECONOMY") || planName.toUpperCase().equals("COMFORT") ||
                planName.toUpperCase().equals("BUSINESS")) {
            throw new InvalidTicketException("Несуществующее название тарифа");
        }

        this.ownerName = ownerName;
        this.baseTicketPrice = baseTicketPrice;
        //this.planName = planName.toUpperCase();
    }*/

    public void addOption(Option option) {
        if (option == null) {
            throw new IllegalArgumentException("Нельзя добавить пустую опцию");
        }
        this.appliedOptions.add(option);
    }

    protected double calculateOptionsTotal() {
        return appliedOptions.stream()
                .mapToDouble(Option::getPrice)
                .sum();
    }

    public abstract double calculateFinalPrice();

    /*public String getOwnerName() { return ownerName; }

    public double getBaseTicketPrice() { return baseTicketPrice; }

    public List<Option> getAppliedOptions() {
        return appliedOptions;
    }*/

    //public String getPlanName() { return  planName; }
}
