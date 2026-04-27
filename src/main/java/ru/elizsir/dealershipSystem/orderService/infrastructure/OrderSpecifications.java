package ru.elizsir.dealershipSystem.orderService.infrastructure;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Controller;
import ru.elizsir.dealershipSystem.orderService.application.contracts.models.OrderFilterParameters;
import ru.elizsir.dealershipSystem.orderService.domain.entities.orders.Order;

import java.util.ArrayList;
import java.util.List;

@Controller
public class OrderSpecifications {
    public Specification<Order> filter(OrderFilterParameters filter){
        return (root, query, cb) ->{
            List<Predicate> predicateList = new ArrayList<>();

            if (filter.getTargets() != null && !filter.getTargets().isEmpty()){
                predicateList.add(root.get("target").in(filter.getTargets()));
            }

            predicateList.add(cb.isFalse(root.get("isDeleted")));

            return cb.and(predicateList.toArray(new Predicate[predicateList.size()]));
        };
    }
}