package ro.alexandru.marketplace.entity.Order;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Not a table of its own: these fields become columns in "orders"
// They can be null, because the orders placed before this class existed don't have them
@Embeddable
@Getter
@Setter
@NoArgsConstructor
public class DeliveryAddress {

    @Column(length = 60)
    private String recipientName;

    @Column(length = 12)
    private String phone;

    @Column(length = 20)
    private String county;

    @Column(length = 40)
    private String city;

    @Column(length = 60)
    private String street;

    @Column(length = 10)
    private String streetNumber;

    @Column(length = 10)
    private String building;

    @Column(length = 5)
    private String staircase;

    @Column(length = 5)
    private String apartment;

    // "Ana Marin, 0712345678, Strada Lalelelor nr. 12, bl. B2, ap. 4, Cluj-Napoca, Cluj"
    public String toText() {
        String text = recipientName + ", " + phone + ", " + street + " nr. " + streetNumber;
        if (building != null) text += ", bl. " + building;
        if (staircase != null) text += ", sc. " + staircase;
        if (apartment != null) text += ", ap. " + apartment;
        return text + ", " + city + ", " + county;
    }
}
