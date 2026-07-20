// DeviceService.java
package com.aquaculture.service;

import com.aquaculture.entity.Device;
import com.aquaculture.entity.DeviceLog;
import com.aquaculture.entity.WaterQuality;
import com.aquaculture.mapper.DeviceMapper;
import com.aquaculture.mapper.DeviceLogMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class DeviceService {

    @Autowired
    private DeviceMapper deviceMapper;

    @Autowired
    private DeviceLogMapper deviceLogMapper;

    // 设备状态缓存
    private final Map<Long, Device> deviceCache = new ConcurrentHashMap<>();

    /**
     * 获取设备列表
     */
    public List<Device> getDeviceList(Long pondId, String deviceType) {
        return deviceMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Device>()
                        .eq(pondId != null && pondId > 0, "pond_id", pondId)
                        .eq(deviceType != null && !deviceType.isEmpty(), "device_type", deviceType)
                        .eq("is_enabled", 1)
        );
    }

    /**
     * 控制设备 - 启动
     */
    @Transactional
    public boolean startDevice(Long deviceId, String operator) {
        Device device = deviceMapper.selectById(deviceId);
        if (device == null || !"online".equals(device.getStatus())) {
            return false;
        }
        // 实际应该通过MQTT/Modbus发送指令
        device.setStatus("running");
        deviceMapper.updateById(device);
        logDeviceAction(deviceId, device.getDeviceName(), "start", operator, "success", "");
        log.info("设备启动: {}", device.getDeviceName());
        return true;
    }

    /**
     * 控制设备 - 停止
     */
    @Transactional
    public boolean stopDevice(Long deviceId, String operator) {
        Device device = deviceMapper.selectById(deviceId);
        if (device == null) return false;
        device.setStatus("stopped");
        deviceMapper.updateById(device);
        logDeviceAction(deviceId, device.getDeviceName(), "stop", operator, "success", "");
        log.info("设备停止: {}", device.getDeviceName());
        return true;
    }

    /**
     * 根据水质数据自动控制设备
     */
    @Transactional
    public void autoControlDevices(WaterQuality waterQuality) {
        // 获取该塘口所有在线设备
        List<Device> devices = deviceMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Device>()
                        .eq("pond_id", waterQuality.getPondId())
                        .eq("status", "online")
                        .eq("is_enabled", 1)
        );

        for (Device device : devices) {
            switch (device.getDeviceType()) {
                case "aerator": // 增氧机
                    if (waterQuality.getDissolvedOxygen() != null &&
                            waterQuality.getDissolvedOxygen().doubleValue() < 4.0) {
                        // 溶解氧低于4mg/L，自动开启增氧机
                        if (!"running".equals(device.getStatus())) {
                            startDevice(device.getId(), "Auto");
                            log.info("自动开启增氧机: {} (溶解氧={})",
                                    device.getDeviceName(), waterQuality.getDissolvedOxygen());
                        }
                    } else if (waterQuality.getDissolvedOxygen() != null && waterQuality.getDissolvedOxygen().doubleValue() > 6.0) {
                        // 溶解氧高于6mg/L，自动关闭增氧机（节能）
                        if ("running".equals(device.getStatus())) {
                            stopDevice(device.getId(), "Auto");
                            log.info("自动关闭增氧机: {} (溶解氧={})",
                                    device.getDeviceName(), waterQuality.getDissolvedOxygen());
                        }
                    }
                    break;
                case "pump": // 水泵
                    // 根据水温或水位自动控制
                    break;
                case "feeder": // 投饵机
                    // 根据养殖阶段定时投喂
                    break;
                default:
                    break;
            }
        }
    }

    /**
     * 记录设备操作日志
     */
    private void logDeviceAction(Long deviceId, String deviceName, String action,
                                 String operator, String status, String remark) {
        DeviceLog log = new DeviceLog();
        log.setDeviceId(deviceId);
        log.setDeviceName(deviceName);
        log.setAction(action);
        log.setOperator(operator);
        log.setStatus(status);
        log.setRemark(remark);
        deviceLogMapper.insert(log);
    }

    /**
     * 获取设备操作日志
     */
    public List<DeviceLog> getDeviceLogs(Long deviceId, Integer limit) {
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<DeviceLog> wrapper =
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        if (deviceId != null && deviceId > 0) {
            wrapper.eq("device_id", deviceId);
        }
        wrapper.orderByDesc("create_time");
        if (limit != null && limit > 0) {
            wrapper.last("LIMIT " + limit);
        }
        return deviceLogMapper.selectList(wrapper);
    }

    /**
     * 更新设备在线状态（由定时任务调用）
     */
    public boolean addDevice(Device device) {
        if (device.getIsEnabled() == null) {
            device.setIsEnabled(1);
        }
        if (device.getStatus() == null || device.getStatus().isBlank()) {
            device.setStatus("offline");
        }
        return deviceMapper.insert(device) > 0;
    }

    public boolean updateDevice(Device device) {
        return deviceMapper.updateById(device) > 0;
    }

    @Transactional
    public boolean deleteDevice(Long id) {
        deviceLogMapper.delete(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<DeviceLog>()
                .eq("device_id", id));
        return deviceMapper.deleteById(id) > 0;
    }

    public Map<String, Object> getDeviceDashboard(Long pondId) {
        List<Device> devices = getDeviceList(pondId, null);
        Map<String, Object> dashboard = new HashMap<>();
        dashboard.put("devices", devices);
        dashboard.put("total", devices.size());
        dashboard.put("running", countByStatus(devices, "running"));
        dashboard.put("online", countByStatus(devices, "online"));
        dashboard.put("offline", countByStatus(devices, "offline"));
        dashboard.put("fault", countByStatus(devices, "fault"));
        return dashboard;
    }

    private long countByStatus(List<Device> devices, String status) {
        return devices.stream().filter(device -> status.equals(device.getStatus())).count();
    }

    public void updateDeviceStatus() {
        // 实际应该通过心跳检测更新设备状态
        deviceMapper.selectList(null).forEach(device -> {
            // 模拟检查设备是否在线
            if (Math.random() > 0.05) { // 5%的故障率
                if (!"running".equals(device.getStatus()) && !"stopped".equals(device.getStatus())) {
                    device.setStatus("online");
                    device.setLastOnlineTime(LocalDateTime.now());
                    deviceMapper.updateById(device);
                }
            }
        });
    }
}
