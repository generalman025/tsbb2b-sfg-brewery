package guru.springframework.brewery.web.controllers;

import guru.springframework.brewery.services.BeerOrderService;
import guru.springframework.brewery.web.model.BeerOrderDto;
import guru.springframework.brewery.web.model.BeerOrderPagedList;
import guru.springframework.brewery.web.model.OrderStatusEnum;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.reset;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.is;

@WebMvcTest(BeerOrderController.class)
class BeerOrderControllerTest {
    @MockBean
    BeerOrderService beerOrderService;

    @Autowired
    MockMvc mockMvc;

    BeerOrderDto beerOrder1;
    BeerOrderDto beerOrder2;

    BeerOrderPagedList beerOrderPagedList;

    @BeforeEach
    void setUp() {
        beerOrder1 = BeerOrderDto.builder()
                .id(UUID.randomUUID())
                .version(1)
                .orderStatus(OrderStatusEnum.NEW)
                .build();
        beerOrder2 = BeerOrderDto.builder()
                .id(UUID.randomUUID())
                .version(1)
                .orderStatus(OrderStatusEnum.PICKED_UP)
                .build();

        beerOrderPagedList = new BeerOrderPagedList(
                List.of(beerOrder1, beerOrder2),
                PageRequest.of(0, 25),
                2);
    }

    @AfterEach
    void tearDown() {
        reset(beerOrderService);
    }

    @Test
    void listOrders() throws Exception {
        given(beerOrderService.listOrders(any(), any())).willReturn(beerOrderPagedList);

        mockMvc.perform(get("/api/v1/customers/1bb55339-bc63-4daa-aff3-219879649c3e/orders")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_UTF8));
    }

    @Test
    void getOrder() throws Exception {
        given(beerOrderService.getOrderById(any(), any())).willReturn(beerOrder1);

        mockMvc.perform(get("/api/v1/customers/1bb55339-bc63-4daa-aff3-219879649c3e/orders/684f6cfd-801a-494d-a8f6-803624ae9d2f")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_UTF8))
                .andExpect(jsonPath("$.orderStatus", is(beerOrder1.getOrderStatus().toString())));

    }
}