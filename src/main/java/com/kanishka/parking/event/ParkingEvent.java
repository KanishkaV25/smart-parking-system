package com.kanishka.parking.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class ParkingEvent extends ApplicationEvent {

    private final String action;
    private final String username;
    private final String details;

    public ParkingEvent(Object source, String action, String username, String details) {
        super(source);
        this.action = action;
        this.username = username;
        this.details = details;
    }
}
