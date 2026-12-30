package com.expensetracker.service;

import com.expensetracker.dto.FinancialSummary;
import com.expensetracker.entity.Transaction;
import com.expensetracker.entity.TransactionType;
import com.expensetracker.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class TransactionService {
    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository){
        this.transactionRepository = transactionRepository;
    }

    // create transaction
    public Transaction createTransaction(Transaction transaction){
        return transactionRepository.save(transaction);
    }

    // get all transaction
    public List<Transaction> getAllTransaction() {
        return transactionRepository.findAll();
    }

    //get transaction by id
    public Transaction getTransactionById(Long id){
        return transactionRepository.findById(id)
                .orElseThrow( ()->
                        new RuntimeException("Transaction not found"));
    }

    // Update transaction
    public Transaction updateTransaction(Long id, Transaction updatedTransaction){
        Transaction existingTransaction = getTransactionById(id);

        existingTransaction.setTitle(updatedTransaction.getTitle());
        existingTransaction.setAmount(updatedTransaction.getAmount());
        existingTransaction.setType(updatedTransaction.getType());
        existingTransaction.setCategory(updatedTransaction.getCategory());
        existingTransaction.setDescription(updatedTransaction.getDescription());
        existingTransaction.setTransactionDate(updatedTransaction.getTransactionDate());

        return transactionRepository.save(existingTransaction);
    }

    // Delete transaction
    public void deleteTransaction(Long id){
        Transaction transaction = getTransactionById(id);
        transactionRepository.delete(transaction);
    }

    // Calculate total income
    public BigDecimal getTotalIncome() {
        return transactionRepository.calculateTotalByType(TransactionType.INCOME);
    }

    // Calculate total expenses
    public BigDecimal getTotalExpenses() {
        return transactionRepository.calculateTotalByType(TransactionType.EXPENSE);
    }

    // Calculate complete financial summary
    public FinancialSummary getFinancialSummary() {
        BigDecimal totalIncome = getTotalIncome();
        BigDecimal totalExpense = getTotalExpenses();
        BigDecimal balance = totalIncome.subtract(totalExpense);

        return new FinancialSummary(
                totalIncome,
                totalExpense,
                balance
        );
    }
}
