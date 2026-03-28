package com.contractrisk.agent;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@MapperScan("com.contractrisk.agent.module.*.mapper")
@EnableAsync
public class ContractRiskAgentApplication {
    public static void main(String[] args) {
        SpringApplication.run(ContractRiskAgentApplication.class, args);
    }
}
