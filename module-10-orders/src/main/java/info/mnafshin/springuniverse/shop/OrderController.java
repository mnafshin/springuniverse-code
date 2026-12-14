package info.mnafshin.springuniverse.shop;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
class OrderController {

    private final OrderService service;
    private final OrderRepository orders;
    private final ProductRepository products;

    OrderController(OrderService service, OrderRepository orders, ProductRepository products) {
        this.service = service;
        this.orders = orders;
        this.products = products;
    }

    @PostMapping("/orders")
    ResponseEntity<OrderView> place(@RequestBody OrderRequest request) throws PaymentDeclinedException {
        Order order = service.placeOrder(request.productId(), request.card());
        return ResponseEntity.status(HttpStatus.CREATED).body(new OrderView(order.getId(), order.getProduct().getName()));
    }

    @GetMapping("/orders")
    List<OrderView> list() {
        return orders.findViews();
    }

    @GetMapping("/stock/{id}")
    StockView stock(@PathVariable Long id) {
        Product product = products.findById(id).orElseThrow();
        return new StockView(product.getName(), product.getStock());
    }

    @ExceptionHandler(PaymentDeclinedException.class)
    ResponseEntity<String> declined(PaymentDeclinedException e) {
        return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED).body(e.getMessage());
    }
}
