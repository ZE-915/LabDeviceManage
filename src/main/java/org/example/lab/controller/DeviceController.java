package org.example.lab.controller;

import org.example.lab.common.PageBean;
import org.example.lab.common.Result;
import org.example.lab.entity.Category;
import org.example.lab.entity.Device;
import org.example.lab.entity.User;
import org.example.lab.service.CategoryService;
import org.example.lab.service.DeviceService;
import org.example.lab.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class DeviceController {

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private UserService userService;

    @GetMapping("/devices")
    public String deviceList(@RequestParam(defaultValue = "1") Integer page,
                             @RequestParam(defaultValue = "10") Integer pageSize,
                             @RequestParam(required = false) Integer categoryId,
                             Model model) {
        PageBean pageBean;
        if (categoryId != null && categoryId > 0) {
            pageBean = deviceService.getDevicesByPageAndCategory(page, pageSize, categoryId);
        } else {
            pageBean = deviceService.getDevicesByPage(page, pageSize);
        }
        model.addAttribute("pageBean", pageBean);
        model.addAttribute("categories", categoryService.getCategoryTree());
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("user", userService.getCurrentUser());
        return "device/list";
    }

    @GetMapping("/device/detail/{deviceId}")
    public String deviceDetail(@PathVariable Integer deviceId, Model model) {
        Device device = deviceService.getDeviceById(deviceId);
        model.addAttribute("device", device);
        model.addAttribute("user", userService.getCurrentUser());
        return "device/detail";
    }

    @GetMapping("/admin/devices")
    public String adminDeviceList(@RequestParam(defaultValue = "1") Integer page,
                                  @RequestParam(defaultValue = "10") Integer pageSize,
                                  Model model) {
        model.addAttribute("pageBean", deviceService.getDevicesByPage(page, pageSize));
        model.addAttribute("user", userService.getCurrentUser());
        return "admin/devices";
    }

    @GetMapping("/admin/device/add")
    public String addDevicePage(Model model) {
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("user", userService.getCurrentUser());
        return "admin/device-add";
    }

    @PostMapping("/admin/device/add")
    @ResponseBody
    public Result<?> addDevice(@RequestBody Device device) {
        deviceService.addDevice(device);
        return Result.success();
    }

    @GetMapping("/admin/device/edit/{deviceId}")
    public String editDevicePage(@PathVariable Integer deviceId, Model model) {
        model.addAttribute("device", deviceService.getDeviceById(deviceId));
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("user", userService.getCurrentUser());
        return "admin/device-edit";
    }

    @PostMapping("/admin/device/update")
    @ResponseBody
    public Result<?> updateDevice(@RequestBody Device device) {
        deviceService.updateDevice(device);
        return Result.success();
    }

    @PostMapping("/admin/device/delete")
    @ResponseBody
    public Result<?> deleteDevice(@RequestParam Integer deviceId) {
        deviceService.deleteDevice(deviceId);
        return Result.success();
    }
}
