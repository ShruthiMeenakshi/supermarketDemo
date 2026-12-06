package com.supermarket.store.order.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.supermarket.store.billing.entity.Invoice;
import com.supermarket.store.billing.entity.PaymentStatus;
import com.supermarket.store.billing.repository.InvoiceRepository;
import com.supermarket.store.cart.entity.Cart;
import com.supermarket.store.cart.entity.CartItem;
import com.supermarket.store.cart.entity.CartStatus;
import com.supermarket.store.cart.repository.CartRepository;
import com.supermarket.store.exception.ConflictException;
import com.supermarket.store.exception.ResourceNotFoundException;
import com.supermarket.store.grocery.entity.Product;
import com.supermarket.store.grocery.repository.ProductRepository;
import com.supermarket.store.order.dto.OrderItemResponse;
import com.supermarket.store.order.dto.OrderResponse;
import com.supermarket.store.order.entity.Order;
import com.supermarket.store.order.entity.OrderItem;
import com.supermarket.store.order.entity.OrderStatus;
import com.supermarket.store.order.repository.OrderRepository;
import com.supermarket.store.stock.entity.Stock;
import com.supermarket.store.stock.repository.StockRepository;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orders;
    private final CartRepository carts;
    private final StockRepository stocks;
    private final ProductRepository products;
    private final InvoiceRepository invoices;

    public OrderService(
            OrderRepository orders,
            CartRepository carts,
            StockRepository stocks,
            ProductRepository products,
            InvoiceRepository invoices) {
        this.orders = orders;
        this.carts = carts;
        this.stocks = stocks;
        this.products = products;
        this.invoices = invoices;
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> findAll() {
        return orders.findAll().stream().map(OrderService::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse findById(Long id) {
        return toResponse(getOrder(id));
    }

    @Transactional(readOnly = true)
    public OrderResponse findByNumber(UUID orderNumber) {
        Order order = orders.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order " + orderNumber + " was not found"));
        return toResponse(order);
    }

    public OrderResponse checkout(UUID cartToken) {
        Cart cart = carts.findByCartTokenAndStatusForUpdate(cartToken, CartStatus.OPEN)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Open cart " + cartToken + " was not found"));
        if (cart.getItems().isEmpty()) {
            throw new ConflictException("Cannot check out an empty cart");
        }

        Order order = new Order();
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem cartItem : cart.getItems()) {
            Long productId = cartItem.getProduct().getId();
            if (!cartItem.getProduct().isActive()) {
                throw new ConflictException(
                        "Product " + cartItem.getProduct().getSku() + " is no longer available");
            }
            Stock stock = stocks.findByProductIdForUpdate(productId)
                    .orElseThrow(() -> new ConflictException(
                            "Product " + productId + " has no stock record"));
            if (stock.getQuantity() < cartItem.getQuantity()) {
                throw new ConflictException(
                        "Insufficient stock for product " + cartItem.getProduct().getSku());
            }
            stock.setQuantity(stock.getQuantity() - cartItem.getQuantity());

            OrderItem orderItem = new OrderItem();
            orderItem.setProductSku(cartItem.getProduct().getSku());
            orderItem.setProductName(cartItem.getProduct().getName());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setUnitPrice(cartItem.getUnitPrice());
            order.addItem(orderItem);
            total = total.add(cartItem.getUnitPrice().multiply(
                    BigDecimal.valueOf(cartItem.getQuantity())));
        }

        order.setTotalAmount(total);
        Order savedOrder = orders.save(order);

        Invoice invoice = new Invoice();
        invoice.setOrder(savedOrder);
        invoice.setAmount(total);
        invoices.save(invoice);

        cart.setStatus(CartStatus.CHECKED_OUT);
        carts.save(cart);
        return toResponse(savedOrder);
    }

    public OrderResponse updateStatus(Long id, OrderStatus requestedStatus) {
        Order order = getOrder(id);
        OrderStatus current = order.getStatus();
        if (current == requestedStatus) {
            return toResponse(order);
        }
        if (current == OrderStatus.PLACED
                && (requestedStatus == OrderStatus.PROCESSING || requestedStatus == OrderStatus.CANCELLED)
                || current == OrderStatus.PROCESSING
                && (requestedStatus == OrderStatus.COMPLETED || requestedStatus == OrderStatus.CANCELLED)) {
            if (requestedStatus == OrderStatus.CANCELLED) {
                ensureCancellationAllowed(order);
                restoreStock(order);
            }
            order.setStatus(requestedStatus);
            return toResponse(orders.save(order));
        }
        throw new ConflictException("Order cannot transition from " + current + " to " + requestedStatus);
    }

    private void restoreStock(Order order) {
        for (OrderItem item : order.getItems()) {
            Product product = products.findBySku(item.getProductSku())
                    .orElseThrow(() -> new ConflictException(
                            "Cannot restore stock because product " + item.getProductSku() + " no longer exists"));
            Stock stock = stocks.findByProductIdForUpdate(product.getId())
                    .orElseThrow(() -> new ConflictException(
                            "Cannot restore stock because product " + item.getProductSku()
                                    + " has no stock record"));
            stock.setQuantity(stock.getQuantity() + item.getQuantity());
        }
    }

    private void ensureCancellationAllowed(Order order) {
        invoices.findByOrderId(order.getId()).ifPresent(invoice -> {
            if (invoice.getPaymentStatus() == PaymentStatus.PAID
                    || invoice.getPaymentStatus() == PaymentStatus.PENDING) {
                throw new ConflictException(
                        "Resolve or refund the invoice before cancelling this order");
            }
        });
    }

    private Order getOrder(Long id) {
        return orders.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order " + id + " was not found"));
    }

    private static OrderResponse toResponse(Order order) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(item -> new OrderItemResponse(
                        item.getId(), item.getProductSku(), item.getProductName(), item.getQuantity(),
                        item.getUnitPrice(),
                        item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()))))
                .toList();
        return new OrderResponse(
                order.getId(), order.getOrderNumber(), order.getStatus(),
                order.getTotalAmount(), items, order.getCreatedAt());
    }
}
