package org.example.lab.controller;

import org.example.lab.common.Result;
import org.example.lab.entity.User;
import org.example.lab.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;

@Controller
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/user/login")
    @ResponseBody
    public Result<User> login(@RequestParam String username, @RequestParam String password) {
        User user = userService.login(username, password);
        return Result.success(user);
    }

    @PostMapping("/user/register")
    @ResponseBody
    public Result<?> register(@RequestBody User user) {
        userService.register(user);
        return Result.success();
    }

    @GetMapping("/logout")
    public String logout() {
        userService.logout();
        return "redirect:/login";
    }

    @GetMapping("/user/profile")
    public String profilePage(Model model) {
        User currentUser = userService.getCurrentUser();
        model.addAttribute("user", currentUser);
        return "user/profile";
    }

    @PostMapping("/user/update")
    @ResponseBody
    public Result<?> update(@RequestBody User user) {
        userService.updateUser(user);
        return Result.success();
    }

    @PostMapping("/user/changePassword")
    @ResponseBody
    public Result<?> changePassword(@RequestParam Integer userId,
                                    @RequestParam String oldPassword,
                                    @RequestParam String newPassword) {
        userService.changePassword(userId, oldPassword, newPassword);
        return Result.success();
    }

    @GetMapping("/admin/users")
    public String userList(@RequestParam(defaultValue = "1") Integer page,
                           @RequestParam(defaultValue = "10") Integer pageSize,
                           Model model) {
        model.addAttribute("pageBean", userService.getUsersByPage(page, pageSize));
        model.addAttribute("user", userService.getCurrentUser());
        return "admin/users";
    }

    @PostMapping("/admin/user/disable")
    @ResponseBody
    public Result<?> disableUser(@RequestParam Integer userId) {
        userService.disableUser(userId);
        return Result.success();
    }

    @PostMapping("/admin/user/enable")
    @ResponseBody
    public Result<?> enableUser(@RequestParam Integer userId) {
        userService.enableUser(userId);
        return Result.success();
    }

    @PostMapping("/admin/user/delete")
    @ResponseBody
    public Result<?> deleteUser(@RequestParam Integer userId) {
        userService.deleteUser(userId);
        return Result.success();
    }

    @GetMapping("/admin/user/edit/{userId}")
    public String editUserPage(@PathVariable Integer userId, Model model) {
        model.addAttribute("editUser", userService.getUserById(userId));
        model.addAttribute("user", userService.getCurrentUser());
        return "admin/user-edit";
    }

    @PostMapping("/admin/user/update")
    @ResponseBody
    public Result<?> adminUpdateUser(@RequestBody User user) {
        userService.updateUser(user);
        return Result.success();
    }
}
