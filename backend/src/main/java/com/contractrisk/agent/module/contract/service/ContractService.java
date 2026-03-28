package com.contractrisk.agent.module.contract.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.contractrisk.agent.module.contract.entity.Contract;
import org.springframework.web.multipart.MultipartFile;

public interface ContractService {

    Contract upload(MultipartFile file, Long userId);

    Page<Contract> list(Long userId, Integer pageNum, Integer pageSize);

    Contract getById(Long id, Long userId);

    void delete(Long id, Long userId);
}
