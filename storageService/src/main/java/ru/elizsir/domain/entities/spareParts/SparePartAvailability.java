package ru.elizsir.domain.entities.spareParts;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ru.elizsir.domain.entities.BaseEntity;
import ru.elizsir.domain.exceptions.SparePartOutOfStockException;

import java.util.UUID;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Table(name = "spare_part_availability")
@Builder
public class SparePartAvailability{

    @Id
    private UUID id;

    @OneToOne
    @MapsId
    @JoinColumn(name = "spare_part_id")
    private SparePartInfo sparePart;

    @Column(nullable = false)
    private int available;

    public void addSparePart(){
        available += 1;
    }

    public void deleteSparePart(){
        if (available <= 0){
            throw new SparePartOutOfStockException();
        }
        available -= 1;
    }
}