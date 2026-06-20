package com.enginertugrul.implant_tracker.di;

import java.util.HashMap;
import java.util.Map;


/**
 * Holds application service instances and returns them by type at injection time.
 *
 * <p> Stores mappings registered by {@link com.enginertugrul.implant_tracker.config.DependencyConfig} and queried by {@link DependencyInjector}.
 *
 * @implNote The singleton instance is lazily created without synchronization and the backing {@link java.util.Map} is a {@link java.util.HashMap}.
 * @apiNote Callers should register all services during application startup before any controller injection occurs.
 * @see com.enginertugrul.implant_tracker.config.DependencyConfig
 * @see DependencyInjector
 * @see InjectService
 */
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

    /**
     * Registers a service instance under its service type.
     * <p>
     * @param serviceClass the class token used as the lookup key; may be {@code null} but will be stored as-is in the map.
     * @param serviceInstance the service instance to register; may be {@code null}.
     */
    public void registerService(Class<?> serviceClass, Object serviceInstance) {
        services.put(serviceClass, serviceInstance);
    }

    /**
     * Retrieves a previously registered service instance by its service type.
     * <p>
     * @param serviceClass the class token used as the lookup key; may be {@code null}.
     * @return the registered service instance cast to {@code T}, or {@code null} if no mapping exists for {@code serviceClass}.
     * @implNote The implementation performs an unchecked cast. The caller is
     *           responsible for using the correct class token to obtain a
     *           compatible type.
     */
    @SuppressWarnings("unchecked")
    public <T> T getService(Class<?> serviceClass) {
        return (T) services.get(serviceClass);
    }



}
