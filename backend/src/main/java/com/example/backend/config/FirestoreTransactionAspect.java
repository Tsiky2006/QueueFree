package com.example.backend.config;

import com.example.backend.repository.FirestoreAccess;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Aspect
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class FirestoreTransactionAspect {
    private final FirestoreAccess firestore;

    public FirestoreTransactionAspect(FirestoreAccess firestore) {
        this.firestore = firestore;
    }

    @Around("@annotation(transactional)")
    public Object applyFirestoreTransaction(
            ProceedingJoinPoint invocation,
            Transactional transactional) throws Throwable {
        if (transactional.readOnly()) {
            return invocation.proceed();
        }
        return firestore.inTransaction(() -> {
            try {
                return invocation.proceed();
            } catch (RuntimeException exception) {
                throw exception;
            } catch (Error error) {
                throw error;
            } catch (Throwable exception) {
                throw new IllegalStateException("Echec de l'operation transactionnelle", exception);
            }
        });
    }
}
