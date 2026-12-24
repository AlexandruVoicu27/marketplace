package ro.alexandru.marketplace.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.cache.transaction.TransactionAwareCacheManagerProxy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableCaching          // turns on @Cacheable / @CacheEvict
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        // the cache lives in the app's memory: a map  email -> CachedUser
        ConcurrentMapCacheManager memory = new ConcurrentMapCacheManager("users", "categories");
        memory.setAllowNullValues(false);   //doesnt store nothing, a null is treated as an error.

        // so the cache never shows data the database doesn't have yet
        return new TransactionAwareCacheManagerProxy(memory);
    }
}