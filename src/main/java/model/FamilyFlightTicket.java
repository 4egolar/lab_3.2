package model;

import lombok.Getter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

@Getter
@ToString(callSuper = true)
@SuperBuilder

public class FamilyFlightTicket extends FlightTicket {
    //private final int familyMembersCount;
    private final int activePassengersCounts;

    public FamilyFlightTicket(String ownerName, double baseTicketPrice, String planName, int activePassengersCounts) {
        super(ownerName, baseTicketPrice, planName); //planName);
        this.activePassengersCounts = Math.max(2, activePassengersCounts);
        //this.familyMembersCount = Math.max(2, familyMembersCount);
    }

    @Override
    public double calculateFinalPrice() {
        /*double totalPrice = getBaseTicketPrice();
        for (Option option : getAppliedOptions()) {
            totalPrice += option.getPrice();
        }

        return totalPrice * familyMembersCount;*/

        final double planModifier = switch(getPlanName()) {
            case "ECONOMY" -> 1;
            case "COMFORT" -> 1.3;
            case "BUSINESS" -> 2;
            default -> {
                //System.out.println("[Система] Неизвестный тариф. Применен коэффициент тарифа 'ЭКОНОМ'.");
                yield 1;
            }
        };

        double singleTicketPrice = (getBaseTicketPrice() * planModifier) + calculateOptionsTotal();
        double finalPrice = singleTicketPrice * activePassengersCounts;

        return finalPrice;

        /*double finalPrice = (getBaseTicketPrice() * planModifier) * familyMembersCount;
        return finalPrice;*/
    }
}