package ru.elizsir.dealershipSystem.application.contracts.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ru.elizsir.dealershipSystem.domain.enums.*;

import java.util.List;

@AllArgsConstructor
@Getter
public class OrderFilterParameters {
    List<OrderTarget> targets;
}