package info.mnafshin.springuniverse.shop;

import org.springframework.stereotype.Service;

// A stand-in for a real payment provider: it declines the card called "declined".
@Service
class PaymentService {

    void charge(String card) throws PaymentDeclinedException {
        if ("declined".equals(card)) {
            throw new PaymentDeclinedException(card);
        }
    }
}
