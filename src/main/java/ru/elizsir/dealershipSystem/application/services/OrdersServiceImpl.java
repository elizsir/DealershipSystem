package ru.elizsir.dealershipSystem.application.services;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import ru.elizsir.dealershipSystem.application.contracts.OrdersService;
import ru.elizsir.dealershipSystem.application.contracts.models.OrderFilterParameters;
import ru.elizsir.dealershipSystem.application.dto.request.OrderFilterRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.request.OrderRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.response.OrderResponseDTO;
import ru.elizsir.dealershipSystem.application.mapping.OrderFilterMapper;
import ru.elizsir.dealershipSystem.application.mapping.OrderMapper;
import ru.elizsir.dealershipSystem.domain.entities.cars.Car;
import ru.elizsir.dealershipSystem.domain.entities.orders.Order;
import ru.elizsir.dealershipSystem.domain.enums.CarTarget;
import ru.elizsir.dealershipSystem.domain.enums.OrderTarget;
import ru.elizsir.dealershipSystem.domain.enums.UserRole;
import ru.elizsir.dealershipSystem.domain.exceptions.AddOrderException;
import ru.elizsir.dealershipSystem.domain.exceptions.SearchException;
import ru.elizsir.dealershipSystem.domain.storages.CarsStorage;
import ru.elizsir.dealershipSystem.domain.storages.OrdersStorage;
import ru.elizsir.dealershipSystem.domain.storages.UsersStorage;
import ru.elizsir.dealershipSystem.domain.users.User;
import ru.elizsir.dealershipSystem.infrastructure.OrderSpecifications;

import java.util.*;

@Service
@AllArgsConstructor
public class OrdersServiceImpl implements OrdersService {

    private final OrdersStorage ordersStorage;
    private final UsersStorage usersStorage;
    private final CarsStorage carsStorage;
    private final OrderMapper orderMapper;
    private final OrderFilterMapper orderFilterMapper;
    private final OrderSpecifications orderSpecifications;

    private User findFreeManager(){
        Map<User, Integer> countOrders = new HashMap<>();
        List<Order> orders = ordersStorage.findAll();
        List<User> users = usersStorage.findAll();

        for (User user : users){
            countOrders.put(user, 0);
        }

        for (Order order : orders){
            User manager = order.getCarShopManager();
            countOrders.put(manager, countOrders.get(manager) + 1);
        }

        User freeManager = null;
        int minCount = Integer.MAX_VALUE;

        for (Map.Entry<User, Integer> entry : countOrders.entrySet()){
            if (entry.getValue() < minCount){
                freeManager = entry.getKey();
            }
        }

        return freeManager;
    }

    @Override
    public OrderResponseDTO saveOrder(UUID id, OrderRequestDTO orderDTO) {
        Optional<User> client = usersStorage.findById(orderDTO.getClientId());

        if (client.isEmpty()){
            throw new SearchException("Client not found");
        }

        if (client.get().getRole() != UserRole.CLIENT) {
            throw new AddOrderException("This user is not a client");
        }

        Optional<Car> car = carsStorage.findById(orderDTO.getCarId());

        if (car.isEmpty()){
            throw new SearchException("Car not found");
        }

        Optional<User> carShopManager = usersStorage.findById(orderDTO.getCarShopManagerId());

        if (carShopManager.isEmpty()){
            if (id != null) {
                throw new SearchException("Manager not found");
            } else{
                carShopManager = Optional.of(findFreeManager());
            }
        }

        OrderTarget target;

        switch (car.get().getTarget()){
            case CarTarget.STOCK -> target = OrderTarget.STOCK;
            case CarTarget.PRODUCTION -> target = OrderTarget.PRODUCTION;
            default -> throw new AddOrderException("Can not place an order for this car");
        }

        Order order = orderMapper.toModel(orderDTO, client.get(), carShopManager.get(), car.get(), target, id);;

        if (id != null){
            if (ordersStorage.findById(id).isEmpty()){
                throw new SearchException("Order not found");
            } else{
                order = Order.builder()
                        .id(id)
                        .createdAt(ordersStorage.findById(id).get().getCreatedAt())
                        .isDeleted(ordersStorage.findById(id).get().isDeleted())
                        .car(order.getCar())
                        .carShopManager(order.getCarShopManager())
                        .client(order.getClient())
                        .state(order.getState())
                        .target(order.getTarget())
                        .build();
            }
        }

        Order result = ordersStorage.save(order);

        return orderMapper.toDTO(ordersStorage.findById(result.getId()).get());
    }

    @Override
    public List<OrderResponseDTO> findAllOrders(OrderFilterRequestDTO orderFilterDTO){
        OrderFilterParameters filterParameters = orderFilterMapper.toModel(orderFilterDTO);

        List<Order> orders = ordersStorage.findAll(orderSpecifications.filter(filterParameters));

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