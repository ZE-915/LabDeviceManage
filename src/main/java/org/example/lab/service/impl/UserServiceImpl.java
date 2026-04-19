package org.example.lab.service.impl;

import org.example.lab.common.PageBean;
import org.example.lab.entity.User;
import org.example.lab.exception.BizException;
import org.example.lab.mapper.UserMapper;
import org.example.lab.service.UserService;
import org.example.lab.util.MD5Util;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpSession;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private HttpSession session;

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{4,50}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");

    @Override
    @Transactional
    public void register(User user) {
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            throw new BizException("用户名不能为空");
        }
        if (user.getUsername().length() < 4 || user.getUsername().length() > 50) {
            throw new BizException("用户名长度需在4-50个字符之间");
        }
        if (!USERNAME_PATTERN.matcher(user.getUsername()).matches()) {
            throw new BizException("用户名只能包含字母、数字、下划线");
        }
        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            throw new BizException("密码不能为空");
        }
        if (user.getPassword().length() < 6 || user.getPassword().length() > 20) {
            throw new BizException("密码长度需在6-20个字符之间");
        }
        if (user.getRealName() == null || user.getRealName().trim().isEmpty()) {
            throw new BizException("真实姓名不能为空");
        }
        if (user.getRealName().length() < 2 || user.getRealName().length() > 50) {
            throw new BizException("真实姓名长度需在2-50个字符之间");
        }
        if (user.getStudentNo() == null || user.getStudentNo().trim().isEmpty()) {
            throw new BizException("学号/工号不能为空");
        }
        if (user.getStudentNo().length() > 20) {
            throw new BizException("学号/工号长度不能超过20个字符");
        }
        if (user.getRole() == null || user.getRole().trim().isEmpty()) {
            throw new BizException("角色不能为空");
        }
        if (!"admin".equals(user.getRole()) && !"user".equals(user.getRole())) {
            throw new BizException("角色只能是admin或user");
        }
        if (user.getPhone() != null && !user.getPhone().trim().isEmpty()) {
            if (!PHONE_PATTERN.matcher(user.getPhone()).matches()) {
                throw new BizException("手机号格式不正确");
            }
        }
        if (user.getEmail() != null && !user.getEmail().trim().isEmpty()) {
            if (!EMAIL_PATTERN.matcher(user.getEmail()).matches()) {
                throw new BizException("邮箱格式不正确");
            }
        }
        User existUser = userMapper.selectByUsername(user.getUsername());
        if (existUser != null) {
            throw new BizException("用户名已存在");
        }
        existUser = userMapper.selectByStudentNo(user.getStudentNo());
        if (existUser != null) {
            throw new BizException("学号/工号已存在");
        }
        user.setPassword(MD5Util.encryptPassword(user.getPassword()));
        user.setStatus("active");
        userMapper.insert(user);
        log.info("用户注册成功: {}", user.getUsername());
    }

    @Override
    public User login(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            throw new BizException("用户名不能为空");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new BizException("密码不能为空");
        }
        User user = userMapper.selectByUsername(username);
        if (user == null) {
            throw new BizException("用户名或密码错误");
        }
        if (!MD5Util.verifyPassword(password, user.getPassword())) {
            throw new BizException("用户名或密码错误");
        }
        if ("inactive".equals(user.getStatus())) {
            throw new BizException("账号已被禁用，请联系管理员");
        }
        userMapper.updateLastLoginTime(user.getUserId());
        session.setAttribute("user", user);
        log.info("用户登录成功: {}", username);
        return user;
    }

    @Override
    public void logout() {
        session.invalidate();
    }

    @Override
    public User getCurrentUser() {
        return (User) session.getAttribute("user");
    }

    @Override
    @Transactional
    public void updateUser(User user) {
        if (user.getUserId() == null) {
            throw new BizException("用户ID不能为空");
        }
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            throw new BizException("请先登录");
        }
        User existingUser = userMapper.selectById(user.getUserId());
        if (existingUser == null) {
            throw new BizException("用户不存在");
        }
        if (user.getRealName() != null) {
            if (user.getRealName().trim().isEmpty()) {
                throw new BizException("真实姓名不能为空");
            }
            if (user.getRealName().length() < 2 || user.getRealName().length() > 50) {
                throw new BizException("真实姓名长度需在2-50个字符之间");
            }
            existingUser.setRealName(user.getRealName());
        }
        if (user.getPhone() != null) {
            if (!user.getPhone().trim().isEmpty() && !PHONE_PATTERN.matcher(user.getPhone()).matches()) {
                throw new BizException("手机号格式不正确");
            }
            existingUser.setPhone(user.getPhone());
        }
        if (user.getEmail() != null) {
            if (!user.getEmail().trim().isEmpty() && !EMAIL_PATTERN.matcher(user.getEmail()).matches()) {
                throw new BizException("邮箱格式不正确");
            }
            existingUser.setEmail(user.getEmail());
        }
        if ("admin".equals(currentUser.getRole())) {
            if (user.getStudentNo() != null && !user.getStudentNo().equals(existingUser.getStudentNo())) {
                if (user.getStudentNo().trim().isEmpty()) {
                    throw new BizException("学号/工号不能为空");
                }
                if (user.getStudentNo().length() > 20) {
                    throw new BizException("学号/工号长度不能超过20个字符");
                }
                User sameStudentNoUser = userMapper.selectByStudentNo(user.getStudentNo());
                if (sameStudentNoUser != null && !sameStudentNoUser.getUserId().equals(user.getUserId())) {
                    throw new BizException("学号/工号已存在");
                }
                existingUser.setStudentNo(user.getStudentNo());
            }
            if (user.getRole() != null) {
                if (!"admin".equals(user.getRole()) && !"user".equals(user.getRole())) {
                    throw new BizException("角色只能是admin或user");
                }
                existingUser.setRole(user.getRole());
            }
            if (user.getStatus() != null) {
                if (!"active".equals(user.getStatus()) && !"inactive".equals(user.getStatus())) {
                    throw new BizException("状态只能是active或inactive");
                }
                existingUser.setStatus(user.getStatus());
            }
        }
        userMapper.update(existingUser);
        if (currentUser.getUserId().equals(existingUser.getUserId())) {
            session.setAttribute("user", existingUser);
        }
        log.info("用户信息更新成功: userId={}", user.getUserId());
    }

    @Override
    @Transactional
    public void changePassword(Integer userId, String oldPassword, String newPassword) {
        if (userId == null) {
            throw new BizException("用户ID不能为空");
        }
        if (oldPassword == null || oldPassword.trim().isEmpty()) {
            throw new BizException("旧密码不能为空");
        }
        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new BizException("新密码不能为空");
        }
        if (newPassword.length() < 6 || newPassword.length() > 20) {
            throw new BizException("新密码长度需在6-20个字符之间");
        }
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        if (!MD5Util.verifyPassword(oldPassword, user.getPassword())) {
            throw new BizException("旧密码不正确");
        }
        if (oldPassword.equals(newPassword)) {
            throw new BizException("新密码不能与旧密码相同");
        }
        user.setPassword(MD5Util.encryptPassword(newPassword));
        userMapper.update(user);
        log.info("用户修改密码成功: userId={}", userId);
    }

    @Override
    @Transactional
    public void disableUser(Integer userId) {
        if (userId == null) {
            throw new BizException("用户ID不能为空");
        }
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            throw new BizException("请先登录");
        }
        if (currentUser.getUserId().equals(userId)) {
            throw new BizException("不能禁用自己的账号");
        }
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        user.setStatus("inactive");
        userMapper.update(user);
        log.info("用户已禁用: userId={}", userId);
    }

    @Override
    @Transactional
    public void enableUser(Integer userId) {
        if (userId == null) {
            throw new BizException("用户ID不能为空");
        }
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            throw new BizException("请先登录");
        }
        if (currentUser.getUserId().equals(userId)) {
            throw new BizException("不能启用自己的账号");
        }
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        user.setStatus("active");
        userMapper.update(user);
        log.info("用户已启用: userId={}", userId);
    }

    @Override
    @Transactional
    public void deleteUser(Integer userId) {
        if (userId == null) {
            throw new BizException("用户ID不能为空");
        }
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        userMapper.deleteById(userId);
        log.info("用户已删除: userId={}", userId);
    }

    @Override
    public PageBean getUsersByPage(Integer page, Integer pageSize) {
        if (page == null || page < 1) page = 1;
        if (pageSize == null || pageSize < 1) pageSize = 10;
        PageBean pageBean = new PageBean(page, pageSize);
        Integer total = userMapper.selectCount();
        pageBean.setTotal(total);
        List<User> users = userMapper.selectByPage(pageBean.getStart(), pageSize);
        pageBean.setData(users);
        return pageBean;
    }

    @Override
    public User getUserById(Integer userId) {
        if (userId == null) {
            throw new BizException("用户ID不能为空");
        }
        return userMapper.selectById(userId);
    }
}
