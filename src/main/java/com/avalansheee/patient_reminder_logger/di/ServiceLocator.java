package com.avalansheee.patient_reminder_logger.di;

import java.util.HashMap;
import java.util.Map;

public class ServiceLocator {

    private static ServiceLocator instance;
    private final Map< Class<?>, Object> services = new HashMap<>();

    private ServiceLocator() {
        // This private constructor ensures concrete ServiceLocator object can't be created outside of this class, using the keyword 'new'.
        // This aims to create only one object of ServiceLocator, per application.
    }

    public static ServiceLocator getInstance() {
        if (instance == null) {
            instance = new ServiceLocator();
        }
        return instance;
    }

    public void registerService(Class<?> serviceClass, Object serviceInterface) {
        services.put(serviceClass, serviceInterface);
    }

    @SuppressWarnings("unchecked")
    public <T> T getService(Class<?> serviceClass) {
        return (T) services.get(serviceClass);
    }



}
