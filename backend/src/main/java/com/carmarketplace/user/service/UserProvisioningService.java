package com.carmarketplace.user.service;

import com.carmarketplace.user.entity.User;
import com.carmarketplace.user.entity.UserRole;
import com.carmarketplace.user.entity.UserStatus;
import com.carmarketplace.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

@Service
@RequiredArgsConstructor
public class UserProvisioningService {

    private final UserRepository userRepository;
    private final PlatformTransactionManager transactionManager;

    public User findOrProvision(String clerkUserId) {
        return userRepository.findByClerkUserId(clerkUserId)
                .orElseGet(() -> createUserSafely(clerkUserId));
    }

    private User createUserSafely(String clerkUserId) {
        TransactionTemplate requiresNew = new TransactionTemplate(transactionManager);
        requiresNew.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);

        try {
            return requiresNew.execute(status -> {
                User newUser = User.builder()
                        .clerkUserId(clerkUserId)
                        .role(UserRole.USER)
                        .status(UserStatus.ACTIVE)
                        .build();
                return userRepository.saveAndFlush(newUser);
            });
        } catch (DataIntegrityViolationException ex) {
            return userRepository.findByClerkUserId(clerkUserId)
                    .orElseThrow(() -> ex);
        }
    }
}

