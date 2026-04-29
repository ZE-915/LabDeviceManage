package org.example.lab.service.impl;

import org.example.lab.common.PageBean;
import org.example.lab.entity.BorrowApply;
import org.example.lab.entity.Device;
import org.example.lab.entity.Violation;
import org.example.lab.exception.BizException;
import org.example.lab.mapper.BorrowApplyMapper;
import org.example.lab.mapper.DeviceMapper;
import org.example.lab.service.BorrowApplyService;
import org.example.lab.service.ViolationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class BorrowApplyServiceImpl implements BorrowApplyService {

    private static final Logger logger = LoggerFactory.getLogger(BorrowApplyServiceImpl.class);

    @Autowired
    private BorrowApplyMapper borrowApplyMapper;

    @Autowired
    private DeviceMapper deviceMapper;

    @Autowired
    private ViolationService violationService;

    @Override
    @Transactional
    public void apply(BorrowApply apply) {
        if (apply.getUserId() == null) {
            throw new BizException("请先登录");
        }
        Integer untreatedCount = violationService.getUntreatedCountByUserId(apply.getUserId());
        if (untreatedCount > 0) {
            throw new BizException("您有" + untreatedCount + "条未处理的违规记录，暂时无法提交新的借用申请，请先联系管理员处理违规记录");
        }
        if (apply.getDeviceId() == null) {
            throw new BizException("请选择借用设备");
        }
        Device device = deviceMapper.selectById(apply.getDeviceId());
        if (device == null) {
            throw new BizException("设备不存在");
        }
        if (!"available".equals(device.getStatus())) {
            throw new BizException("该设备当前不可借用");
        }
        if (apply.getStartDate() == null) {
            throw new BizException("请选择借用开始日期");
        }
        if (apply.getEndDate() == null) {
            throw new BizException("请选择借用结束日期");
        }
        if (apply.getStartDate().isBefore(LocalDate.now())) {
            throw new BizException("借用开始日期不能早于今天");
        }
        if (!apply.getEndDate().isAfter(apply.getStartDate())) {
            throw new BizException("借用结束日期必须晚于开始日期（不允许同一天借还）");
        }
        int borrowDays = (int) ChronoUnit.DAYS.between(apply.getStartDate(), apply.getEndDate()) + 1;
        if (borrowDays > device.getMaxBorrowDays()) {
            throw new BizException("借用天数(" + borrowDays + "天)超过该设备最长借用天数(" + device.getMaxBorrowDays() + "天)");
        }
        Integer conflictCount = borrowApplyMapper.checkTimeConflict(
                apply.getDeviceId(), apply.getStartDate(), apply.getEndDate());
        if (conflictCount > 0) {
            throw new BizException("该设备在所选时间段内已有借用申请，存在时间冲突，请重新选择借用时间");
        }
        if (apply.getPurposeType() == null || apply.getPurposeType().trim().isEmpty()) {
            throw new BizException("请选择借用用途类型");
        }
        if (!"course".equals(apply.getPurposeType())
                && !"competition".equals(apply.getPurposeType())
                && !"research".equals(apply.getPurposeType())
                && !"other".equals(apply.getPurposeType())) {
            throw new BizException("借用用途类型不合法");
        }
        if ("other".equals(apply.getPurposeType())) {
            if (apply.getPurposeNote() == null || apply.getPurposeNote().trim().isEmpty()) {
                throw new BizException("借用用途为'其他'时，用途说明为必填项");
            }
        }
        if (apply.getPurposeNote() != null && apply.getPurposeNote().length() > 500) {
            throw new BizException("借用用途说明不能超过500个字符");
        }
        apply.setStatus("pending");
        borrowApplyMapper.insert(apply);
        logger.info("借用申请提交成功 - 申请ID:{}, 用户ID:{}, 设备ID:{}, 操作时间:{}", 
                apply.getApplyId(), apply.getUserId(), apply.getDeviceId(), LocalDateTime.now());
    }

    @Override
    @Transactional
    public void cancel(Integer applyId, Integer userId) {
        if (applyId == null) {
            throw new BizException("申请ID不能为空");
        }
        BorrowApply apply = borrowApplyMapper.selectById(applyId);
        if (apply == null) {
            throw new BizException("申请不存在");
        }
        if (!apply.getUserId().equals(userId)) {
            throw new BizException("只能取消自己的申请");
        }
        if (!"pending".equals(apply.getStatus())) {
            throw new BizException("只能取消待审核的申请");
        }
        apply.setStatus("cancelled");
        borrowApplyMapper.update(apply);
        logger.info("借用申请取消成功 - 申请ID:{}, 用户ID:{}, 操作时间:{}", applyId, userId, LocalDateTime.now());
    }

    @Override
    @Transactional
    public void approve(Integer applyId, Integer auditUserId) {
        if (applyId == null) {
            throw new BizException("申请ID不能为空");
        }
        BorrowApply apply = borrowApplyMapper.selectById(applyId);
        if (apply == null) {
            throw new BizException("申请不存在");
        }
        if (!"pending".equals(apply.getStatus())) {
            throw new BizException("只能审核待审核的申请");
        }
        Device device = deviceMapper.selectById(apply.getDeviceId());
        if (device == null) {
            throw new BizException("设备不存在");
        }
        if (!"available".equals(device.getStatus())) {
            throw new BizException("设备当前状态不可借用，无法批准");
        }
        Integer conflictCount = borrowApplyMapper.checkTimeConflictForApprove(
                apply.getDeviceId(), apply.getStartDate(), apply.getEndDate(), applyId);
        if (conflictCount > 0) {
            throw new BizException("该设备在所选时间段内已有已批准的借用申请，存在时间冲突，无法批准");
        }
        apply.setStatus("approved");
        apply.setAuditUserId(auditUserId);
        apply.setAuditTime(LocalDateTime.now());
        borrowApplyMapper.update(apply);
        logger.info("借用申请批准成功 - 申请ID:{}, 审批人ID:{}, 操作时间:{}, 操作结果:批准", 
                applyId, auditUserId, LocalDateTime.now());
    }

    @Override
    @Transactional
    public void reject(Integer applyId, Integer auditUserId, String auditNote) {
        if (applyId == null) {
            throw new BizException("申请ID不能为空");
        }
        BorrowApply apply = borrowApplyMapper.selectById(applyId);
        if (apply == null) {
            throw new BizException("申请不存在");
        }
        if (!"pending".equals(apply.getStatus())) {
            throw new BizException("只能审核待审核的申请");
        }
        if (auditNote == null || auditNote.trim().isEmpty()) {
            throw new BizException("驳回原因不能为空");
        }
        if (auditNote.length() > 500) {
            throw new BizException("驳回原因不能超过500个字符");
        }
        apply.setStatus("rejected");
        apply.setAuditUserId(auditUserId);
        apply.setAuditTime(LocalDateTime.now());
        apply.setAuditNote(auditNote);
        borrowApplyMapper.update(apply);
        logger.info("借用申请驳回成功 - 申请ID:{}, 审批人ID:{}, 操作时间:{}, 操作结果:驳回, 驳回原因:{}", 
                applyId, auditUserId, LocalDateTime.now(), auditNote);
    }

    @Override
    @Transactional
    public void confirmBorrow(Integer applyId, Integer auditUserId) {
        if (applyId == null) {
            throw new BizException("申请ID不能为空");
        }
        BorrowApply apply = borrowApplyMapper.selectById(applyId);
        if (apply == null) {
            throw new BizException("申请不存在");
        }
        if (!"approved".equals(apply.getStatus())) {
            throw new BizException("只能确认已批准的申请");
        }
        apply.setStatus("borrowed");
        apply.setActualBorrowTime(LocalDateTime.now());
        borrowApplyMapper.update(apply);
        Device device = deviceMapper.selectById(apply.getDeviceId());
        if (device != null) {
            device.setStatus("borrowed");
            deviceMapper.update(device);
        }
        logger.info("设备借出确认成功 - 申请ID:{}, 审批人ID:{}, 操作时间:{}, 操作结果:已借出", 
                applyId, auditUserId, LocalDateTime.now());
    }

    @Override
    @Transactional
    public void confirmReturn(Integer applyId, Integer auditUserId, String returnNote) {
        if (applyId == null) {
            throw new BizException("申请ID不能为空");
        }
        BorrowApply apply = borrowApplyMapper.selectById(applyId);
        if (apply == null) {
            throw new BizException("申请不存在");
        }
        if (!"borrowed".equals(apply.getStatus())) {
            throw new BizException("只能确认借用中的设备归还");
        }
        if (returnNote == null || returnNote.trim().isEmpty()) {
            throw new BizException("归还备注不能为空");
        }
        if (returnNote.length() > 500) {
            throw new BizException("归还备注不能超过500个字符");
        }
        apply.setStatus("returned");
        apply.setActualReturnTime(LocalDateTime.now());
        apply.setReturnNote(returnNote);
        borrowApplyMapper.update(apply);
        Device device = deviceMapper.selectById(apply.getDeviceId());
        if (device != null) {
            device.setStatus("available");
            deviceMapper.update(device);
        }
        LocalDate today = LocalDate.now();
        if (apply.getEndDate() != null && today.isAfter(apply.getEndDate())) {
            Violation existing = violationService.getViolationByBorrowRecordId(applyId);
            if (existing == null) {
                long overdueDays = ChronoUnit.DAYS.between(apply.getEndDate(), today);
                Violation violation = new Violation();
                violation.setUserId(apply.getUserId());
                violation.setDeviceId(apply.getDeviceId());
                violation.setBorrowRecordId(applyId);
                violation.setViolationStartDate(apply.getEndDate().plusDays(1));
                violation.setViolationDays((int) overdueDays);
                violationService.createViolation(violation);
                logger.info("归还时自动创建违规记录 - 申请ID:{}, 超时天数:{}", applyId, overdueDays);
            } else {
                violationService.updateViolationDaysOnReturn(applyId);
                logger.info("归还时更新违规天数 - 申请ID:{}", applyId);
            }
        }
        logger.info("设备归还确认成功 - 申请ID:{}, 审批人ID:{}, 操作时间:{}, 操作结果:已归还, 归还备注:{}", 
                applyId, auditUserId, LocalDateTime.now(), returnNote);
    }

    @Override
    public BorrowApply getById(Integer applyId) {
        if (applyId == null) {
            throw new BizException("申请ID不能为空");
        }
        return borrowApplyMapper.selectById(applyId);
    }

    @Override
    public PageBean getMyApplications(Integer userId, Integer page, Integer pageSize) {
        if (page == null || page < 1) page = 1;
        if (pageSize == null || pageSize < 1) pageSize = 10;
        PageBean pageBean = new PageBean(page, pageSize);
        Integer total = borrowApplyMapper.selectCountByUserId(userId);
        pageBean.setTotal(total);
        List<BorrowApply> list = borrowApplyMapper.selectByUserIdAndPage(userId, pageBean.getStart(), pageSize);
        pageBean.setData(list);
        return pageBean;
    }

    @Override
    public PageBean getPendingApplications(Integer page, Integer pageSize) {
        if (page == null || page < 1) page = 1;
        if (pageSize == null || pageSize < 1) pageSize = 10;
        PageBean pageBean = new PageBean(page, pageSize);
        Integer total = borrowApplyMapper.selectCountByStatus("pending");
        pageBean.setTotal(total);
        List<BorrowApply> list = borrowApplyMapper.selectByStatusAndPage("pending", pageBean.getStart(), pageSize);
        pageBean.setData(list);
        return pageBean;
    }

    @Override
    public PageBean getAllApplications(Integer page, Integer pageSize) {
        if (page == null || page < 1) page = 1;
        if (pageSize == null || pageSize < 1) pageSize = 10;
        PageBean pageBean = new PageBean(page, pageSize);
        Integer total = borrowApplyMapper.selectCount();
        pageBean.setTotal(total);
        List<BorrowApply> list = borrowApplyMapper.selectByPage(pageBean.getStart(), pageSize);
        pageBean.setData(list);
        return pageBean;
    }

    @Override
    public PageBean getHistoryApplications(Integer userId, Integer page, Integer pageSize) {
        if (page == null || page < 1) page = 1;
        if (pageSize == null || pageSize < 1) pageSize = 10;
        PageBean pageBean = new PageBean(page, pageSize);
        Integer total = borrowApplyMapper.selectCountByUserId(userId);
        pageBean.setTotal(total);
        List<BorrowApply> list = borrowApplyMapper.selectByUserIdAndPage(userId, pageBean.getStart(), pageSize);
        pageBean.setData(list);
        return pageBean;
    }

    @Override
    public Integer getPendingCount() {
        return borrowApplyMapper.selectCountByStatus("pending");
    }

    @Override
    public Integer getBorrowedCount() {
        return borrowApplyMapper.selectCountByStatus("borrowed");
    }

    @Override
    public Integer getTodayCount() {
        return borrowApplyMapper.selectCountToday();
    }
}
