package info.mnafshin.springuniverse.shop;

public class PaymentDeclinedException extends Exception {

    public PaymentDeclinedException(String card) {
        super("Payment declined for card " + card);
    }
}
