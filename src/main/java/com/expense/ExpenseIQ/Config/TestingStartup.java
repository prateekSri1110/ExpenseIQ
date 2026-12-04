package com.expense.ExpenseIQ.Config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class TestingStartup {
    @EventListener(ApplicationReadyEvent.class)
    public void appStart() {
        log.info("Application started running appStart() method called");
    }

    @EventListener(ContextClosedEvent.class)
    public void appShutdown() {
        log.info("Application stopped running appShutdown() method called");
    }
}
