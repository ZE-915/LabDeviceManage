package org.example.lab.controller;

import org.example.lab.common.PageBean;
import org.example.lab.entity.User;
import org.example.lab.service.BorrowApplyService;
import org.example.lab.service.DeviceService;
import org.example.lab.service.UserService;
import org.example.lab.service.ViolationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class IndexController {

    @Autowired
    private UserService userService;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private BorrowApplyService borrowApplyService;

    @Autowired
    private ViolationService violationService;

    @GetMapping("/")
    public String index(Model model) {
        User currentUser = userService.getCurrentUser();
        model.addAttribute("user", currentUser);
        if (currentUser != null && "admin".equals(currentUser.getRole())) {
            model.addAttribute("pendingCount", borrowApplyService.getPendingCount());
            model.addAttribute("borrowedCount", borrowApplyService.getBorrowedCount());
            model.addAttribute("todayCount", borrowApplyService.getTodayCount());
            model.addAttribute("deviceTotal", deviceService.getDevicesByPage(1, 1).getTotal());
            model.addAttribute("violationUntreatedCount", violationService.getViolationsByStatus("untreated", 1, 1).getTotal());
        }
        if (currentUser != null && "user".equals(currentUser.getRole())) {
            model.addAttribute("myUntreatedViolationCount", violationService.getUntreatedCountByUserId(currentUser.getUserId()));
        }
        return "index";
    }

    @GetMapping("/history")
    public String historyList(@RequestParam(defaultValue = "1") Integer page,
                              @RequestParam(defaultValue = "10") Integer pageSize,
                              Model model) {
        User currentUser = userService.getCurrentUser();
        if ("admin".equals(currentUser.getRole())) {
            model.addAttribute("pageBean", borrowApplyService.getAllApplications(page, pageSize));
        } else {
            model.addAttribute("pageBean", borrowApplyService.getHistoryApplications(currentUser.getUserId(), page, pageSize));
        }
        model.addAttribute("user", currentUser);
        return "borrow/history";
    }
}
