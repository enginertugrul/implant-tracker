package com.avalansheee.patient_reminder_logger.di;

import java.lang.reflect.Field;

public final class InjectionSupport {
    private InjectionSupport() {}

    public static void wire(Object controller) {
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
