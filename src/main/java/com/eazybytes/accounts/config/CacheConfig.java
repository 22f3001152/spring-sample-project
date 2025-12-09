package com.eazybytes.accounts.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        // Define caches explicitly so cache manager knows about them (avoids "Cannot find cache named")
        return new ConcurrentMapCacheManager(
                "accounts.getAccountById",
                "accounts.getAccountByName",
                "customers.getCustomerById",
                "customers.getCustomerByName"
        );
    }
}

