package com.bank.saga_orchestrator.infrastructure.config;

import com.bank.saga_orchestrator.infrastructure.clients.AccountServiceClient;
import com.bank.saga_orchestrator.infrastructure.clients.BankApiClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.cloud.openfeign.FeignClientsConfiguration;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableFeignClients(clients = {BankApiClient.class, AccountServiceClient.class})
public class FeignClientsConfig extends FeignClientsConfiguration {
}
