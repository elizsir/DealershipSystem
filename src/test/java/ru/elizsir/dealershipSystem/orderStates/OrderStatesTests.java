//package ru.elizsir.dealershipSystem.orderStates;
//
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import ru.elizsir.dealershipSystem.orderService.domain.entities.orders.Order;
//import ru.elizsir.dealershipSystem.orderService.domain.entities.orders.orderStates.*;
//import ru.elizsir.dealershipSystem.orderService.domain.exceptions.DomainValidationException;
//
//import java.util.ArrayList;
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
//import static org.junit.jupiter.api.Assertions.assertThrows;
//
//@ExtendWith(MockitoExtension.class)
//public class OrderStatesTests {
//    private List<BaseOrderState> states;
//
//    @Mock
//    private Order order;
//
//    @BeforeEach
//    public void initialization(){
//        // Arrange
//        states = new ArrayList<>();
//        states.add(new ReadyOrderState());
//        states.add(new PaidOrderState());
//        states.add(new CreatedOrderState());
//        states.add(new ApprovedOrderState());
//        states.add(new CancelledOrderState());
//        states.add(new CompletedOrderState());
//        states.add(new AwaitPaymentOrderState());
//    }
//
//    @Test
//    public void approve(){
//        // Act and Assert
//        for (BaseOrderState state : states){
//            if (state instanceof CreatedOrderState){
//                assertDoesNotThrow(() -> state.approve(order));
//            } else{
//                DomainValidationException exception = assertThrows(DomainValidationException.class, () -> state.approve(order));
//            }
//        }
//    }
//
//    @Test
//    public void awaitPayment(){
//        // Act and Assert
//        for (BaseOrderState state : states){
//            if (state instanceof ApprovedOrderState){
//                assertDoesNotThrow(() -> state.awaitPayment(order));
//            } else{
//                DomainValidationException exception = assertThrows(DomainValidationException.class, () -> state.awaitPayment(order));
//            }
//        }
//    }
//
//    @Test
//    public void cancel(){
//        // Act and Assert
//        for (BaseOrderState state : states){
//            if (state instanceof CreatedOrderState || state instanceof ApprovedOrderState || state instanceof AwaitPaymentOrderState){
//                assertDoesNotThrow(() -> state.cancel(order));
//            } else{
//                DomainValidationException exception = assertThrows(DomainValidationException.class, () -> state.cancel(order));
//            }
//        }
//    }
//
//    @Test
//    public void pay(){
//        // Act and Assert
//        for (BaseOrderState state : states){
//            if (state instanceof AwaitPaymentOrderState){
//                assertDoesNotThrow(() -> state.pay(order));
//            } else{
//                DomainValidationException exception = assertThrows(DomainValidationException.class, () -> state.pay(order));
//            }
//        }
//    }
//
//    @Test
//    public void ready(){
//        // Act and Assert
//        for (BaseOrderState state : states){
//            if (state instanceof PaidOrderState){
//                assertDoesNotThrow(() -> state.ready(order));
//            } else{
//                DomainValidationException exception = assertThrows(DomainValidationException.class, () -> state.ready(order));
//            }
//        }
//    }
//
//    @Test
//    public void complete(){
//        // Act and Assert
//        for (BaseOrderState state : states){
//            if (state instanceof ReadyOrderState){
//                assertDoesNotThrow(() -> state.complete(order));
//            } else{
//                DomainValidationException exception = assertThrows(DomainValidationException.class, () -> state.complete(order));
//            }
//        }
//    }
//}