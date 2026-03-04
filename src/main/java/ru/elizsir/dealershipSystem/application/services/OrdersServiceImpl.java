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
import ru.elizsir.dealershipSystem.domain.storages.CarsStorage;
import ru.elizsir.dealershipSystem.domain.storages.OrdersStorage;
import ru.elizsir.dealershipSystem.domain.storages.UsersStorage;
import ru.elizsir.dealershipSystem.domain.users.User;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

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
    public void addOrderStock(OrderDTO orderDTO){
        User client = usersStorage.findById(orderDTO.getClientId());
        User carShopManager = usersStorage.findById(orderDTO.getCarShopManagerId());
        Car car = carsStorage.findById(orderDTO.getCarId());

        if (!"STOCK".equals(orderDTO.getTarget().toUpperCase())){
            throw new AddOrderException("This order is not stock order");
        }

        if (client.getRole() != UserRole.CLIENT){
            throw new AddOrderException("This user is not a client");
        }

        if (car.getTarget() != CarTarget.FREE){
            throw new AddOrderException("This car is not free");
        }

        Order order = orderMapper.toModel(orderDTO, client, carShopManager, car);
        ordersStorage.add(order);
    }

    @Override
    public void addOrderProduction(OrderDTO orderDTO) {
        User client = usersStorage.findById(orderDTO.getClientId());
        User carShopManager = usersStorage.findById(orderDTO.getCarShopManagerId());
        Car car = carsStorage.findById(orderDTO.getCarId());

        if (!"PRODUCTION".equals(orderDTO.getTarget().toUpperCase()))
        {
            throw new AddOrderException("This order is not production order");
        }

        if (client.getRole() != UserRole.CLIENT) {
            throw new AddOrderException("This user is not a client");
        }

        if (car.getTarget() != CarTarget.PRODUCTION) {
            throw new AddOrderException("This car is not production car");
        }

        Order order = orderMapper.toModel(orderDTO, client, carShopManager, car);
        ordersStorage.add(order);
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
    public Order findById(UUID id){
        return ordersStorage.findById(id);
    }

    @Override
    public Order findOrderById(UUID id){
        return ordersStorage.findById(id);
    }

    @Override
    public void deleteOrder(UUID id){
        ordersStorage.delete(id);
    }

    @Override
    public void updateOrderStock(OrderDTO orderDTO){

        if (! "STOCK".equals(orderDTO.getTarget().toUpperCase())){
            throw new AddOrderException("This order is not stock order");
        }

        ordersStorage.delete(orderDTO.getOrderId());
        addOrderStock(orderDTO);
    }

    @Override
    public void updateOrderProduction(OrderDTO orderDTO){

        if (!"PRODUCTION".equals(orderDTO.getTarget().toUpperCase())){
            throw new AddOrderException("This order is not production order");
        }

        ordersStorage.delete(orderDTO.getOrderId());
        addOrderProduction(orderDTO);
    }

    @Override
    public void approveOrder(UUID orderId) {
        Order order = ordersStorage.findById(orderId);
        order.getState().approve(order);

        addOrderProduction(orderMapper.toDTO(order));
    }

    @Override
    public void awaitPaymentOrder(UUID orderId) {
        Order order = ordersStorage.findById(orderId);
        order.getState().awaitPayment(order);

        addOrderProduction(orderMapper.toDTO(order));
    }

    @Override
    public void cancelOrder(UUID orderId) {
        Order order = ordersStorage.findById(orderId);
        order.getState().cancel(order);

        addOrderProduction(orderMapper.toDTO(order));
    }

    @Override
    public void completeOrder(UUID orderId) {
        Order order = ordersStorage.findById(orderId);
        order.getState().complete(order);

        addOrderProduction(orderMapper.toDTO(order));
    }

    @Override
    public void payOrder(UUID orderId) {
        Order order = ordersStorage.findById(orderId);
        order.getState().pay(order);

        addOrderProduction(orderMapper.toDTO(order));
    }

    @Override
    public void readyOrder(UUID orderId) {
        Order order = ordersStorage.findById(orderId);
        order.getState().ready(order);

        addOrderProduction(orderMapper.toDTO(order));
    }
}