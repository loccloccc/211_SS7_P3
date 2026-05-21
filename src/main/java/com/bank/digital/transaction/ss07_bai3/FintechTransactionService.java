package com.bank.digital.transaction.ss07_bai3;

import org.springframework.stereotype.Service;

@Service
public class FintechTransactionService {

    @RequiresOTP
    public String withdraw(double amount, String otp) {
        return "Rút tiền thành công với số tiền: " + amount;
    }

    @RequiresOTP
    public String transfer(String toUser, double amount, String otp) {
        return String.format("Chuyển khoản thành công %sđ tới tài khoản %s", amount, toUser);
    }

    public String getBalance(String accountNumber) {
        return "Số dư của tài khoản " + accountNumber + " là: 50,000,000 VND";
    }
}