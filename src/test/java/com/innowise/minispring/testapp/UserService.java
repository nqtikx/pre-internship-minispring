package com.innowise.minispring.testapp;

import com.innowise.minispring.annotation.Component;

@Component
public class UserService {
    public String getUserName() {
        return "Test User";
    }
}
