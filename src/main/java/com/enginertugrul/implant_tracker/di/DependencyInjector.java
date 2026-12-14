package com.enginertugrul.implant_tracker.di;

import java.lang.reflect.Field;


/**
 * Performs reflection-based injection of services into controller fields annotated with {@link InjectService}.
 *
 * <p>Resolves services through {@link ServiceLocator#getInstance()} and assigns matching instances to annotated fields by type.
 *
 * @implNote The implementation scans declared fields, temporarily overrides accessibility, and ignores {@link IllegalAccessException}.
 * @apiNote Controllers should declare fields with {@code @InjectService} whose types are registered in {@link ServiceLocator}.
 * @see ServiceLocator
 * @see InjectService
 */
public final class DependencyInjector {
    private DependencyInjector() {}


    /**
     * Injects registered services into {@code @InjectService} fields declared on the controller.
     *
     * @param controller the controller instance whose declared fields are inspected for {@code @InjectService}; must not be {@code null}.
     * @throws NullPointerException if {@code controller} is {@code null}.
     * @throws IllegalStateException if the type of an {@code @InjectService} field has no registered service.
     * @see ServiceLocator#getService(Class)
     */
    public static void injectDependencies(Object controller) {
        ServiceLocator locator = ServiceLocator.getInstance();
        for (Field field : controller.getClass().getDeclaredFields()) {
            if (!field.isAnnotationPresent(InjectService.class)) continue;
            Object service = locator.getService(field.getType());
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
