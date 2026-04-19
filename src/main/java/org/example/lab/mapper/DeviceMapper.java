package org.example.lab.mapper;

import org.apache.ibatis.annotations.Param;
import org.example.lab.entity.Device;

import java.util.List;

public interface DeviceMapper {
    int insert(Device device);

    int update(Device device);

    int deleteById(Integer deviceId);

    Device selectById(Integer deviceId);

    Device selectByDeviceName(String deviceName);

    List<Device> selectAll();

    List<Device> selectByPage(@Param("start") Integer start, @Param("pageSize") Integer pageSize);

    List<Device> selectByCategoryId(@Param("categoryId") Integer categoryId);

    Integer selectCount();

    Integer selectCountByCategoryId(@Param("categoryId") Integer categoryId);

    List<Device> selectAvailable();

    Integer selectCountByStatus(@Param("status") String status);
}
