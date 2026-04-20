# Graph Report - G:\smart-parking-system  (2026-04-20)

## Corpus Check
- 70 files · ~56,218 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 357 nodes · 479 edges · 53 communities detected
- Extraction: 83% EXTRACTED · 17% INFERRED · 0% AMBIGUOUS · INFERRED: 82 edges (avg confidence: 0.8)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- [[_COMMUNITY_Community 0|Community 0]]
- [[_COMMUNITY_Community 1|Community 1]]
- [[_COMMUNITY_Community 2|Community 2]]
- [[_COMMUNITY_Community 3|Community 3]]
- [[_COMMUNITY_Community 4|Community 4]]
- [[_COMMUNITY_Community 5|Community 5]]
- [[_COMMUNITY_Community 6|Community 6]]
- [[_COMMUNITY_Community 7|Community 7]]
- [[_COMMUNITY_Community 8|Community 8]]
- [[_COMMUNITY_Community 9|Community 9]]
- [[_COMMUNITY_Community 10|Community 10]]
- [[_COMMUNITY_Community 11|Community 11]]
- [[_COMMUNITY_Community 12|Community 12]]
- [[_COMMUNITY_Community 13|Community 13]]
- [[_COMMUNITY_Community 14|Community 14]]
- [[_COMMUNITY_Community 15|Community 15]]
- [[_COMMUNITY_Community 16|Community 16]]
- [[_COMMUNITY_Community 17|Community 17]]
- [[_COMMUNITY_Community 18|Community 18]]
- [[_COMMUNITY_Community 19|Community 19]]
- [[_COMMUNITY_Community 20|Community 20]]
- [[_COMMUNITY_Community 21|Community 21]]
- [[_COMMUNITY_Community 22|Community 22]]
- [[_COMMUNITY_Community 23|Community 23]]
- [[_COMMUNITY_Community 24|Community 24]]
- [[_COMMUNITY_Community 25|Community 25]]
- [[_COMMUNITY_Community 26|Community 26]]
- [[_COMMUNITY_Community 27|Community 27]]
- [[_COMMUNITY_Community 28|Community 28]]
- [[_COMMUNITY_Community 29|Community 29]]
- [[_COMMUNITY_Community 30|Community 30]]
- [[_COMMUNITY_Community 31|Community 31]]
- [[_COMMUNITY_Community 32|Community 32]]
- [[_COMMUNITY_Community 33|Community 33]]
- [[_COMMUNITY_Community 34|Community 34]]
- [[_COMMUNITY_Community 35|Community 35]]
- [[_COMMUNITY_Community 36|Community 36]]
- [[_COMMUNITY_Community 37|Community 37]]
- [[_COMMUNITY_Community 38|Community 38]]
- [[_COMMUNITY_Community 39|Community 39]]
- [[_COMMUNITY_Community 40|Community 40]]
- [[_COMMUNITY_Community 41|Community 41]]
- [[_COMMUNITY_Community 42|Community 42]]
- [[_COMMUNITY_Community 43|Community 43]]
- [[_COMMUNITY_Community 44|Community 44]]
- [[_COMMUNITY_Community 45|Community 45]]
- [[_COMMUNITY_Community 46|Community 46]]
- [[_COMMUNITY_Community 47|Community 47]]
- [[_COMMUNITY_Community 48|Community 48]]
- [[_COMMUNITY_Community 49|Community 49]]
- [[_COMMUNITY_Community 50|Community 50]]
- [[_COMMUNITY_Community 51|Community 51]]
- [[_COMMUNITY_Community 52|Community 52]]

## God Nodes (most connected - your core abstractions)
1. `AdminService` - 15 edges
2. `ParkingService` - 14 edges
3. `api()` - 14 edges
4. `PricingService` - 12 edges
5. `AdminController` - 11 edges
6. `JwtService` - 10 edges
7. `TicketRepository` - 9 edges
8. `loadDashboard()` - 9 edges
9. `User` - 8 edges
10. `ReservationService` - 8 edges

## Surprising Connections (you probably didn't know these)
- None detected - all connections are within the same source files.

## Communities

### Community 0 - "Community 0"
Cohesion: 0.13
Nodes (30): addAdminSpot(), api(), authHeaders(), emptyCard(), findCardValue(), formatDateTime(), formatDurationFromTicket(), initAdmin() (+22 more)

### Community 1 - "Community 1"
Cohesion: 0.1
Nodes (5): ReservationRepository, ReservationService, ReservationServiceTest, TicketMapper, User

