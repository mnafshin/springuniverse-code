package info.mnafshin.springuniverse.shop;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class OrderService {

    private final ProductRepository products;
    private final OrderRepository orders;
    private final PaymentService payments;

    OrderService(ProductRepository products, OrderRepository orders, PaymentService payments) {
        this.products = products;
        this.orders = orders;
        this.payments = payments;
    }

    @Transactional(rollbackFor = PaymentDeclinedException.class)
    Order placeOrder(Long productId, String card) throws PaymentDeclinedException {
        Product product = products.findById(productId).orElseThrow();
        product.takeOne();
        products.save(product);
        Order order = orders.save(new Order(product));
        payments.charge(card);
        return order;
    }
}
