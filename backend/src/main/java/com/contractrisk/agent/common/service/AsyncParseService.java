package com.contractrisk.agent.common.service;

import com.contractrisk.agent.module.contract.entity.Contract;
import com.contractrisk.agent.module.contract.mapper.ContractMapper;
import com.contractrisk.agent.module.contract.service.ContractParserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * 异步合同解析服务：使用Spring TaskExecutor管理线程，避免new Thread()
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AsyncParseService {

    private final ContractMapper contractMapper;
    private final ContractParserService parserService;

    @Async
    public void parseContractAsync(Long contractId) {
        Contract contract = contractMapper.selectById(contractId);
        if (contract == null) {
            log.error("合同不存在, contractId={}", contractId);
            return;
        }

        try {
            String rawText = parserService.parse(contract);

            if (rawText != null && !rawText.isBlank()) {
                contract.setRawText(rawText);
                contract.setParseStatus(2); // 解析完成
            } else {
                contract.setParseStatus(3); // 解析失败
                log.warn("合同解析结果为空, contractId={}", contractId);
            }
            contractMapper.updateById(contract);
            log.info("合同解析完成, contractId={}, textLength={}", contractId,
                    rawText != null ? rawText.length() : 0);

        } catch (Exception e) {
            log.error("合同解析异常, contractId={}", contractId, e);
            contract.setParseStatus(3); // 解析失败
            contractMapper.updateById(contract);
        }
    }
}
