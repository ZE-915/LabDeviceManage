package org.example.lab.service.impl;

import org.example.lab.common.PageBean;
import org.example.lab.entity.Device;
import org.example.lab.exception.BizException;
import org.example.lab.mapper.DeviceMapper;
import org.example.lab.service.DeviceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class DeviceServiceImpl implements DeviceService {

    @Autowired
    private DeviceMapper deviceMapper;

    @Override
    @Transactional
    public void addDevice(Device device) {
        if (device.getDeviceName() == null || device.getDeviceName().trim().isEmpty()) {
            throw new BizException("设备名称不能为空");
        }
        if (device.getDeviceName().length() > 100) {
            throw new BizException("设备名称长度不能超过100个字符");
        }
        Device existDevice = deviceMapper.selectByDeviceName(device.getDeviceName());
        if (existDevice != null) {
            throw new BizException("设备名称已存在");
        }
        if (device.getDeviceModel() == null || device.getDeviceModel().trim().isEmpty()) {
            throw new BizException("设备型号不能为空");
        }
        if (device.getCategoryId() == null) {
            throw new BizException("请选择设备分类");
        }
        if (device.getLocation() == null || device.getLocation().trim().isEmpty()) {
            throw new BizException("存放位置不能为空");
        }
        if (device.getPurchaseDate() == null) {
            throw new BizException("购入日期不能为空");
        }
        if (device.getPurchaseDate().isAfter(LocalDate.now())) {
            throw new BizException("购入日期不能晚于当前日期");
        }
        if (device.getStatus() == null || device.getStatus().trim().isEmpty()) {
            throw new BizException("设备状态不能为空");
        }
        if (!"available".equals(device.getStatus()) && !"maintenance".equals(device.getStatus()) && !"retired".equals(device.getStatus())) {
            throw new BizException("新增时设备状态只能是available、maintenance或retired");
        }
        if (device.getMaxBorrowDays() == null) {
            throw new BizException("最长借用天数不能为空");
        }
        if (device.getMaxBorrowDays() < 1 || device.getMaxBorrowDays() > 365) {
            throw new BizException("最长借用天数需在1-365之间");
        }
        deviceMapper.insert(device);
    }

    @Override
    @Transactional
    public void updateDevice(Device device) {
        if (device.getDeviceId() == null) {
            throw new BizException("设备ID不能为空");
        }
        Device existingDevice = deviceMapper.selectById(device.getDeviceId());
        if (existingDevice == null) {
            throw new BizException("设备不存在");
        }
        if ("borrowed".equals(existingDevice.getStatus()) && device.getStatus() != null) {
            throw new BizException("设备当前处于借用中，禁止修改状态");
        }
        if (device.getDeviceName() != null) {
            if (device.getDeviceName().trim().isEmpty()) {
                throw new BizException("设备名称不能为空");
            }
            Device sameNameDevice = deviceMapper.selectByDeviceName(device.getDeviceName());
            if (sameNameDevice != null && !sameNameDevice.getDeviceId().equals(device.getDeviceId())) {
                throw new BizException("设备名称已存在");
            }
            existingDevice.setDeviceName(device.getDeviceName());
        }
        if (device.getDeviceModel() != null) {
            existingDevice.setDeviceModel(device.getDeviceModel());
        }
        if (device.getCategoryId() != null) {
            existingDevice.setCategoryId(device.getCategoryId());
        }
        if (device.getLocation() != null) {
            existingDevice.setLocation(device.getLocation());
        }
        if (device.getPurchaseDate() != null) {
            if (device.getPurchaseDate().isAfter(LocalDate.now())) {
                throw new BizException("购入日期不能晚于当前日期");
            }
            existingDevice.setPurchaseDate(device.getPurchaseDate());
        }
        if (device.getMaxBorrowDays() != null) {
            if (device.getMaxBorrowDays() < 1 || device.getMaxBorrowDays() > 365) {
                throw new BizException("最长借用天数需在1-365之间");
            }
            existingDevice.setMaxBorrowDays(device.getMaxBorrowDays());
        }
        if (device.getStatus() != null) {
            if (!"available".equals(device.getStatus()) && !"maintenance".equals(device.getStatus()) && !"retired".equals(device.getStatus())) {
                throw new BizException("设备状态只能是available、maintenance或retired");
            }
            existingDevice.setStatus(device.getStatus());
        }
        deviceMapper.update(existingDevice);
    }

    @Override
    @Transactional
    public void deleteDevice(Integer deviceId) {
        if (deviceId == null) {
            throw new BizException("设备ID不能为空");
        }
        Device device = deviceMapper.selectById(deviceId);
        if (device == null) {
            throw new BizException("设备不存在");
        }
        if ("borrowed".equals(device.getStatus())) {
            throw new BizException("设备当前处于借用中，禁止删除");
        }
        deviceMapper.deleteById(deviceId);
    }

    @Override
    public Device getDeviceById(Integer deviceId) {
        if (deviceId == null) {
            throw new BizException("设备ID不能为空");
        }
        return deviceMapper.selectById(deviceId);
    }

    @Override
    public PageBean getDevicesByPage(Integer page, Integer pageSize) {
        if (page == null || page < 1) page = 1;
        if (pageSize == null || pageSize < 1) pageSize = 10;
        PageBean pageBean = new PageBean(page, pageSize);
        Integer total = deviceMapper.selectCount();
        pageBean.setTotal(total);
        List<Device> devices = deviceMapper.selectByPage(pageBean.getStart(), pageSize);
        pageBean.setData(devices);
        return pageBean;
    }

    @Override
    public PageBean getDevicesByPageAndCategory(Integer page, Integer pageSize, Integer categoryId) {
        if (page == null || page < 1) page = 1;
        if (pageSize == null || pageSize < 1) pageSize = 10;
        PageBean pageBean = new PageBean(page, pageSize);
        Integer total;
        List<Device> devices;
        if (categoryId == null || categoryId == 0) {
            total = deviceMapper.selectCount();
            devices = deviceMapper.selectByPage(pageBean.getStart(), pageSize);
        } else {
            total = deviceMapper.selectCountByCategoryId(categoryId);
            devices = deviceMapper.selectByCategoryId(categoryId);
        }
        pageBean.setTotal(total);
        pageBean.setData(devices);
        return pageBean;
    }
}
