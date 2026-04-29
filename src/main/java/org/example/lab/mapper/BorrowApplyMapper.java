package org.example.lab.mapper;

import org.apache.ibatis.annotations.Param;
import org.example.lab.entity.BorrowApply;

import java.time.LocalDate;
import java.util.List;

public interface BorrowApplyMapper {
    int insert(BorrowApply apply);

    int update(BorrowApply apply);

    BorrowApply selectById(Integer applyId);

    List<BorrowApply> selectByUserId(@Param("userId") Integer userId);

    List<BorrowApply> selectByStatus(@Param("status") String status);

    List<BorrowApply> selectAll();

    List<BorrowApply> selectByPage(@Param("start") Integer start, @Param("pageSize") Integer pageSize);

    List<BorrowApply> selectByUserIdAndPage(@Param("userId") Integer userId, @Param("start") Integer start, @Param("pageSize") Integer pageSize);

    List<BorrowApply> selectByStatusAndPage(@Param("status") String status, @Param("start") Integer start, @Param("pageSize") Integer pageSize);

    Integer selectCount();

    Integer selectCountByUserId(@Param("userId") Integer userId);

    Integer selectCountByStatus(@Param("status") String status);

    Integer selectCountToday();

    Integer checkTimeConflict(@Param("deviceId") Integer deviceId,
                              @Param("startDate") LocalDate startDate,
                              @Param("endDate") LocalDate endDate);

    Integer checkTimeConflictForApprove(@Param("deviceId") Integer deviceId,
                                         @Param("startDate") LocalDate startDate,
                                         @Param("endDate") LocalDate endDate,
                                         @Param("excludeApplyId") Integer excludeApplyId);

    List<BorrowApply> selectDeviceUsageStats(@Param("deviceId") Integer deviceId,
                                              @Param("startDate") LocalDate startDate,
                                              @Param("endDate") LocalDate endDate);
}
