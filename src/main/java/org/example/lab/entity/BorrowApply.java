package org.example.lab.entity;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class BorrowApply {
    private Integer applyId;
    private Integer userId;
    private Integer deviceId;
    private LocalDateTime applyDate;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer borrowDays;
    private String purposeType;
    private String purposeNote;
    private String status;
    private Integer auditUserId;
    private LocalDateTime auditTime;
    private String auditNote;
    private LocalDateTime actualBorrowTime;
    private LocalDateTime actualReturnTime;
    private String returnNote;
    private String userName;
    private String realName;
    private String deviceName;
    private String auditUserName;
}
