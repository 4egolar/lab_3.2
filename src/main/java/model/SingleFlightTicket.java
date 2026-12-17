package model;

import lombok.ToString;
import lombok.experimental.SuperBuilder;

@ToString(callSuper = true)
@SuperBuilder

public class SingleFlightTicket extends FlightTicket {

    public SingleFlightTicket(String ownerName, double baseTicketPrice, String planName) {
        super(ownerName, baseTicketPrice, planName); //"ECONOMY");
    }

    /*public SingleFlightTicket(String ownerName, double baseTicketPrice, String planName) {
        super(ownerName, baseTicketPrice); //planName);
    }*/

    @Override
    public double calculateFinalPrice() {
        /*double totalPrice = getBaseTicketPrice();

        for (Option option : getAppliedOptions()) {
            totalPrice += option.getPrice();
        }
        return totalPrice;*/

        final double planModifier = switch(getPlanName()) {
            case "ECONOMY" -> 1;
            case "COMFORT" -> 1.5;
            case "BUSINESS" -> 3;
            default -> {
                //System.out.println("[Система] Неизвестный тариф. Применен коэффициент тарифа 'ЭКОНОМ'.");
                yield 1;
            }
        };

        double totalPrice = (getBaseTicketPrice() * planModifier) + calculateOptionsTotal();

        if (getAppliedBaggage() != null) {
            totalPrice += getAppliedBaggage().getRegisterBasePrice();
        }

        return totalPrice;

        /*double finalPrice = getBaseTicketPrice() * planModifier;
        return finalPrice;*/
    }
}
