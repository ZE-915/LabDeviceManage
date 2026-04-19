package org.example.lab.service;

import org.example.lab.common.PageBean;
import org.example.lab.entity.BorrowApply;

public interface BorrowApplyService {
    void apply(BorrowApply apply);

    void cancel(Integer applyId, Integer userId);

    void approve(Integer applyId, Integer auditUserId);

    void reject(Integer applyId, Integer auditUserId, String auditNote);

    void confirmBorrow(Integer applyId, Integer auditUserId);

    void confirmReturn(Integer applyId, Integer auditUserId, String returnNote);

    BorrowApply getById(Integer applyId);

    PageBean getMyApplications(Integer userId, Integer page, Integer pageSize);

    PageBean getPendingApplications(Integer page, Integer pageSize);

    PageBean getAllApplications(Integer page, Integer pageSize);

    PageBean getHistoryApplications(Integer userId, Integer page, Integer pageSize);

    Integer getPendingCount();

    Integer getBorrowedCount();

    Integer getTodayCount();
}
