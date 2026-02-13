# Concurrency Handling in Smart Parking System

## Current Implementation

### Transaction Management

All critical operations use `@Transactional` to ensure atomicity:

```java
@Transactional
public TicketResponseDTO parkVehicle(ParkingRequest request, String username) {
    // All operations are atomic
    // If any step fails, entire transaction rolls back
}
```

### How It Works

1. **Spot Allocation**: Finds available spot using repository query
2. **Spot Update**: Marks spot as OCCUPIED
3. **Ticket Creation**: Creates parking ticket
4. **Event Publishing**: Publishes audit event (async, non-blocking)

If any step fails, the entire transaction rolls back, ensuring data consistency.

## Race Condition Scenario

### Problem

If two users try to park simultaneously:
1. User A checks spot availability → finds spot A-01 available
2. User B checks spot availability → finds spot A-01 available (same time)
3. User A allocates spot A-01
4. User B allocates spot A-01 → **CONFLICT!**

### Current Protection

- **Database Constraints**: Unique constraint on `spotNumber` prevents duplicate spots
- **Transaction Isolation**: `@Transactional` with default isolation level (READ_COMMITTED)
- **Optimistic Approach**: First commit wins, second fails with constraint violation

## Production Solutions

### Option 1: Pessimistic Locking (Recommended for High Concurrency)

```java
@Query("SELECT p FROM ParkingSpot p WHERE p.status = :status AND p.type = :type ORDER BY p.spotNumber ASC")
@Lock(LockModeType.PESSIMISTIC_WRITE)
Optional<ParkingSpot> findFirstAvailableSpot(@Param("status") SpotStatus status, @Param("type") VehicleType type);
```

**How it works:**
- Database locks the row during transaction
- Other transactions wait until lock is released
- Prevents race conditions at database level

**Trade-offs:**
- ✅ Prevents race conditions
- ✅ Simple to implement
- ❌ Can cause deadlocks if not careful
- ❌ May reduce throughput under high load

### Option 2: Optimistic Locking

Add `@Version` to entity:

```java
@Entity
public class ParkingSpot extends BaseEntity {
    @Version
    private Long version; // Auto-incremented on update
    
    // ... other fields
}
```

**How it works:**
- Each update increments version
- If version changed, `OptimisticLockException` is thrown
- Retry logic handles conflicts

**Trade-offs:**
- ✅ Better performance (no locking)
- ✅ Handles conflicts gracefully
- ❌ Requires retry logic
- ❌ More complex implementation

### Option 3: Redis Distributed Locks (For Microservices)

```java
@Service
public class ParkingService {
    
    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    
    @Transactional
    public TicketResponseDTO parkVehicle(ParkingRequest request, String username) {
        String lockKey = "parking:allocate:" + request.getVehicleType();
        
        // Try to acquire lock (expires in 10 seconds)
        Boolean acquired = redisTemplate.opsForValue()
            .setIfAbsent(lockKey, "locked", Duration.ofSeconds(10));
        
        if (!acquired) {
            throw new BadRequestException("Parking operation in progress, please retry");
        }
        
        try {
            // Perform parking operation
            // ...
        } finally {
            // Release lock
            redisTemplate.delete(lockKey);
        }
    }
}
```

**How it works:**
- Distributed lock across multiple instances
- Only one instance can allocate spots at a time
- Lock expires automatically to prevent deadlocks

**Trade-offs:**
- ✅ Works across multiple servers
- ✅ Prevents race conditions in distributed systems
- ❌ Requires Redis infrastructure
- ❌ More complex setup

## Recommended Approach

### For Current Project (Single Instance)

**Use Pessimistic Locking:**
- Simple to implement
- Guarantees no race conditions
- Sufficient for internship-level project

### For Production (Multiple Instances)

**Use Redis Distributed Locks:**
- Required for horizontal scaling
- Industry standard approach
- Handles high concurrency

## Implementation Example

### Enhanced Repository with Pessimistic Locking

```java
public interface ParkingSpotRepository extends JpaRepository<ParkingSpot, Long> {
    
    @Query("SELECT p FROM ParkingSpot p " +
           "WHERE p.status = :status AND p.type = :type " +
           "ORDER BY p.spotNumber ASC")
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<ParkingSpot> findFirstAvailableSpot(
        @Param("status") SpotStatus status, 
        @Param("type") VehicleType type
    );
}
```

### Enhanced Service with Retry Logic

```java
@Service
public class ParkingService {
    
    @Retryable(value = {OptimisticLockException.class}, maxAttempts = 3)
    @Transactional
    public TicketResponseDTO parkVehicle(ParkingRequest request, String username) {
        // Implementation with optimistic locking
    }
}
```

## Testing Concurrency

### Load Testing

Use tools like:
- **JMeter**: Simulate 100 concurrent parking requests
- **Apache Bench**: `ab -n 1000 -c 100 http://localhost:9090/park/entry`
- **Gatling**: More advanced load testing

### Expected Behavior

- **Without Locking**: Some requests may fail with constraint violations
- **With Pessimistic Locking**: All requests succeed, but may be slower
- **With Optimistic Locking**: Most succeed, some retry automatically

## Interview Answers

**Q: How do you handle concurrent parking requests?**

**Answer:**
"Currently, I use `@Transactional` which ensures atomicity. In production, I would add pessimistic locking at the repository level using `@Lock(LockModeType.PESSIMISTIC_WRITE)` to prevent race conditions. For distributed systems, I would use Redis distributed locks to coordinate across multiple instances."

**Q: What happens if two users park at the same time?**

**Answer:**
"With the current implementation, the database unique constraint on `spotNumber` prevents double allocation. The first transaction commits successfully, and the second fails with a constraint violation. In production, I would use pessimistic locking to serialize the allocation process, ensuring only one user can allocate a spot at a time."

**Q: How would you scale this for 1000 concurrent users?**

**Answer:**
"I would:
1. Add database connection pooling (HikariCP)
2. Use pessimistic locking for spot allocation
3. Add Redis caching for dashboard stats
4. Consider read replicas for dashboard queries
5. Implement rate limiting per user
6. Use async processing for audit logs (already implemented)"

## Summary

- **Current**: Transaction-based atomicity (sufficient for demo)
- **Production**: Pessimistic locking or Redis distributed locks
- **Key Point**: Understand the trade-offs and be able to explain your choice

