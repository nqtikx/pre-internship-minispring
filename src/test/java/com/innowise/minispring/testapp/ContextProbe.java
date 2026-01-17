package com.innowise.minispring.testapp;

import com.innowise.minispring.annotation.Component;

@Component
public class ContextProbe {

    private static int createdCount;

    public ContextProbe() {
        createdCount++;
    }

    public static int getCreatedCount() {
        return createdCount;
    }

    public static void reset() {
        createdCount = 0;
    }
}
