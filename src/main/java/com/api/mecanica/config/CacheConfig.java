package com.api.mecanica.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

/**
 * Habilita @Cacheable. Sem provedor configurado, o Spring usa um cache em memória
 * (ConcurrentHashMap), suficiente para os dados da FIPE, que mudam pouco.
 */
@Configuration
@EnableCaching
public class CacheConfig {

    public static final String FIPE_MARCAS = "fipe-marcas";
    public static final String FIPE_MODELOS = "fipe-modelos";
    public static final String FIPE_ANOS = "fipe-anos";
    public static final String FIPE_VALOR = "fipe-valor";
}
