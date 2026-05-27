package com.taskportal.service;

import com.taskportal.entity.Task;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;

/**
 * Mock blockchain service — generates SHA-256 hash of task data
 * to simulate an immutable audit trail (bonus requirement).
 */
@Service
public class BlockchainService {

    public String generateHash(Task task) {
        try {
            String data = task.getTitle()
                    + (task.getDescription() != null ? task.getDescription() : "")
                    + (task.getStatus() != null ? task.getStatus().name() : "")
                    + (task.getPriority() != null ? task.getPriority().name() : "")
                    + Instant.now().toEpochMilli();

            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data.getBytes(StandardCharsets.UTF_8));

            StringBuilder hex = new StringBuilder();
            for (byte b : hash) hex.append(String.format("%02x", b));
            return hex.toString();
        } catch (Exception e) {
            return null;
        }
    }
}
