package com.example.forum.config;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import java.util.UUID;

@Component
@Scope("prototype")
public class ActivityTracker {
    private final String instanceId = UUID.randomUUID().toString().substring(0, 6);
    public String getInstanceId() {
        return instanceId;
    }
}