package info.mnafshin.springuniverse.shop;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("select o.id, p.name from Order o join o.product p order by o.id")
    List<OrderView> findViews();
}
