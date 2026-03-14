package ru.elizsir.dealershipSystem.application.services;

import lombok.AllArgsConstructor;
import ru.elizsir.dealershipSystem.application.contracts.OrdersService;
import ru.elizsir.dealershipSystem.application.dto.OrderDTO;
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

import java.util.*;

@AllArgsConstructor
public class OrdersServiceImpl implements OrdersService {

    private final OrdersStorage ordersStorage;
    private final UsersStorage usersStorage;
    private final CarsStorage carsStorage;
    private final OrderMapper orderMapper;

    private User findFreeManager(){
        Map<User, Integer> countOrders = new TreeMap<User, Integer>();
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
    public Order saveOrder(OrderDTO orderDTO) {
        Optional<User> client = usersStorage.findById(orderDTO.getClientId());

        if (client.isEmpty()){
            throw new SearchException("Client not found");
        }

        Optional<User> carShopManager = usersStorage.findById(orderDTO.getCarShopManagerId());

        if (carShopManager.isEmpty()){
            throw new SearchException("Manager not found");
        }

        Optional<Car> car = carsStorage.findById(orderDTO.getCarId());

        if (car.isEmpty()){
            throw new SearchException("Car not found");
        }

        if (client.get().getRole() != UserRole.CLIENT) {
            throw new AddOrderException("This user is not a client");
        }

        Order order;

        switch (car.get().getTarget()){
            case CarTarget.FREE -> order = orderMapper.toModel(orderDTO, client.get(), carShopManager.get(), car.get(), OrderTarget.STOCK);
            case CarTarget.PRODUCTION -> order = orderMapper.toModel(orderDTO, client.get(), carShopManager.get(), car.get(), OrderTarget.PRODUCTION);
            default -> throw new AddOrderException("Can not place an order for this car");
        }

        if (order.getId() != null && ordersStorage.findById(order.getId()).isEmpty()){
            throw new SearchException("Order not found");
        }

        return ordersStorage.save(order);
    }

    @Override
    public List<Order> findAllOrderStock(){
        List<Order> orders = ordersStorage.findAll();
        orders.removeIf(order -> order.getTarget() != OrderTarget.STOCK);
        return orders;
    }

    @Override
    public List<Order> findAllOrderProduction(){
        List<Order> orders = ordersStorage.findAll();
        orders.removeIf(order -> order.getTarget() != OrderTarget.PRODUCTION);
        return orders;
    }

    @Override
    public List<Order> findAllOrders(){
        return ordersStorage.findAll();
    }

    @Override
    public Order findOrderById(UUID id){
        if (ordersStorage.findById(id).isEmpty()){
            throw new SearchException("Order not found");
        }

        return ordersStorage.findById(id).get();
    }

    @Override
    public void deleteOrder(UUID id){
        if (ordersStorage.findById(id).isEmpty()){
            throw new SearchException("Order not found");
        }

        ordersStorage.deleteById(id);
    }

    @Override
    public Order approveOrder(UUID orderId) {
        if (ordersStorage.findById(orderId).isEmpty()){
            throw new SearchException("Order not found");
        }

        Order order = ordersStorage.findById(orderId).get();
        order.getState().approve(order);

        return saveOrder(orderMapper.toDTO(order));
    }

    @Override
    public Order awaitPaymentOrder(UUID orderId) {
        if (ordersStorage.findById(orderId).isEmpty()){
            throw new SearchException("Order not found");
        }

        Order order = ordersStorage.findById(orderId).get();
        order.getState().awaitPayment(order);

        return saveOrder(orderMapper.toDTO(order));
    }

    @Override
    public Order cancelOrder(UUID orderId) {
        if (ordersStorage.findById(orderId).isEmpty()){
            throw new SearchException("Order not found");
        }

        Order order = ordersStorage.findById(orderId).get();
        order.getState().cancel(order);

        return saveOrder(orderMapper.toDTO(order));
    }

    @Override
    public Order completeOrder(UUID orderId) {
        if (ordersStorage.findById(orderId).isEmpty()){
            throw new SearchException("Order not found");
        }

        Order order = ordersStorage.findById(orderId).get();
        order.getState().complete(order);

        return saveOrder(orderMapper.toDTO(order));
    }

    @Override
    public Order payOrder(UUID orderId) {
        if (ordersStorage.findById(orderId).isEmpty()){
            throw new SearchException("Order not found");
        }

        Order order = ordersStorage.findById(orderId).get();
        order.getState().pay(order);

        return saveOrder(orderMapper.toDTO(order));
    }

    @Override
    public Order readyOrder(UUID orderId) {
        if (ordersStorage.findById(orderId).isEmpty()){
            throw new SearchException("Order not found");
        }

        Order order = ordersStorage.findById(orderId).get();
        order.getState().ready(order);

        return saveOrder(orderMapper.toDTO(order));
    }
}