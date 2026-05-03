package com.digitalwallet.wallet.client;


import com.digitalwallet.wallet.dto.TransactionRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "TRANSACTION-SERVICE")
public interface TransactionClient {

    @PostMapping("/api/transactions")
    void saveTransaction(@RequestBody TransactionRequest request);

}
