package com.contractrisk.agent.module.contract.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.contractrisk.agent.common.result.Result;
import com.contractrisk.agent.common.util.UserContext;
import com.contractrisk.agent.module.contract.entity.Contract;
import com.contractrisk.agent.module.contract.service.ContractService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/contract")
@RequiredArgsConstructor
public class ContractController {

    private final ContractService contractService;

    @PostMapping("/upload")
    public Result<Contract> upload(@RequestParam("file") MultipartFile file) {
        Long userId = UserContext.getUserId();
        return Result.ok(contractService.upload(file, userId));
    }

    @GetMapping("/list")
    public Result<Page<Contract>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = UserContext.getUserId();
        return Result.ok(contractService.list(userId, pageNum, pageSize));
    }

    @GetMapping("/{id}")
    public Result<Contract> detail(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        return Result.ok(contractService.getById(id, userId));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        contractService.delete(id, userId);
        return Result.ok();
    }
}
