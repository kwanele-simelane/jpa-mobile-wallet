package com.example.digitalwallet.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.digitalwallet.entity.Transaction;
import com.example.digitalwallet.entity.TransactionType;
import com.example.digitalwallet.entity.Wallet;
import com.example.digitalwallet.repository.TransactionRepository;
import com.example.digitalwallet.repository.UserRepository;
import com.example.digitalwallet.repository.WalletRepository;

import jakarta.transaction.Transactional;

@Service
public class WalletService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;

    public WalletService(UserRepository userRepository, WalletRepository walletRepository, TransactionRepository transactionRepository){
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
    }

    public Wallet getWalletByUserId(Long userId){
        return walletRepository.findByUserId(userId);
    }

    public Double getBalance(Long  userId){
        Wallet wallet = walletRepository.findByUserId(userId);

        if(wallet == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Wallet not found for userId: " + userId);
        }

        return wallet.getBalance();
    }

    @Transactional
    public Wallet topUp(Long userId, Double amount){
        Wallet wallet = walletRepository.findByUserId(userId);
        wallet.setBalance(wallet.getBalance() + amount);

        Transaction transaction = new Transaction();
        transaction.setAmount(amount);
        transaction.setType(TransactionType.CREDIT);
        transaction.setWallet(wallet);
        transaction.setDescription("Top-up");
        transactionRepository.save(transaction);

        return walletRepository.save(wallet);
    }

    @Transactional
    public Wallet transfer(Long senderId, Long receiverId, Double amount) throws Exception{
        Wallet senderWallet = walletRepository.findByUserId(senderId);
        Wallet receiverWallet = walletRepository.findByUserId(receiverId);

        if(senderWallet.getBalance() < amount){
            throw new Exception("Insufficient balance");
        }

        senderWallet.setBalance(senderWallet.getBalance() - amount);
        receiverWallet.setBalance(receiverWallet.getBalance() + amount);

        Transaction debit = new Transaction();
        debit.setAmount(amount);
        debit.setType(TransactionType.DEBIT);
        debit.setWallet(senderWallet);
        debit.setDescription("Transfer to user: " + receiverId);

        Transaction credit = new Transaction();
        credit.setAmount(amount);
        credit.setType(TransactionType.CREDIT);
        credit.setWallet(receiverWallet);
        credit.setDescription("Receiver from user: " + senderId);

        transactionRepository.save(debit);
        transactionRepository.save(credit);

        return senderWallet;
    }

    public List<Transaction> getTransactions(Long userId){
        Wallet wallet = walletRepository.findByUserId(userId);

        return transactionRepository.findByWallet(wallet);
    }
    
}
