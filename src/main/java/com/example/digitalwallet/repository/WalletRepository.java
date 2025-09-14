package com.example.digitalwallet.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.digitalwallet.entity.Wallet;

public interface WalletRepository extends JpaRepository<Wallet, Long>{
    Wallet findByUserId(Long userId);
} 