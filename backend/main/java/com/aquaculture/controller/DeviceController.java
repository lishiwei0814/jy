// DeviceController.java
package com.aquaculture.controller;

import com.aquaculture.entity.Device;
import com.aquaculture.entity.DeviceLog;
import com.aquaculture.service.DeviceService;
import com.aquaculture.utils.Result;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/device")
public class DeviceController {

    @Autowired
    private DeviceService deviceService;

    // 获取设备列表
    @GetMapping("/list")
    public Result<List<Device>> getDevices(
            @RequestParam(required = false) Long pondId,
            @RequestParam(required = false) String deviceType) {
        return Result.success(deviceService.getDeviceList(pondId, deviceType));
    }

    // 启动设备
    @PostMapping("/{id}/start")
    public Result<Void> startDevice(@PathVariable Long id, @RequestBody Map<String, String> params,
                                    HttpServletRequest request) {
        // 操作人身份从JWT获取，防止伪造；TODO 后续可查询用户名
        String operator = String.valueOf(request.getAttribute("userId"));
        boolean success = deviceService.startDevice(id, operator);
        return success ? Result.success() : Result.error("启动失败，请检查设备状态");
    }

    // 停止设备
    @PostMapping("/{id}/stop")
    public Result<Void> stopDevice(@PathVariable Long id, @RequestBody Map<String, String> params,
                                   HttpServletRequest request) {
        // 操作人身份从JWT获取，防止伪造；TODO 后续可查询用户名
        String operator = String.valueOf(request.getAttribute("userId"));
        boolean success = deviceService.stopDevice(id, operator);
        return success ? Result.success() : Result.error("停止失败");
    }

    // 获取设备操作日志
    @GetMapping("/logs")
    public Result<List<DeviceLog>> getLogs(
            @RequestParam(required = false) Long deviceId,
            @RequestParam(defaultValue = "50") Integer limit) {
        return Result.success(deviceService.getDeviceLogs(deviceId, limit));
    }

    // 添加设备
    @PostMapping("/add")
    public Result<Void> addDevice(@RequestBody Device device) {
        device.setStatus("offline");
        boolean success = deviceService.addDevice(device);
        return success ? Result.success() : Result.error("添加失败");
    }

    // 更新设备
    @PutMapping("/update")
    public Result<Void> updateDevice(@RequestBody Device device) {
        boolean success = deviceService.updateDevice(device);
        return success ? Result.success() : Result.error("更新失败");
    }

    // 删除设备
    @DeleteMapping("/{id}")
    public Result<Void> deleteDevice(@PathVariable Long id) {
        boolean success = deviceService.deleteDevice(id);
        return success ? Result.success() : Result.error("删除失败");
    }

    // 获取设备控制面板数据
    @GetMapping("/dashboard/{pondId}")
    public Result<Map<String, Object>> getDashboard(@PathVariable Long pondId) {
        return Result.success(deviceService.getDeviceDashboard(pondId));
    }
}