package ro.alexandru.marketplace.dto.Orders;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import ro.alexandru.marketplace.entity.Order.DeliveryAddress;

// the delivery address, a part of CheckoutRequest
// all the sizes together fit in Order.shippingAddress (255 characters)
public record AddressRequest(

        @NotBlank(message = "Full name is required")
        @Size(max = 60, message = "Full name can have at most 60 characters")
        String fullName,

        @NotBlank(message = "Phone is required")
        @Pattern(regexp = "(\\+4)?0[0-9]{9}", message = "Phone must have 10 digits and start with 0")
        String phone,

        @NotBlank(message = "County is required")
        @Size(max = 20, message = "County can have at most 20 characters")
        String county,

        @NotBlank(message = "City is required")
        @Size(max = 40, message = "City can have at most 40 characters")
        String city,

        @NotBlank(message = "Street is required")
        @Size(max = 60, message = "Street can have at most 60 characters")
        String street,

        @NotBlank(message = "Number is required")
        @Size(max = 10, message = "Number can have at most 10 characters")
        @Pattern(regexp = "[0-9]{1,4}([-/ ]?([A-Za-z]|bis|[0-9]{1,4}))?", message = "Number must start with a digit, for example 12 or 12A")
        String number,

        
        // optional from here
        @Size(max = 10, message = "Building can have at most 10 characters")
        String building,

        @Size(max = 5, message = "Staircase can have at most 5 characters")
        String staircase,

        @Size(max = 5, message = "Apartment can have at most 5 characters")
        String apartment
) {
    public DeliveryAddress toDeliveryAddress() {
        DeliveryAddress address = new DeliveryAddress();
        address.setRecipientName(fullName.trim());
        address.setPhone(phone);
        address.setCounty(county.trim());
        address.setCity(city.trim());
        address.setStreet(street.trim());
        address.setStreetNumber(number.trim());
        address.setBuilding(emptyToNull(building));
        address.setStaircase(emptyToNull(staircase));
        address.setApartment(emptyToNull(apartment));
        return address;
    }

    private static String emptyToNull(String text) {
        return text == null || text.isBlank() ? null : text.trim();
    }
}
