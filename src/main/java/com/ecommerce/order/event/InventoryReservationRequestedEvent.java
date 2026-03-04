package com.ecommerce.order.event;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InventoryReservationRequestedEvent implements Serializable {

    private Long orderId;
    private List<Item> items;


    // Nested static class for items
    @Setter
    @Getter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Item implements Serializable {

        private Long productId;
        private Integer quantity;

    }

}
