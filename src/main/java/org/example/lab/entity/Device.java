package org.example.lab.entity;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
public class Device {
    private Integer deviceId;
    private String deviceName;
    private String deviceModel;
    private Integer categoryId;
    private String location;
    private LocalDate purchaseDate;
    private String status;
    private Integer maxBorrowDays;
    private String categoryName;
}
