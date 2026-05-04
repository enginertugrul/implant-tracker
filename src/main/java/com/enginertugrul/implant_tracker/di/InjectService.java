package com.enginertugrul.implant_tracker.di;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;


/**
 * Marks a controller field for service injection by {@link DependencyInjector} at runtime.
 * <p>
 * Uses {@link RetentionPolicy#RUNTIME} so the annotation is available to reflection and limits usage to {@link ElementType#FIELD}.
 * <p>
 * @apiNote Fields annotated with {@code InjectService} must have types registered in {@link ServiceLocator} by {@link com.enginertugrul.implant_tracker.config.DependencyConfig}.
 * @see DependencyInjector
 * @see ServiceLocator
 * @see com.enginertugrul.implant_tracker.config.DependencyConfig
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface InjectService {

}