### Community 2 - "Community 2"
Cohesion: 0.11
Nodes (18): fetchStats(), formatDuration(), formatHour(), getHourlyOccupancyLabels(), getHourlyOccupancyValues(), getRevenueLabels(), getRevenueValues(), getVehicleBreakdownLabels() (+10 more)

### Community 3 - "Community 3"
Cohesion: 0.13
Nodes (5): AuthenticationService, AuthenticationServiceTest, CustomUserDetailsService, DataInitializer, UserRepository

### Community 4 - "Community 4"
Cohesion: 0.16
Nodes (3): PricingConfigRepository, PricingService, PricingServiceTest

### Community 5 - "Community 5"
Cohesion: 0.13
Nodes (2): AdminService, AuditLogRepository

### Community 6 - "Community 6"
Cohesion: 0.18
Nodes (4): ParkingServiceTest, SpotAllocationStrategy, Vehicle, VehicleRepository

### Community 7 - "Community 7"
Cohesion: 0.14
Nodes (2): ConcurrentSpotAllocationIntegrationTest, TicketRepository

### Community 8 - "Community 8"
Cohesion: 0.23
Nodes (1): ParkingService

### Community 9 - "Community 9"
Cohesion: 0.24
Nodes (2): JwtAuthenticationFilter, JwtService

### Community 10 - "Community 10"
Cohesion: 0.17
Nodes (1): AdminController

### Community 11 - "Community 11"
Cohesion: 0.22
Nodes (2): ErrorResponse, GlobalExceptionHandler

### Community 12 - "Community 12"
Cohesion: 0.25
Nodes (2): NearestAvailableStrategy, ParkingSpotRepository

### Community 13 - "Community 13"
Cohesion: 0.25
Nodes (1): ParkingController

### Community 14 - "Community 14"
Cohesion: 0.29
Nodes (6): ActivityFeedDTO, DailyRevenueDTO, DashboardStatsDTO, HourlyOccupancyDTO, PeakUsageHourDTO, VehicleTypeBreakdownDTO

### Community 15 - "Community 15"
Cohesion: 0.47
Nodes (1): SecurityConfig

### Community 16 - "Community 16"
Cohesion: 0.33
Nodes (1): ReservationController

### Community 17 - "Community 17"
Cohesion: 0.5
Nodes (1): AuthController

### Community 18 - "Community 18"
Cohesion: 0.5
Nodes (1): PricingConfigController

### Community 19 - "Community 19"
Cohesion: 0.5
Nodes (1): RateLimitInterceptor

### Community 20 - "Community 20"
Cohesion: 0.67
Nodes (1): ParkingApplication

### Community 21 - "Community 21"
Cohesion: 0.67
Nodes (1): WebConfig

### Community 22 - "Community 22"
Cohesion: 0.67
Nodes (1): AuditEventListener

### Community 23 - "Community 23"
Cohesion: 0.67
Nodes (1): ParkingEvent

### Community 24 - "Community 24"
Cohesion: 0.67
Nodes (1): BadRequestException

### Community 25 - "Community 25"
Cohesion: 0.67
Nodes (1): ParkingLotFullException

### Community 26 - "Community 26"
Cohesion: 0.67
Nodes (1): ResourceNotFoundException

### Community 27 - "Community 27"
Cohesion: 0.67
Nodes (1): DashboardMapper

### Community 28 - "Community 28"
Cohesion: 1.0
Nodes (1): AdminParkingSpotDTO

### Community 29 - "Community 29"
Cohesion: 1.0
Nodes (1): AdminParkingSpotRequest

### Community 30 - "Community 30"
Cohesion: 1.0
Nodes (1): AdminParkingSpotStatusRequest

### Community 31 - "Community 31"
Cohesion: 1.0
Nodes (1): AdminUserDTO

### Community 32 - "Community 32"
Cohesion: 1.0
Nodes (1): AdminUserRoleRequest

### Community 33 - "Community 33"
Cohesion: 1.0
Nodes (1): AuditLogDTO

### Community 34 - "Community 34"
Cohesion: 1.0
Nodes (1): AuthRequest

### Community 35 - "Community 35"
Cohesion: 1.0
Nodes (1): AuthResponse

### Community 36 - "Community 36"
Cohesion: 1.0
Nodes (1): ParkingRequest

### Community 37 - "Community 37"
Cohesion: 1.0
Nodes (1): PricingBreakdownDTO

### Community 38 - "Community 38"
Cohesion: 1.0
Nodes (1): PricingConfigDTO

### Community 39 - "Community 39"
Cohesion: 1.0
Nodes (1): ReservationRequest

### Community 40 - "Community 40"
Cohesion: 1.0
Nodes (1): ReservationResponseDTO

### Community 41 - "Community 41"
Cohesion: 1.0
Nodes (1): SignupRequest

