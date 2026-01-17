package com.innowise.minispring.testapp;

import com.innowise.minispring.annotation.Component;
import com.innowise.minispring.annotation.Scope;

import java.util.UUID;

@Component
@Scope("prototype")
public class PrototypeBean {
    private final String id = UUID.randomUUID().toString();

    public String getId() {
        return id;
    }
}
