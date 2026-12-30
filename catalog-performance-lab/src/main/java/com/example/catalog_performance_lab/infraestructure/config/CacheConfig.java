// package com.example.catalog_performance_lab.infraestructure.config;

// import java.time.Duration;
// import java.util.List;

// import org.springframework.cache.CacheManager;
// import org.springframework.cache.caffeine.CaffeineCache;
// import org.springframework.cache.support.SimpleCacheManager;
// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;

// import com.github.benmanes.caffeine.cache.Caffeine;

// @Configuration
// public class CacheConfig {

//     @Bean
//     CacheManager cacheManager() {
//         SimpleCacheManager cacheManager = new SimpleCacheManager();

//         CaffeineCache productsCache = new CaffeineCache("products",
//                 Caffeine.newBuilder()
//                         .expireAfterWrite(Duration.ofSeconds(10))
//                         .maximumSize(1000)
//                         .recordStats()
//                         .build());

//         CaffeineCache categoryCache = new CaffeineCache("category",
//                 Caffeine.newBuilder()
//                         .expireAfterWrite(Duration.ofHours(1))
//                         .maximumSize(200)
//                         .recordStats()
//                         .build());

//         cacheManager.setCaches(List.of(productsCache, categoryCache));

//         return cacheManager;
//     }

// }
