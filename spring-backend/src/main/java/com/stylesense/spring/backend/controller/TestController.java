package com.stylesense.spring.backend.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.google.cloud.firestore.Firestore;
import com.google.cloud.storage.Bucket;
import com.google.firebase.auth.FirebaseAuth;

@RestController
@RequestMapping("/test")
public class TestController {

    @Autowired
    private FirebaseAuth firebaseAuth;
    
    @Autowired
    private Firestore firestore;
    
    @Autowired(required = false)
    private Bucket storageBucket;

    @GetMapping("/health")
    public Map<String, Object> healthCheck() {
        return Map.of(
            "status", "UP",
            "service", "StyleSense SL Backend",
            "projectId", "stylesense-sl-38fc9",
            "timestamp", System.currentTimeMillis(),
            "version", "1.0.0"
        );
    }

    @GetMapping("/firebase")
    public Map<String, Object> testFirebaseConnection() {
        try {
            // Test Firestore connection
            var testDoc = firestore.collection("test").document("connection");
            Map<String, Object> dataMap = Map.of(
                "projectId", "stylesense-sl-38fc9",
                "timestamp", System.currentTimeMillis(),
                "status", "connected",
                "service", "StyleSense SL Backend"
            );
            @SuppressWarnings("null")
            var setResult = testDoc.set(dataMap);
            setResult.get();

            // Check storage status
            String storageStatus = storageBucket != null ? 
                "Connected to bucket: " + storageBucket.getName() : 
                "Storage not enabled - Enable in Firebase Console";

            return Map.of(
                "projectId", "stylesense-sl-38fc9",
                "firebaseAuth", firebaseAuth != null ? "Connected" : "Failed",
                "firestore", "Connected and tested - document created",
                "storage", storageStatus,
                "timestamp", System.currentTimeMillis(),
                "status", "Firebase services operational"
            );
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Map.of(
                "projectId", "stylesense-sl-38fc9",
                "status", "Error",
                "error", "Interrupted: " + e.getMessage(),
                "timestamp", System.currentTimeMillis()
            );
        } catch (java.util.concurrent.ExecutionException e) {
            return Map.of(
                "projectId", "stylesense-sl-38fc9",
                "status", "Error",
                "error", "Execution failed: " + e.getMessage(),
                "timestamp", System.currentTimeMillis()
            );
        } catch (RuntimeException e) {
            return Map.of(
                "projectId", "stylesense-sl-38fc9",
                "status", "Error",
                "error", "Runtime error: " + e.getMessage(),
                "timestamp", System.currentTimeMillis()
            );
        }
    }
}