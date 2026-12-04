package com.denis.subtracker.service;


import com.denis.subtracker.dto.CreateTransactionRequest;
import com.denis.subtracker.dto.TransactionResponse;
import com.denis.subtracker.entity.Category;
import com.denis.subtracker.entity.Subscription;
import com.denis.subtracker.entity.Transaction;
import com.denis.subtracker.entity.User;
import com.denis.subtracker.exception.ResourceNotFoundException;
import com.denis.subtracker.repository.CategoryRepository;
import com.denis.subtracker.repository.SubscriptionRepository;
import com.denis.subtracker.repository.TransactionRepository;
import com.denis.subtracker.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final CategoryRepository categoryRepository;

    public TransactionService(TransactionRepository transactionRepository, UserRepository userRepository, SubscriptionRepository subscriptionRepository, CategoryRepository categoryRepository) {
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional
    public TransactionResponse createTransaction(CreateTransactionRequest request) {
        User user = userRepository.findById(request.userId()).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Subscription subscription = null;
        if(request.subscriptionId() != null) {
            subscription = subscriptionRepository.findById(request.subscriptionId()).orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));
            if(!subscription.getUser().getId().equals(user.getId())){
                throw new ResourceNotFoundException("User does not belong to the subscription");
            }

        }
        Category category = null;
        if(request.categoryId() != null) {
            category = categoryRepository.findById(request.categoryId()).orElseThrow(() -> new ResourceNotFoundException("Category not found"));
            if(!category.getUser().getId().equals(user.getId())){
                throw new ResourceNotFoundException("User does not belong to the category");
            }
        }
        Instant billedAt = request.billedAt() != null ? request.billedAt() : Instant.now();
        Transaction transaction = transactionRepository.save(new Transaction(user, subscription, category, request.amount(), billedAt));
        return toResponse(transaction);
    }

    public List<TransactionResponse> getTransactionsByUserId(UUID userId) {
        if(!userRepository.existsById(userId)){
            throw new ResourceNotFoundException("User not found");
        }
        List<TransactionResponse> transactions = transactionRepository.findByUserIdOrderByBilledAtDesc(userId).stream().map(this::toResponse).toList();
        return transactions;
    }


    @Transactional
    public void deleteTransaction(UUID transactionId) {
        if(!transactionRepository.existsById(transactionId)){
            throw new ResourceNotFoundException("Transaction not found");
        }
        transactionRepository.deleteById(transactionId);
    }


    private TransactionResponse toResponse(Transaction transaction) {
        UUID subscriptionId = transaction.getSubscription() != null ? transaction.getSubscription().getId() : null;
        UUID categoryId = transaction.getCategory() != null ? transaction.getCategory().getId() : null;
        return new TransactionResponse(
                transaction.getId(),
                transaction.getUser().getId(),
                subscriptionId,
                categoryId,
                transaction.getAmount(),
                transaction.getBilledAt()
        );
    }
}
