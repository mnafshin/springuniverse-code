package info.mnafshin.springuniverse.shop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class OrderTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ProductRepository products;

    @Autowired
    private OrderRepository orders;

    private int coffeeStock() {
        return this.products.findById(1L).orElseThrow().getStock();
    }

    private String order(String card) {
        return "{\"productId\":1,\"card\":\"" + card + "\"}";
    }

    @Test
    void placingAnOrderTakesOneCoffeeAndSavesTheOrder() throws Exception {
        int stock = coffeeStock();
        long count = this.orders.count();
        this.mvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON).content(order("ok")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.product").value("Coffee"));
        assertThat(coffeeStock()).isEqualTo(stock - 1);
        assertThat(this.orders.count()).isEqualTo(count + 1);
    }

    @Test
    void withTransactionalADeclinedCardStillCommitsBecauseTheExceptionIsChecked() throws Exception {
        int stock = coffeeStock();
        long count = this.orders.count();
        this.mvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON).content(order("declined")))
                .andExpect(status().isPaymentRequired());
        assertThat(coffeeStock()).isEqualTo(stock - 1);
        assertThat(this.orders.count()).isEqualTo(count + 1);
    }
}
