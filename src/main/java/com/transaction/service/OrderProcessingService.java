package com.transaction.service;

import com.transaction.entity.Order;
import com.transaction.entity.Product;
import com.transaction.handler.InventoryHandler;
import com.transaction.handler.OrderHandler;
import org.springframework.stereotype.Service;

@Service
public class OrderProcessingService {

    private final OrderHandler orderHandler;

    private final InventoryHandler inventoryHandler;


    public OrderProcessingService(OrderHandler orderHandler,
                                  InventoryHandler inventoryHandler) {
        this.orderHandler = orderHandler;
        this.inventoryHandler = inventoryHandler;
    }

    public Order placeAnOrder(com.transaction.entity.Order order) {

        // get product inventory
        Product product = inventoryHandler.getProduct(order.getProductId());

        // validate stock availability <(5)
        if (order.getQuantity()>product.getStockQuantity()){
            throw new RuntimeException("Insufficient Stock avalibale !");
        }

        // update total price in order entity
        order.setTotalPrice(order.getQuantity() * product.getPrice());

        Order saveOrder = orderHandler.saveOrder(order);

        //update stock in inventory
        int avaliableStock = product.getStockQuantity() - order.getQuantity();
        product.setStockQuantity(avaliableStock);
        inventoryHandler.updateProductDetails(product);
        return saveOrder;
    }
}