### Community 42 - "Community 42"
Cohesion: 1.0
Nodes (1): TicketResponseDTO

### Community 43 - "Community 43"
Cohesion: 1.0
Nodes (1): AuditLog

### Community 44 - "Community 44"
Cohesion: 1.0
Nodes (1): BaseEntity

### Community 45 - "Community 45"
Cohesion: 1.0
Nodes (1): ParkingSpot

### Community 46 - "Community 46"
Cohesion: 1.0
Nodes (1): PricingConfig

### Community 47 - "Community 47"
Cohesion: 1.0
Nodes (1): Reservation

### Community 48 - "Community 48"
Cohesion: 1.0
Nodes (1): Ticket

### Community 49 - "Community 49"
Cohesion: 1.0
Nodes (0): 

### Community 50 - "Community 50"
Cohesion: 1.0
Nodes (0): 

### Community 51 - "Community 51"
Cohesion: 1.0
Nodes (0): 

### Community 52 - "Community 52"
Cohesion: 1.0
Nodes (0): 

## Knowledge Gaps
- **28 isolated node(s):** `AdminParkingSpotDTO`, `AdminParkingSpotRequest`, `AdminParkingSpotStatusRequest`, `AdminUserDTO`, `AdminUserRoleRequest` (+23 more)
  These have ≤1 connection - possible missing edges or undocumented components.
- **Thin community `Community 28`** (2 nodes): `AdminParkingSpotDTO`, `AdminParkingSpotDTO.java`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Community 29`** (2 nodes): `AdminParkingSpotRequest`, `AdminParkingSpotRequest.java`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Community 30`** (2 nodes): `AdminParkingSpotStatusRequest`, `AdminParkingSpotStatusRequest.java`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Community 31`** (2 nodes): `AdminUserDTO`, `AdminUserDTO.java`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Community 32`** (2 nodes): `AdminUserRoleRequest`, `AdminUserRoleRequest.java`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Community 33`** (2 nodes): `AuditLogDTO`, `AuditLogDTO.java`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Community 34`** (2 nodes): `AuthRequest`, `AuthRequest.java`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Community 35`** (2 nodes): `AuthResponse`, `AuthResponse.java`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Community 36`** (2 nodes): `ParkingRequest.java`, `ParkingRequest`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Community 37`** (2 nodes): `PricingBreakdownDTO.java`, `PricingBreakdownDTO`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Community 38`** (2 nodes): `PricingConfigDTO.java`, `PricingConfigDTO`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Community 39`** (2 nodes): `ReservationRequest.java`, `ReservationRequest`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Community 40`** (2 nodes): `ReservationResponseDTO.java`, `ReservationResponseDTO`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Community 41`** (2 nodes): `SignupRequest.java`, `SignupRequest`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Community 42`** (2 nodes): `TicketResponseDTO.java`, `TicketResponseDTO`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Community 43`** (2 nodes): `AuditLog`, `AuditLog.java`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Community 44`** (2 nodes): `BaseEntity`, `BaseEntity.java`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Community 45`** (2 nodes): `ParkingSpot.java`, `ParkingSpot`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Community 46`** (2 nodes): `PricingConfig.java`, `PricingConfig`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Community 47`** (2 nodes): `Reservation.java`, `Reservation`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Community 48`** (2 nodes): `Ticket.java`, `Ticket`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Community 49`** (1 nodes): `ReservationStatus.java`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Community 50`** (1 nodes): `Role.java`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Community 51`** (1 nodes): `SpotStatus.java`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Community 52`** (1 nodes): `VehicleType.java`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AdminService` connect `Community 5` to `Community 1`, `Community 7`?**
  _High betweenness centrality (0.027) - this node is a cross-community bridge._
- **Why does `User` connect `Community 1` to `Community 9`, `Community 5`?**
  _High betweenness centrality (0.023) - this node is a cross-community bridge._
- **Why does `ParkingService` connect `Community 8` to `Community 1`, `Community 4`, `Community 6`?**
  _High betweenness centrality (0.019) - this node is a cross-community bridge._
- **What connects `AdminParkingSpotDTO`, `AdminParkingSpotRequest`, `AdminParkingSpotStatusRequest` to the rest of the system?**
  _28 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Community 0` be split into smaller, more focused modules?**
  _Cohesion score 0.13 - nodes in this community are weakly interconnected._
- **Should `Community 1` be split into smaller, more focused modules?**
  _Cohesion score 0.1 - nodes in this community are weakly interconnected._
- **Should `Community 2` be split into smaller, more focused modules?**
  _Cohesion score 0.11 - nodes in this community are weakly interconnected._