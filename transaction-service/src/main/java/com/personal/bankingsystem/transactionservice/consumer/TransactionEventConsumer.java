package com.personal.bankingsystem.transactionservice.consumer;

import com.personal.bankingsystem.transactionservice.model.Transaction;
import com.personal.bankingsystem.transactionservice.model.TransactionStatus;
import com.personal.bankingsystem.transactionservice.repository.TransactionRepository;
import com.personal.bankingsystem.transactionservice.service.TransactionProcessingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Consumes transaction-events from Kafka and processes them asynchronously with retry handling.
 * Idempotent: skips if transaction already COMPLETED or FAILED.
 */
@Component
public class TransactionEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(TransactionEventConsumer.class);

    private final TransactionRepository transactionRepository;
    private final TransactionProcessingService transactionProcessingService;

    public TransactionEventConsumer(TransactionRepository transactionRepository,
                                    TransactionProcessingService transactionProcessingService) {
        this.transactionRepository = transactionRepository;
        this.transactionProcessingService = transactionProcessingService;
    }

    @KafkaListener(topics = "transaction-events", groupId = "transaction-processor")
    public void consume(@Payload Map<String, Object> payload,
                        @Header(value = KafkaHeaders.RECEIVED_KEY, required = false) String key) {
        String transactionId = key != null ? key : (String) payload.get("transactionId");
        if (transactionId == null) {
            log.warn("Ignoring message without transactionId");
            return;
        }
        transactionRepository.findByTransactionId(transactionId).ifPresentOrElse(
                tx -> {
                    if (tx.getStatus() == TransactionStatus.COMPLETED || tx.getStatus() == TransactionStatus.FAILED) {
                        log.info("Idempotent skip: transaction {} already {}", transactionId, tx.getStatus());
                    } else {
                        transactionProcessingService.processTransaction(tx);
                    }
                },
                () -> log.warn("Transaction not found for id: {}", transactionId)
        );
    }
}
