package ru.elizsir.dealershipSystem.orderService.application.services;

import lombok.AllArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import ru.elizsir.dealershipSystem.orderService.application.contracts.OrdersService;
import ru.elizsir.dealershipSystem.orderService.application.contracts.models.OrderFilterParameters;
import ru.elizsir.dealershipSystem.orderService.application.dto.request.OrderFilterRequestDTO;
import ru.elizsir.dealershipSystem.orderService.application.dto.request.OrderRequestDTO;
import ru.elizsir.dealershipSystem.orderService.application.dto.response.OrderResponseDTO;
import ru.elizsir.dealershipSystem.orderService.application.mapping.OrderFilterMapper;
import ru.elizsir.dealershipSystem.orderService.application.mapping.OrderMapper;
import ru.elizsir.dealershipSystem.orderService.domain.entities.orders.Order;
import ru.elizsir.dealershipSystem.orderService.domain.enums.OrderTarget;
import ru.elizsir.dealershipSystem.orderService.domain.exceptions.AddOrderException;
import ru.elizsir.dealershipSystem.orderService.domain.exceptions.SearchException;
import ru.elizsir.dealershipSystem.orderService.domain.storages.OrdersStorage;
import ru.elizsir.dealershipSystem.orderService.infrastructure.OrderSpecifications;

import java.util.*;

@Service
@AllArgsConstructor
public class OrdersServiceImpl implements OrdersService {

    private final OrdersStorage ordersStorage;
    private final OrderMapper orderMapper;
    private final OrderFilterMapper orderFilterMapper;
    private final OrderSpecifications orderSpecifications;

    @Override
    public boolean canApprove(UUID orderId, Authentication authentication){
        OrderResponseDTO order = findOrderById(orderId);

        if (order.getTarget().equals("STOCK")){
            return authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_MANAGER"))
                    && order.getCarShopManagerId() != null
                    && order.getCarShopManagerId().equals(UUID.fromString(authentication.getName()));
        } else{
            return authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_WAREHOUSE_ADMIN"));
        }
    }

    @Override
    public boolean isOrderOwner(UUID orderId, Authentication authentication){
        UUID userId = UUID.fromString(authentication.getName());
        OrderResponseDTO order = findOrderById(orderId);
        return order.getClientId().equals(userId);
    }

    @Override
    public boolean isOrderManager(UUID orderId, Authentication authentication){
        UUID managerId = UUID.fromString(authentication.getName());
        OrderResponseDTO order = findOrderById(orderId);
        return order.getCarShopManagerId().equals(managerId);
    }

    @Override
    public OrderResponseDTO acceptOrder(UUID carShopManagerId, UUID orderId){

        if (ordersStorage.findById(orderId).isEmpty()){
            throw new SearchException("Order not found");
        }

        Order order = ordersStorage.findById(orderId).get();

        return orderMapper.toDTO(ordersStorage.save(Order.builder()
                .state(order.getState())
                .target(order.getTarget())
                .carId(order.getCarId())
                .carShopManagerId(carShopManagerId)
                .clientId(order.getClientId())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .id(orderId)
                .isDeleted(order.isDeleted())
                .build()));
    }

    @Override
    public OrderResponseDTO createOrder(UUID clientId, OrderRequestDTO orderDTO) {

        Order order = orderMapper.toModel(orderDTO, clientId, null, orderDTO.getCarId(), OrderTarget.STOCK, null);

        Order result = ordersStorage.save(order);

        return orderMapper.toDTO(ordersStorage.findById(result.getId()).get());
    }

    @Override
    public OrderResponseDTO createOrderWithConfiguration(UUID clientId, OrderRequestDTO orderDTO) {
        return null;
    }

    @Override
    public OrderResponseDTO updateOrder(UUID id, OrderRequestDTO orderDTO) {

        Optional<Car> car = carsStorage.findById(orderDTO.getCarId());

        if (car.isEmpty()){
            throw new SearchException("Car not found");
        }

        OrderTarget target;

        switch (car.get().getTarget()){
            case CarTarget.STOCK -> target = OrderTarget.STOCK;
            case CarTarget.PRODUCTION -> target = OrderTarget.PRODUCTION;
            default -> throw new AddOrderException("Can not place an order for this car");
        }

        OrderResponseDTO oldOrderResponseDTO = findOrderById(id);

        Order order = orderMapper.toModel(orderDTO, oldOrderResponseDTO.getClientId(), oldOrderResponseDTO.getCarShopManagerId(), oldOrderResponseDTO.getCarId(), target, id);

        if (ordersStorage.findById(id).isEmpty()){
            throw new SearchException("Order not found");
        } else{
            order = Order.builder()
                    .id(id)
                    .createdAt(ordersStorage.findById(id).get().getCreatedAt())
                    .isDeleted(ordersStorage.findById(id).get().isDeleted())
                    .carId(order.getCarId())
                    .carShopManagerId(order.getCarShopManagerId())
                    .clientId(order.getClientId())
                    .state(order.getState())
                    .target(order.getTarget())
                    .build();
        }

        Order result = ordersStorage.save(order);

        return orderMapper.toDTO(ordersStorage.findById(result.getId()).get());
    }

