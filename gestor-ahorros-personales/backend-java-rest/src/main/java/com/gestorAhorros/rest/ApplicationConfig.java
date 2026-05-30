package com.gestorAhorros.rest;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

import java.util.Set;

/**
 * Punto de entrada JAX-RS.
 * Mapea todos los recursos REST bajo el prefijo /api.
 */
@ApplicationPath("api")
public class ApplicationConfig extends Application {

    @Override
    public Set<Class<?>> getClasses() {
        return Set.of(
                AuthResource.class,
                CategoryResource.class,
                MovementResource.class,
                JacksonConfig.class
        );
    }
}
