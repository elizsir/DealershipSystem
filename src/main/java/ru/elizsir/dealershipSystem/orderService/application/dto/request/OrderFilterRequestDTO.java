package ru.elizsir.dealershipSystem.orderService.application.dto.request;

import lombok.Value;

import java.util.List;

@Value
public class OrderFilterRequestDTO {
    List<String> targets;
}