    @Override
    public List<OrderResponseDTO> findAllOrders(OrderFilterRequestDTO orderFilterDTO, Authentication authentication){
        OrderFilterParameters filterParameters = orderFilterMapper.toModel(orderFilterDTO);

        List<Order> orders = ordersStorage.findAll(orderSpecifications.filter(filterParameters));

        if (authentication.getAuthorities().stream()
                .noneMatch(authority -> authority.getAuthority().equals("ROLE_MANAGER") ||
                        authority.getAuthority().equals("ROLE_WAREHOUSE_ADMIN") ||
                        authority.getAuthority().equals("ROLE_SYSTEM_ADMIN"))){
            orders = orders.stream().filter(order -> order.getClientId().equals(UUID.fromString(authentication.getName()))).toList();
        }
        return orders.stream().map(orderMapper::toDTO).toList();
    }

    @Override
    public OrderResponseDTO findOrderById(UUID id){
        if (ordersStorage.findById(id).isEmpty()){
            throw new SearchException("Order not found");
        }

        return orderMapper.toDTO(ordersStorage.findById(id).get());
    }

    @Override
    public void deleteOrderById(UUID id){
        if (ordersStorage.findById(id).isEmpty()){
            throw new SearchException("Order not found");
        }

        Order order = ordersStorage.findById(id).get();
        order.setDeleted(true);

        ordersStorage.save(order);
    }

    @Override
    public OrderResponseDTO restoreOrderById(UUID id){
        if (ordersStorage.findById(id).isEmpty()){
            throw new SearchException("Order not found");
        }

        Order order = ordersStorage.findById(id).get();
        order.setDeleted(false);

        return orderMapper.toDTO(ordersStorage.save(order));
    }

    @Override
    public OrderResponseDTO approveOrder(UUID orderId) {
        if (ordersStorage.findById(orderId).isEmpty()){
            throw new SearchException("Order not found");
        }

        Order order = ordersStorage.findById(orderId).get();

        catalogService.updateCar(order.getCar().getId(), new CarRequestDTO(
                order.getCar().getCarModel().getId(),
                order.getCar().getFuel().name(),
                order.getCar().getVehicleDrive().name(),
                CarTarget.ORDER.name(),
                order.getCar().getCost().getCost(),
                order.getCar().getColor().name(),
                order.getCar().getWheels().getId(),
                order.getCar().getTransmission().getId(),
                order.getCar().getRudder().getId(),
                order.getCar().getInterior().getId()
        ));

        order.getState().approve(order);

        return orderMapper.toDTO(ordersStorage.save(order));
    }

    @Override
    public OrderResponseDTO awaitPaymentOrder(UUID orderId) {
        if (ordersStorage.findById(orderId).isEmpty()){
            throw new SearchException("Order not found");
        }

        Order order = ordersStorage.findById(orderId).get();
        order.getState().awaitPayment(order);

        return orderMapper.toDTO(ordersStorage.save(order));
    }

    @Override
    public OrderResponseDTO cancelOrder(UUID orderId) {
        if (ordersStorage.findById(orderId).isEmpty()){
            throw new SearchException("Order not found");
        }

        Order order = ordersStorage.findById(orderId).get();
        order.getState().cancel(order);

        return orderMapper.toDTO(ordersStorage.save(order));
    }

    @Override
    public OrderResponseDTO completeOrder(UUID orderId) {
        if (ordersStorage.findById(orderId).isEmpty()){
            throw new SearchException("Order not found");
        }

        Order order = ordersStorage.findById(orderId).get();
        order.getState().complete(order);

        return orderMapper.toDTO(ordersStorage.save(order));
    }

    @Override
    public OrderResponseDTO payOrder(UUID orderId) {
        if (ordersStorage.findById(orderId).isEmpty()){
            throw new SearchException("Order not found");
        }

        Order order = ordersStorage.findById(orderId).get();
        order.getState().pay(order);

        return orderMapper.toDTO(ordersStorage.save(order));
    }

    @Override
    public OrderResponseDTO readyOrder(UUID orderId) {
        if (ordersStorage.findById(orderId).isEmpty()){
            throw new SearchException("Order not found");
        }

        Order order = ordersStorage.findById(orderId).get();
        order.getState().ready(order);

        return orderMapper.toDTO(ordersStorage.save(order));
    }
}