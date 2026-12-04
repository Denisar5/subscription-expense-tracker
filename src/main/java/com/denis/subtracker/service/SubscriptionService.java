package com.denis.subtracker.service;


import com.denis.subtracker.dto.CreateSubscriptionRequest;
import com.denis.subtracker.dto.SubscriptionResponse;
import com.denis.subtracker.entity.Category;
import com.denis.subtracker.entity.Subscription;
import com.denis.subtracker.entity.SubscriptionStatus;
import com.denis.subtracker.entity.User;
import com.denis.subtracker.exception.ResourceNotFoundException;
import com.denis.subtracker.repository.CategoryRepository;
import com.denis.subtracker.repository.SubscriptionRepository;
import com.denis.subtracker.repository.UserRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    public SubscriptionService(SubscriptionRepository subscriptionRepository, UserRepository userRepository, CategoryRepository categoryRepository) {
        this.subscriptionRepository = subscriptionRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional
    public SubscriptionResponse createSubscription(CreateSubscriptionRequest request) {
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found " + request.userId()));
        Category category = null;

        if(request.categoryId() != null){
            category = categoryRepository.findById(request.categoryId()).orElseThrow(() -> new ResourceNotFoundException("Category not found " + request.categoryId()));
            if(!category.getUser().getId().equals(user.getId())){
                throw new ResourceNotFoundException("Category does not belong to this User");
            }

        }

        Subscription subscription = new Subscription(
                user,
                category,
                request.name().trim(),
                request.amount(),
                request.billingCycle(),
                request.nextBillingDate()
        );
        Subscription savedSubscription = subscriptionRepository.save(subscription);
        return toResponse(savedSubscription);

    }

    public List<SubscriptionResponse> getSubscriptionsByUserId(UUID userId, SubscriptionStatus status) {
        if(!userRepository.existsById(userId)){
            throw new ResourceNotFoundException("User not found " + userId);
        }
        List<Subscription> subscriptions = (status == null) ? subscriptionRepository.findByUserId(userId) : subscriptionRepository.findByUserIdAndStatus(userId, status);

        return subscriptions.stream().map(this::toResponse).toList();
    }

    @Transactional
    public SubscriptionResponse updateSubscriptionStatus(UUID id, SubscriptionStatus status) {
        Subscription subscription = subscriptionRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Subscription not found " + id));
        subscription.setStatus(status);
        return toResponse(subscription);
    }


    public SubscriptionResponse getSubscriptionById(UUID id){
        Subscription subscription = subscriptionRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Subscription not found: " + id));
        return toResponse(subscription);
    }

    @Transactional
    public void deleteSubscription(UUID id) {
        if(!subscriptionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Subscription not found " + id);
        }
        subscriptionRepository.deleteById(id);
    }


    private SubscriptionResponse toResponse(Subscription subscription) {
        UUID categoryId = subscription.getCategory() != null ? subscription.getCategory().getId() : null;

        return new SubscriptionResponse(
                subscription.getId(),
                subscription.getUser().getId(),
                categoryId,
                subscription.getName(),
                subscription.getAmount(),
                subscription.getBillingCycle(),
                subscription.getNextBillingDate(),
                subscription.getStatus()
        );
    }
}
