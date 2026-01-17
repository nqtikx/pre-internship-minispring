package com.innowise.minispring.testapp;

import com.innowise.minispring.annotation.Autowired;
import com.innowise.minispring.annotation.Component;
import com.innowise.minispring.context.InitializingBean;

@Component
public class UserController implements InitializingBean {

    @Autowired
    private UserService userService;

    private String initMessage;
    private int initCalls;

    public UserService getUserService() {
        return userService;
    }

    public String getInitMessage() {
        return initMessage;
    }

    public int getInitCalls() {
        return initCalls;
    }

    @Override
    public void afterPropertiesSet() {
        initCalls++;
        initMessage = "Controller Initialized with user: " + userService.getUserName();
    }
}
