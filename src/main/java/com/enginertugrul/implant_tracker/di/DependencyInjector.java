package com.enginertugrul.implant_tracker.di;

import java.lang.reflect.Field;

public final class DependencyInjector {
    private DependencyInjector() {}

    public static void injectDependencies(Object controller) {
        ServiceLocator locator = ServiceLocator.getInstance();
        for (Field field : controller.getClass().getDeclaredFields()) {
            if (!field.isAnnotationPresent(InjectService.class)) continue;
            Object service = locator.getService(field.getType());
            if (service == null) continue;
            boolean accessible = field.canAccess(controller);
            try {
                field.setAccessible(true);
                field.set(controller, service);
            } catch (IllegalAccessException ignored) {
            } finally {
                field.setAccessible(accessible);
            }
        }
    }
}
