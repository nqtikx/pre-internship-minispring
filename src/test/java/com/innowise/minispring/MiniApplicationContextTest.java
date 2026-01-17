package com.innowise.minispring;

import com.innowise.minispring.context.MiniApplicationContext;
import com.innowise.minispring.testapp.ContextProbe;
import com.innowise.minispring.testapp.PrototypeBean;
import com.innowise.minispring.testapp.UserController;
import com.innowise.minispring.testapp.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

class MiniApplicationContextTest {

    private static final String BASE_PACKAGE = "com.innowise.minispring.testapp";

    @BeforeEach
    void setUp() {
        ContextProbe.reset();
    }

    @Test
    void contextLoading_shouldInstantiateComponentsOnStartup() {
        new MiniApplicationContext(BASE_PACKAGE);
        assertEquals(1, ContextProbe.getCreatedCount());
    }

    @Test
    void diVerification_shouldInjectAutowiredField() {
        MiniApplicationContext context = new MiniApplicationContext(BASE_PACKAGE);

        UserController controller = context.getBean(UserController.class);
        assertNotNull(controller.getUserService());
        assertSame(context.getBean(UserService.class), controller.getUserService());
    }

    @Test
    void lifecycleVerification_shouldCallAfterPropertiesSetAfterInjection() {
        MiniApplicationContext context = new MiniApplicationContext(BASE_PACKAGE);

        UserController controller = context.getBean(UserController.class);

        assertEquals("Controller Initialized with user: Test User", controller.getInitMessage());
        assertEquals(1, controller.getInitCalls());

        UserController controllerAgain = context.getBean(UserController.class);
        assertSame(controller, controllerAgain);
        assertEquals(1, controllerAgain.getInitCalls());
    }

    @Test
    void scopeVerification_prototypeShouldReturnDifferentInstances() {
        MiniApplicationContext context = new MiniApplicationContext(BASE_PACKAGE);

        PrototypeBean a = context.getBean(PrototypeBean.class);
        PrototypeBean b = context.getBean(PrototypeBean.class);

        assertNotSame(a, b);
        assertNotEquals(a.getId(), b.getId());
    }
}
