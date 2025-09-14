package com.example.digitalwallet.controller;

import org.springframework.web.bind.annotation.*;

import com.example.digitalwallet.entity.Transaction;
import com.example.digitalwallet.entity.Wallet;
import com.example.digitalwallet.service.WalletService;

import java.util.*;

@RestController
@RequestMapping("/wallet")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService){
        this.walletService = walletService;
    }

    @GetMapping("/{userId}")
    public Double getBalance(@PathVariable Long userId){
        return walletService.getBalance(userId);
    }

    @PostMapping("/{userId}/topup")
    public Wallet topUp(@PathVariable Long userId, @RequestParam Double amount){
        return walletService.topUp(userId,amount);
    }
    
    @PostMapping("/transfer")
    public String transfer(
        @RequestParam Long fromUserId,
        @RequestParam Long toUserId,
        @RequestParam Long amount
    ){
        walletService.transfer(fromUserId, toUserId, amount);

        return "Transfer successful";
    }

    @GetMapping("/{userId}/transactions")
    public List<Transaction> getTransactions(@PathVariable Long userId){
        return walletService.getTransactions(userId);
    }
}
