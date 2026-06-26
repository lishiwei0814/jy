package com.aquaculture.controller;

import com.aquaculture.entity.Pond;
import com.aquaculture.service.PondService;
import com.aquaculture.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/pond")
@CrossOrigin(origins = "*")
public class PondController {

    @Autowired
    private PondService pondService;

    @GetMapping("/list")
    public Result<List<Pond>> list() {
        return Result.success(pondService.list());
    }

    @GetMapping("/{id}")
    public Result<Pond> getById(@PathVariable Long id) {
        return Result.success(pondService.getById(id));
    }

    @PostMapping("/add")
    public Result<Void> add(@RequestBody Pond pond) {
        boolean success = pondService.save(pond);
        return success ? Result.success() : Result.error("添加失败");
    }

    @PutMapping("/update")
    public Result<Void> update(@RequestBody Pond pond) {
        boolean success = pondService.updateById(pond);
        return success ? Result.success() : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        boolean success = pondService.removeById(id);
        return success ? Result.success() : Result.error("删除失败");
    }
}