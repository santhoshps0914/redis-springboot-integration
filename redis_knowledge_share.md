# Redis Knowledge Share Guide

A practical, team-ready guide covering essential Redis commands, running Redis with Docker Compose, and integrating Redis into **Spring Boot 4.0+** applications.

---

## Table of Contents

1. [Essential Redis Commands](#1-essential-redis-commands)
   - [Strings](#strings)
   - [Hashes](#hashes)
   - [Lists](#lists)
   - [Sets](#sets)
   - [Sorted Sets (ZSets)](#sorted-sets-zsets)
   - [Key Management & Expiration (TTL)](#key-management--expiration-ttl)
   - [Pub/Sub (Publish / Subscribe)](#pubsub-publish--subscribe)
   - [Transactions](#transactions)
   - [Server & Diagnostics](#server--diagnostics)
2. [Running Redis with Docker & Docker Compose](#2-running-redis-with-docker--docker-compose)
3. [Spring Boot 4.0+ Integration (Step-by-Step)](#3-spring-boot-40-integration-step-by-step)

---

## 1. Essential Redis Commands

### Strings
Strings are the most basic Redis data type. They can store text, serialized JSON, or numbers (up to 512 MB).

| Command | Description | Example |
| :--- | :--- | :--- |
| `SET key value [EX sec]` | Sets the value of a key. Optional `EX` sets expiration in seconds; `NX` sets only if key does not exist. | `SET user:100:name "Alice" EX 3600` |
| `GET key` | Retrieves the value of a key. Returns `(nil)` if not found. | `GET user:100:name` |
| `MSET k1 v1 k2 v2` | Sets multiple keys atomically in a single command. | `MSET app:env "prod" app:version "4.0"` |
| `MGET k1 k2` | Retrieves values of multiple keys at once. | `MGET app:env app:version` |
| `INCR key` / `DECR key` | Atomically increments or decrements an integer value by 1 (great for counters and rate limiting). | `INCR page:views:home` |
| `INCRBY key amount` | Atomically increments a key by a specific integer. | `INCRBY user:100:points 50` |
| `SETNX key value` | Sets a key only if it does not already exist (returns `1` if set, `0` otherwise). | `SETNX lock:order:99 "locked"` |

---

### Hashes
Hashes are maps of field-value pairs—ideal for representing objects (e.g., user profiles, product details) without serializing the entire object for a single field update.

| Command | Description | Example |
| :--- | :--- | :--- |
| `HSET key field val [f2 v2]` | Sets one or more field-value pairs in a hash. | `HSET user:100 name "Alice" role "Admin" age 30` |
| `HGET key field` | Gets the value of a specific field in a hash. | `HGET user:100 role` |
| `HGETALL key` | Returns all fields and values in the hash. | `HGETALL user:100` |
| `HDEL key field [f2]` | Deletes one or more fields from a hash. | `HDEL user:100 age` |
| `HEXISTS key field` | Checks if a field exists in a hash (`1` = yes, `0` = no). | `HEXISTS user:100 email` |
| `HINCRBY key field amount` | Increments an integer field inside a hash. | `HINCRBY user:100 logins 1` |

---

### Lists
Lists are ordered collections of strings (implemented as linked lists). Commonly used for queues, stacks, and recent activity feeds.

| Command | Description | Example |
| :--- | :--- | :--- |
| `LPUSH key val [v2]` | Inserts elements at the **head** (left) of the list. | `LPUSH queue:emails "msg1" "msg2"` |
| `RPUSH key val [v2]` | Inserts elements at the **tail** (right) of the list. | `RPUSH queue:emails "msg3"` |
| `LPOP key [count]` | Removes and returns element(s) from the head. | `LPOP queue:emails` |
| `RPOP key [count]` | Removes and returns element(s) from the tail. | `RPOP queue:emails` |
| `LRANGE key start stop` | Returns elements in a range (`0 -1` returns the entire list). | `LRANGE queue:emails 0 -1` |
| `LLEN key` | Returns the length of the list. | `LLEN queue:emails` |

---

### Sets
Sets are unordered collections of **unique** strings. Great for tags, unique visitor tracking, and set operations (union, intersection).

| Command | Description | Example |
| :--- | :--- | :--- |
| `SADD key member [m2]` | Adds one or more unique members to a set. | `SADD post:1:tags "redis" "spring" "java"` |
| `SREM key member [m2]` | Removes one or more members from a set. | `SREM post:1:tags "java"` |
| `SMEMBERS key` | Returns all members in the set. | `SMEMBERS post:1:tags` |
| `SISMEMBER key member` | Checks if a value is in the set (`1` = yes, `0` = no). | `SISMEMBER post:1:tags "redis"` |
| `SCARD key` | Returns the number of elements in the set. | `SCARD post:1:tags` |
| `SINTER k1 k2` | Returns the intersection (common elements) of multiple sets. | `SINTER post:1:tags post:2:tags` |

---

### Sorted Sets (ZSets)
Sorted Sets are like Sets, but every member is associated with a floating-point **score** used to keep the set sorted. Ideal for leaderboards, priority queues, and sliding-window rate limiters.

| Command | Description | Example |
| :--- | :--- | :--- |
| `ZADD key score member` | Adds or updates a member with a score. | `ZADD leaderboard 1500 "Alice" 2200 "Bob"` |
| `ZRANGE key start stop [REV] [WITHSCORES]` | Returns members in a rank range. Use `REV` for descending order (highest first). | `ZRANGE leaderboard 0 9 REV WITHSCORES` |
| `ZSCORE key member` | Returns the score of a specific member. | `ZSCORE leaderboard "Alice"` |
| `ZINCRBY key increment member` | Increments a member's score. | `ZINCRBY leaderboard 100 "Alice"` |
| `ZRANK key member` | Returns the 0-based rank (ascending). Use `ZREVRANK` for descending. | `ZREVRANK leaderboard "Bob"` |
| `ZREM key member` | Removes a member from the sorted set. | `ZREM leaderboard "Alice"` |

---

### Key Management & Expiration (TTL)

| Command | Description | Example |
| :--- | :--- | :--- |
| `EXISTS key` | Returns `1` if the key exists, `0` otherwise. | `EXISTS user:100` |
| `DEL key [k2]` | Synchronously deletes one or more keys. | `DEL user:100` |
| `UNLINK key [k2]` | Asynchronously deletes keys (non-blocking; preferred for large keys in production). | `UNLINK large:hash:key` |
| `EXPIRE key seconds` | Sets a Time-To-Live (TTL) on a key in seconds. | `EXPIRE session:abc 1800` |
| `TTL key` | Returns remaining TTL in seconds (`-1` = no expiry, `-2` = key does not exist). | `TTL session:abc` |
| `PERSIST key` | Removes the expiration from a key, making it permanent. | `PERSIST session:abc` |
| `SCAN cursor [MATCH pattern] [COUNT n]` | Safely iterates over keys without blocking Redis. **Never use `KEYS *` in production.** | `SCAN 0 MATCH user:* COUNT 100` |
| `TYPE key` | Returns the data type stored at the key. | `TYPE user:100` |

---

### Pub/Sub (Publish / Subscribe)
Lightweight, fire-and-forget messaging between services. Messages are not persisted—only active subscribers receive them.

| Command | Description | Example |
| :--- | :--- | :--- |
| `SUBSCRIBE channel [c2]` | Subscribes the client to one or more channels. | `SUBSCRIBE notifications:orders` |
| `PUBLISH channel message` | Sends a message to all clients subscribed to the channel. | `PUBLISH notifications:orders "Order #42 shipped"` |
| `PSUBSCRIBE pattern` | Subscribes to channels matching a glob pattern. | `PSUBSCRIBE notifications:*` |

---

### Transactions
Redis transactions execute a group of commands sequentially as a single isolated step.

```redis
MULTI
SET account:1:balance 900
SET account:2:balance 1100
EXEC
```
- `MULTI`: Marks the start of a transaction block.
- `EXEC`: Executes all queued commands atomically.
- `DISCARD`: Aborts the transaction and flushes queued commands.
- `WATCH key`: Optimistic locking—aborts `EXEC` if `key` was modified by another client before `EXEC`.

---

### Server & Diagnostics

| Command | Description | Example |
| :--- | :--- | :--- |
| `PING` | Tests connectivity (returns `PONG`). | `PING` |
| `INFO [section]` | Returns server metrics (memory, clients, stats, replication). | `INFO memory` |
| `DBSIZE` | Returns the number of keys in the currently selected database. | `DBSIZE` |
| `MONITOR` | Streams every command processed by Redis in real time (use cautiously in prod). | `MONITOR` |
| `FLUSHDB` | Deletes all keys in the **current** database. | `FLUSHDB` |
| `FLUSHALL` | Deletes all keys in **all** databases. | `FLUSHALL` |

---

## 2. Running Redis with Docker & Docker Compose

### Step 1: Create `docker-compose.yml`
This setup runs **Redis 7.4** with password authentication, AOF (Append-Only File) persistence, a health check, and **Redis Insight** (a visual GUI for inspecting keys and running commands).

```yaml
services:
  redis:
    image: redis:7.4-alpine
    container_name: local-redis
    restart: unless-stopped
    ports:
      - "6379:6379"
    command: >
      redis-server
      --requirepass mysecretpassword
      --appendonly yes
      --maxmemory 256mb
      --maxmemory-policy allkeys-lru
    volumes:
      - redis_data:/data
    healthcheck:
      test: ["CMD", "redis-cli", "-a", "mysecretpassword", "ping"]
      interval: 10s
      timeout: 5s
      retries: 5

  redis-insight:
    image: redis/redisinsight:latest
    container_name: local-redis-insight
    restart: unless-stopped
    ports:
      - "5540:5540"
    depends_on:
      redis:
        condition: service_healthy

volumes:
  redis_data:
```

> **Configuration Highlights:**
> - `--requirepass`: Enforces password authentication.
> - `--appendonly yes`: Enables AOF persistence so data survives container restarts.
> - `--maxmemory-policy allkeys-lru`: Evicts least-recently-used keys when memory reaches 256 MB (ideal for caching).

### Step 2: Start the Containers
```bash
docker compose up -d
```

### Step 3: Verify & Connect via `redis-cli`
```bash
# Check container status
docker compose ps

# Open an interactive Redis CLI session inside the container
docker exec -it local-redis redis-cli -a mysecretpassword

# Test the connection
127.0.0.1:6379> PING
PONG
```

### Step 4: Access Redis Insight (GUI)
1. Open `http://localhost:5540` in your browser.
2. Click **Add Redis Database**.
3. Use Host: `redis` (Docker service name), Port: `6379`, Password: `mysecretpassword`.

### Step 5: Stop & Clean Up
```bash
# Stop containers (preserves data volume)
docker compose down

# Stop containers AND delete persisted data volume
docker compose down -v
```

---

## 3. Spring Boot 4.0+ Integration (Step-by-Step)

> **What's New in Spring Boot 4.0+:**
> - Built on **Spring Framework 7**, **Java 17+**, and **Jackson 3** (`tools.jackson.*`).
> - Uses `GenericJacksonJsonRedisSerializer` (Jackson 3) instead of the legacy Jackson 2 serializer.
> - All Redis properties live under `spring.data.redis.*`.
> - Lettuce is the default Redis client.

### Step 1: Add Dependencies (`pom.xml`)

Add `spring-boot-starter-data-redis` for Redis operations, `spring-boot-starter-cache` for `@Cacheable` annotations, and `commons-pool2` if you enable Lettuce connection pooling.

```xml
<dependencies>
    <!-- Core Spring Data Redis (uses Lettuce by default) -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-redis</artifactId>
    </dependency>

    <!-- Required for @EnableCaching, @Cacheable, @CacheEvict -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-cache</artifactId>
    </dependency>

    <!-- Required ONLY if you configure spring.data.redis.lettuce.pool.* -->
    <dependency>
        <groupId>org.apache.commons</groupId>
        <artifactId>commons-pool2</artifactId>
    </dependency>

    <!-- Optional: Auto-starts docker-compose.yml during local development -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-docker-compose</artifactId>
        <scope>runtime</scope>
        <optional>true</optional>
    </dependency>
</dependencies>
```

---

### Step 2: Configure `application.yml`

Configure connection details, timeouts, Lettuce pooling, and cache defaults.

```yaml
spring:
  application:
    name: redis-demo-service

  data:
    redis:
      host: ${REDIS_HOST:localhost}
      port: ${REDIS_PORT:6379}
      password: ${REDIS_PASSWORD:mysecretpassword}
      database: 0
      timeout: 2000ms          # Command timeout
      connect-timeout: 2000ms  # Socket connection timeout
      client-type: lettuce     # Default in Spring Boot 4
      lettuce:
        shutdown-timeout: 100ms
        pool:
          enabled: true
          max-active: 16       # Max concurrent connections
          max-idle: 8
          min-idle: 2
          max-wait: 1000ms     # Max time to wait for a connection from the pool

  cache:
    type: redis
    redis:
      time-to-live: 10m        # Default TTL for cached entries
      cache-null-values: false # Avoid caching null results
      use-key-prefix: true
      key-prefix: "demo-app::"
```

---

### Step 3: Enable Caching on the Main Application Class

Without `@EnableCaching`, annotations like `@Cacheable` will silently do nothing.

```java
package com.example.redisdemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class RedisDemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(RedisDemoApplication.class, args);
    }
}
```

---

### Step 4: Configure `RedisTemplate` & `RedisCacheManager` (JSON Serialization)

By default, Spring Boot's `RedisTemplate` uses JDK binary serialization, which is unreadable in `redis-cli` and tightly coupled to Java classes. Always configure **String keys** and **JSON values** (using Jackson 3 in Spring Boot 4.0+).

```java
package com.example.redisdemo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.Map;

@Configuration
public class RedisConfig {

    @Bean
    public RedisTemplate<String, Object> redisTemplate(
            RedisConnectionFactory connectionFactory,
            ObjectMapper objectMapper) {

        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);

        StringRedisSerializer stringSerializer = new StringRedisSerializer();
        GenericJacksonJsonRedisSerializer jsonSerializer =
                new GenericJacksonJsonRedisSerializer(objectMapper);

        // Keys as plain UTF-8 Strings
        template.setKeySerializer(stringSerializer);
        template.setHashKeySerializer(stringSerializer);

        // Values as JSON
        template.setValueSerializer(jsonSerializer);
        template.setHashValueSerializer(jsonSerializer);

        template.afterPropertiesSet();
        return template;
    }

    @Bean
    public RedisCacheManager cacheManager(
            RedisConnectionFactory connectionFactory,
            ObjectMapper objectMapper) {

        GenericJacksonJsonRedisSerializer jsonSerializer =
                new GenericJacksonJsonRedisSerializer(objectMapper);

        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(10))
                .disableCachingNullValues()
                .serializeKeysWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(jsonSerializer));

        // Optional: Per-cache custom TTLs
        Map<String, RedisCacheConfiguration> cacheConfigs = Map.of(
                "users", defaultConfig.entryTtl(Duration.ofMinutes(30)),
                "otp", defaultConfig.entryTtl(Duration.ofMinutes(5))
        );

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(cacheConfigs)
                .build();
    }
}
```

---

### Step 5: Using Redis in Your Services

#### Option A: Declarative Caching (`@Cacheable`, `@CachePut`, `@CacheEvict`)
Best for standard read-through caching.

```java
package com.example.redisdemo.service;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Cacheable(value = "users", key = "#userId")
    public UserDto getUserById(String userId) {
        // Executed only on cache miss (e.g., fetch from DB)
        return new UserDto(userId, "Alice");
    }

    @CachePut(value = "users", key = "#user.id()")
    public UserDto updateUser(UserDto user) {
        // Updates DB and refreshes the cache
        return user;
    }

    @CacheEvict(value = "users", key = "#userId")
    public void deleteUser(String userId) {
        // Deletes from DB and removes from cache
    }

    public record UserDto(String id, String name) {}
}
```

#### Option B: Direct Operations (`RedisTemplate` / `StringRedisTemplate`)
Best for custom data structures (Sorted Sets, Counters, Rate Limiting, TTL control).

```java
package com.example.redisdemo.service;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class SessionService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final StringRedisTemplate stringRedisTemplate;

    public SessionService(RedisTemplate<String, Object> redisTemplate,
                          StringRedisTemplate stringRedisTemplate) {
        this.redisTemplate = redisTemplate;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    public void saveSession(String sessionId, Object payload) {
        redisTemplate.opsForValue().set("session:" + sessionId, payload, Duration.ofMinutes(30));
    }

    public Long incrementLoginAttempts(String username) {
        String key = "login:attempts:" + username;
        Long count = stringRedisTemplate.opsForValue().increment(key);
        if (count != null && count == 1L) {
            stringRedisTemplate.expire(key, Duration.ofMinutes(15));
        }
        return count;
    }
}
```

---

### Production Best Practices Checklist
- **Always set a TTL:** Never store keys without an expiration unless they are strictly bounded.
- **Avoid `KEYS *`:** Always use `SCAN` in production to prevent blocking the single-threaded Redis event loop.
- **Cache DTOs, not JPA Entities:** Avoid lazy-loading exceptions and circular JSON references by caching clean Java `record`s or DTOs.
- **Use Key Naming Conventions:** Separate namespaces with colons, e.g., `service:entity:id` (`orders:user:100`).
- **Configure Timeouts:** Always set `spring.data.redis.timeout` so a slow Redis instance cannot hang your application threads.