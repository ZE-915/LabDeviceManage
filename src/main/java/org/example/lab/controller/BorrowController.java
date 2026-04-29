package org.example.lab.controller;

import org.example.lab.common.PageBean;
import org.example.lab.common.Result;
import org.example.lab.entity.BorrowApply;
import org.example.lab.entity.Device;
import org.example.lab.entity.User;
import org.example.lab.entity.Violation;
import org.example.lab.service.BorrowApplyService;
import org.example.lab.service.CategoryService;
import org.example.lab.service.DeviceService;
import org.example.lab.service.UserService;
import org.example.lab.service.ViolationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class BorrowController {

    @Autowired
    private BorrowApplyService borrowApplyService;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private UserService userService;

    @Autowired
    private ViolationService violationService;

    @GetMapping("/borrow/apply")
    public String applyPage(@RequestParam(required = false) Integer deviceId, Model model) {
        if (deviceId != null) {
            Device device = deviceService.getDeviceById(deviceId);
            model.addAttribute("selectedDevice", device);
        }
        model.addAttribute("devices", deviceService.getDevicesByPage(1, 1000).getData());
        model.addAttribute("user", userService.getCurrentUser());
        return "borrow/apply";
    }

    @PostMapping("/borrow/apply")
    @ResponseBody
    public Result<?> apply(@RequestBody BorrowApply apply) {
        User currentUser = userService.getCurrentUser();
        apply.setUserId(currentUser.getUserId());
        borrowApplyService.apply(apply);
        return Result.success();
    }

    @GetMapping("/borrow/my")
    public String myApplications(@RequestParam(defaultValue = "1") Integer page,
                                @RequestParam(defaultValue = "10") Integer pageSize,
                                Model model) {
        User currentUser = userService.getCurrentUser();
        model.addAttribute("pageBean", borrowApplyService.getMyApplications(currentUser.getUserId(), page, pageSize));
        model.addAttribute("user", currentUser);
        return "borrow/my";
    }

    @PostMapping("/borrow/cancel")
    @ResponseBody
    public Result<?> cancel(@RequestParam Integer applyId) {
        User currentUser = userService.getCurrentUser();
        borrowApplyService.cancel(applyId, currentUser.getUserId());
        return Result.success();
    }

    @GetMapping("/borrow/detail/{applyId}")
    public String detail(@PathVariable Integer applyId, Model model) {
        BorrowApply apply = borrowApplyService.getById(applyId);
        model.addAttribute("borrowApply", apply);
        model.addAttribute("user", userService.getCurrentUser());
        Violation violation = violationService.getViolationByBorrowRecordId(applyId);
        model.addAttribute("violation", violation);
        return "borrow/detail";
    }

    @GetMapping("/admin/borrow/pending")
    public String pendingList(@RequestParam(defaultValue = "1") Integer page,
                              @RequestParam(defaultValue = "10") Integer pageSize,
                              Model model) {
        model.addAttribute("pageBean", borrowApplyService.getPendingApplications(page, pageSize));
        model.addAttribute("user", userService.getCurrentUser());
        return "admin/borrow-pending";
    }

    @GetMapping("/admin/borrow/all")
    public String allList(@RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer pageSize,
                          Model model) {
        model.addAttribute("pageBean", borrowApplyService.getAllApplications(page, pageSize));
        model.addAttribute("user", userService.getCurrentUser());
        return "admin/borrow-all";
    }

    @PostMapping("/admin/borrow/approve")
    @ResponseBody
    public Result<?> approve(@RequestParam Integer applyId) {
        User currentUser = userService.getCurrentUser();
        borrowApplyService.approve(applyId, currentUser.getUserId());
        return Result.success();
    }

    @PostMapping("/admin/borrow/reject")
    @ResponseBody
    public Result<?> reject(@RequestParam Integer applyId, @RequestParam String auditNote) {
        User currentUser = userService.getCurrentUser();
        borrowApplyService.reject(applyId, currentUser.getUserId(), auditNote);
        return Result.success();
    }

    @PostMapping("/admin/borrow/confirmBorrow")
    @ResponseBody
    public Result<?> confirmBorrow(@RequestParam Integer applyId) {
        User currentUser = userService.getCurrentUser();
        borrowApplyService.confirmBorrow(applyId, currentUser.getUserId());
        return Result.success();
    }

    @PostMapping("/admin/borrow/confirmReturn")
    @ResponseBody
    public Result<?> confirmReturn(@RequestParam Integer applyId,
                                   @RequestParam String returnNote) {
        User currentUser = userService.getCurrentUser();
        borrowApplyService.confirmReturn(applyId, currentUser.getUserId(), returnNote);
        return Result.success();
    }
}
