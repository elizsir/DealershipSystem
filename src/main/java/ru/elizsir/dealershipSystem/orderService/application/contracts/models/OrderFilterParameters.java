package ru.elizsir.dealershipSystem.orderService.application.contracts.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ru.elizsir.dealershipSystem.orderService.domain.enums.OrderTarget;

import java.util.List;

@AllArgsConstructor
@Getter
public class OrderFilterParameters {
    List<OrderTarget> targets;
}