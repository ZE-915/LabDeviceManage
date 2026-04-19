package org.example.lab.service;

import org.example.lab.common.PageBean;
import org.example.lab.entity.Device;

public interface DeviceService {
    void addDevice(Device device);

    void updateDevice(Device device);

    void deleteDevice(Integer deviceId);

    Device getDeviceById(Integer deviceId);

    PageBean getDevicesByPage(Integer page, Integer pageSize);

    PageBean getDevicesByPageAndCategory(Integer page, Integer pageSize, Integer categoryId);
}
