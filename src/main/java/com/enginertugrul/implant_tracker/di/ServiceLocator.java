package com.enginertugrul.implant_tracker.di;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


/**
 * Holds application service instances and returns them by type at injection time.
 *
 * <p>Stores mappings registered by {@link com.enginertugrul.implant_tracker.config.DependencyConfig} and queried by {@link DependencyInjector}.
 *
 * <p>Thread safety: the only instance is created when the class is initialized, and the services are stored in a
 * {@link ConcurrentHashMap}, so one thread can register services while other threads read them.
 *
 * @apiNote Callers should register all services during application startup before any controller injection occurs.
 * @see com.enginertugrul.implant_tracker.config.DependencyConfig
 * @see DependencyInjector
 * @see InjectService
 */
public class ServiceLocator {

    private static final ServiceLocator INSTANCE = new ServiceLocator();
    private final Map<Class<?>, Object> services = new ConcurrentHashMap<>();

    private ServiceLocator() {
        // This private constructor ensures concrete ServiceLocator object can't be created outside of this class, using the keyword 'new'.
        // This aims to create only one object of ServiceLocator, per application.
    }


    /**
     * Returns the only {@code ServiceLocator} of the application.
     *
     * @return the shared instance; never {@code null}
     */
    public static ServiceLocator getInstance() {
        return INSTANCE;
    }

    /**
     * Registers a service instance under its service type. A second registration for the same type replaces the first.
     *
     * @param serviceClass the class token used as the lookup key; must not be {@code null}
     * @param serviceInstance the service instance to register; must not be {@code null}
     * @throws NullPointerException if {@code serviceClass} or {@code serviceInstance} is {@code null}
     */
    public void registerService(Class<?> serviceClass, Object serviceInstance) {
        services.put(serviceClass, serviceInstance);
    }

    /**
     * Retrieves a previously registered service instance by its service type.
     *
     * @param serviceClass the class token used as the lookup key; must not be {@code null}
     * @return the registered service instance cast to {@code T}; never {@code null}
     * @throws IllegalStateException if no service is registered for {@code serviceClass}
     * @throws NullPointerException if {@code serviceClass} is {@code null}
     * @implNote The implementation performs an unchecked cast. The caller is
     *           responsible for using the correct class token to obtain a
     *           compatible type.
     */
    @SuppressWarnings("unchecked")
    public <T> T getService(Class<?> serviceClass) {
        if (!services.containsKey(serviceClass)) {
            throw new IllegalStateException("No service registered for " + serviceClass.getSimpleName());
        }
        return (T) services.get(serviceClass);
    }

}