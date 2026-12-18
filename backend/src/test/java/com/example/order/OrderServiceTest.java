package com.example.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Unit tests for OrderService. Student: 202310816 */
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    PaymentGateway gateway;

    @InjectMocks
    OrderService service;

    @Test
    void successfulCheckoutReturnsPaidAndCorrectTotal() {
        when(gateway.charge("C-1", 60.0)).thenReturn(true);

        Order order = service.checkout("C-1", 2, 30);

        assertEquals("PAID", order.getStatus());
        assertEquals(60.0, order.getTotal(), 0.001);
        verify(gateway).charge("C-1", 60.0);
    }

    @Test
    void declinedPaymentReturnsFailed() {
        when(gateway.charge("C-1", 60.0)).thenReturn(false);

        Order order = service.checkout("C-1", 2, 30);

        assertEquals("FAILED", order.getStatus());
        verify(gateway).charge("C-1", 60.0);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { "   " })
    void missingCustomerIdIsRejected(String customerId) {
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout(customerId, 1, 10));
        verifyNoInteractions(gateway);
    }

    @Test
    void quantityZeroIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout("C-1", 0, 30));
        verifyNoInteractions(gateway);
    }

    @Test
    void negativeQuantityIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout("C-1", -1, 30));
        verifyNoInteractions(gateway);
    }

    @Test
    void unitPriceZeroIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout("C-1", 1, 0));
        verifyNoInteractions(gateway);
    }

    @Test
    void negativeUnitPriceIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout("C-1", 1, -5));
        verifyNoInteractions(gateway);
    }

    @Test
    void subtotalOfExactly100GetsNoDiscount() {
        when(gateway.charge("C-1", 100.0)).thenReturn(true);

        Order order = service.checkout("C-1", 2, 50);

        assertEquals(100.0, order.getTotal(), 0.001);
        verify(gateway).charge("C-1", 100.0);
    }

    @Test
    void subtotalJustAbove100GetsTenPercentDiscount() {
        when(gateway.charge(eq("C-1"), anyDouble())).thenReturn(true);

        Order order = service.checkout("C-1", 1, 100.01);

        // 100.01 * 0.90 = 90.009
        assertEquals(90.009, order.getTotal(), 0.001);

        ArgumentCaptor<Double> charged = ArgumentCaptor.forClass(Double.class);
        verify(gateway).charge(eq("C-1"), charged.capture());
        assertEquals(90.009, charged.getValue(), 0.001);
    }

    @Test
    void createdOrderCanBeFoundAndUnknownIdIsEmpty() {
        when(gateway.charge("C-1", 60.0)).thenReturn(true);

        Order order = service.checkout("C-1", 2, 30);

        assertTrue(service.findById(order.getId()).isPresent());
        assertFalse(service.findById("does-not-exist").isPresent());
    }
}
