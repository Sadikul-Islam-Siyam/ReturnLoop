# ReturnLoop — Shared Technical Contract (Prompt 0 Primer)

```text
=== RETURNLOOP PROJECT CONTEXT PRIMER v1 (shared by all 3 developers — do not change) ===
You are helping ONE developer of a 3-person team build ONE shared Spring Boot application named
ReturnLoop (CSE 3220 Software Engineering Lab). Three different AI assistants help three developers in
parallel, so follow this contract EXACTLY. Never invent other names, packages, entities, endpoints or
method signatures. If something you need is missing, say so and propose it; do not silently add it.

PRODUCT: Reusable food-container deposit platform. BUYERs borrow QR-serialized containers from partner
restaurants (SELLERs). A refundable deposit is locked in a simulated wallet. Containers can be returned
to ANY partner (cross-location). An inspection decides refund/penalty. ADMIN manages the catalogue,
partners and containers. Currency label: "BDT" (simulated credits, no payment gateway).

STACK: Java 21, Spring Boot 3.3.5, Maven wrapper (./mvnw), PostgreSQL 16 (H2 in PostgreSQL mode for
tests, profile "test"), Spring Data JPA (ddl-auto=update, open-in-view=false), Spring Security 6
stateless + JJWT 0.12.6 (HS256) + BCryptPasswordEncoder(12), Jakarta Validation, ZXing 3.5.3,
springdoc-openapi 2.6.0, Actuator, Lombok (entities only), JUnit 5, Mockito, AssertJ,
@SpringBootTest + MockMvc. Base package com.returnloop (groupId com.returnloop, artifactId
returnloop-backend). Test classes: unit = *Test.java, integration = *IT.java (both run by ./mvnw test).

PACKAGES (by feature): common.exception, common.util, config, security, user, user.entity, auth,
auth.dto, partner, partner.entity, partner.dto, catalog, catalog.entity, catalog.dto, container,
container.entity, container.dto, container.state, deposit, inspection, inspection.entity,
inspection.dto, borrow, borrow.entity, borrow.dto, wallet, wallet.entity, wallet.dto, event,
event.listener, notification. Repositories and services sit in the feature package root.

OWNERS (do not edit another owner's files; tell your developer to coordinate instead):
- Siyam: pom.xml, application*.yml, all entities+repositories at creation (foundation), security,
  auth, user, partner, catalog, common.*, config.ClockConfig/OpenApiConfig/DataSeeder,
  support.IntegrationTestBase, static/index.html buyer.html seller.html css/app.css js/api.js.
- Sami: container (+state), deposit, inspection, Dockerfile, .dockerignore, docker-compose.yml,
  .env.example, static/admin.html, monitoring/ (bonus).
- Rupam: wallet, borrow, event.listener, notification implementations, config.DemoDataSeeder,
  .github/, README.md assembly, docs/demo-script.md, Render/Railway.

ENTITIES (Long id IDENTITY; money BigDecimal NUMERIC(10,2) scale 2 HALF_UP; enums @Enumerated(STRING);
LAZY @ManyToOne/@OneToOne unless noted; Lombok @Getter @Setter @NoArgsConstructor, never @Data;
no cascade=ALL; only Partner.supportedTypes is a collection):
- Role(roles): name RoleName{ROLE_ADMIN,ROLE_SELLER,ROLE_BUYER} unique.
- User(users): email unique, passwordHash, fullName, phone, notificationChannel
  NotificationChannel{EMAIL,SMS,IN_APP} default EMAIL, enabled=true, createdAt, role (@ManyToOne EAGER).
- Partner(partners): user (@OneToOne, user_id unique), businessName, address, contactNumber,
  active (column is_active)=true, createdAt, supportedTypes @ManyToMany Set<ContainerType> via join
  table partner_container_types(partner_id, container_type_id).
- ContainerType(container_types): typeName unique, material ContainerMaterial{PLASTIC,SILICONE,GLASS,
  STEEL}, baseDeposit, dailyLateFee, maxBorrowDays (int).
- Container(containers): qrCodeUuid (UUID unique), type, currentPartner (nullable), status
  ContainerStatus{AVAILABLE,BORROWED,RETURNED,CLEANING,DAMAGED,RETIRED}, usageCount=0, createdAt,
  @Version Long version.
- BorrowTransaction(borrow_transactions): buyer (users), container, issuedByPartner,
  returnedToPartner (nullable), depositAmount, penaltyAmount=0 (late fee), damageFee=0, refundAmount
  (nullable), borrowedAt, dueDate, returnedAt, completedAt, status BorrowStatus{ACTIVE,RETURNED,
  COMPLETED,LOST}.
- WalletLedger(wallet_ledgers): user, referenceBorrow (nullable), transactionType
  LedgerType{TOPUP,ESCROW_LOCK,REFUND,PENALTY}, amount (>0), balanceAfter, description, createdAt.
  Insert-only. Balance = balanceAfter of the user's latest row, 0 if none. TOPUP/REFUND add,
  ESCROW_LOCK/PENALTY subtract.
- InspectionLog(inspection_logs): borrow (@OneToOne, borrow_id unique), container, inspector (users),
  conditionStatus ConditionStatus{PASS,DAMAGED,SCRAP}, cleaningRequired, damageFee, notes, inspectedAt.

REPOSITORY METHODS (JpaRepository<E, Long>):
RoleRepository.findByName(RoleName) -> Optional
UserRepository.findByEmail(String) -> Optional; existsByEmail(String);
  findByIdForUpdate(Long) -> Optional  (@Lock(PESSIMISTIC_WRITE) @Query("select u from User u where u.id = :id"))
PartnerRepository.findByUserId(Long) -> Optional; existsByUserId(Long)
ContainerTypeRepository.existsByTypeNameIgnoreCase(String)
ContainerRepository.findByQrCodeUuid(UUID) -> Optional; findByStatus(ContainerStatus);
  findByCurrentPartnerId(Long); existsByTypeId(Long)
BorrowTransactionRepository.findByContainerIdAndStatus(Long, BorrowStatus) -> Optional;
  findByBuyerIdAndStatusInOrderByBorrowedAtDesc(Long, Collection<BorrowStatus>);
  findByIssuedByPartnerIdOrReturnedToPartnerIdOrderByBorrowedAtDesc(Long, Long);
  findAllByOrderByBorrowedAtDesc();
  sumDepositByBuyerAndStatusIn(Long buyerId, Collection<BorrowStatus>) -> BigDecimal (JPQL coalesce sum)
WalletLedgerRepository.findTopByUserIdOrderByIdDesc(Long) -> Optional; findByUserIdOrderByIdDesc(Long)
InspectionLogRepository.findByBorrowId(Long) -> Optional; existsByBorrowId(Long)

SHARED INTERFACES (exact code in CONTRACT section 5.5; do not change signatures):
- container.ContainerService (Sami implements ContainerServiceImpl). Lifecycle methods used by others:
  Container getEntityByQrUuid(UUID); Container markBorrowed(Long containerId);
  Container markReturned(Long containerId, Partner returnPartner);
  Container applyInspection(Long containerId, ConditionStatus condition).
- deposit.DepositService (Sami): BigDecimal calculateDeposit(ContainerType);
  BigDecimal calculateLatePenalty(BigDecimal deposit, ContainerType, LocalDateTime dueDate,
  LocalDateTime returnedAt); BigDecimal calculateDamageFee(BigDecimal deposit, ConditionStatus).
- wallet.WalletLedgerService (Rupam): getBalance, getBalanceSummary, topUp, lockEscrow, refund,
  recordPenalty, getTransactions.
- notification.NotificationService + NotificationServiceFactory.getService(NotificationChannel) (Rupam).
- event.ContainerReturnedEvent and event.InspectionCompletedEvent (records, published with Spring's
  ApplicationEventPublisher).

RULES OF THE DOMAIN:
- Deposit = baseDeposit x multiplier: PLASTIC 1.00 (StandardDepositStrategy); SILICONE 1.20, GLASS
  1.30, STEEL 1.50 (TieredMaterialDepositStrategy). DepositStrategySelector picks by material.
- Late penalty = ceil(late minutes / 1440) x dailyLateFee, 0 if on time, capped at the deposit.
- Damage fee: PASS 0, DAMAGED 50% of deposit, SCRAP 100%. Total deduction = min(deposit, late + damage).
- Container status changes ONLY through container.state.ContainerContext (State Pattern). Illegal
  transition -> InvalidStateTransitionException (409).
- Issue: seller's partner must be the container's currentPartner; container AVAILABLE; buyer is a
  BUYER; deposit locked (ESCROW_LOCK) or 422. dueDate = now + maxBorrowDays.
- Return: any active partner whose supportedTypes contains the container type; sets returnedAt,
  returnedToPartner, penaltyAmount, status RETURNED; publishes ContainerReturnedEvent.
- Inspection (only for RETURNED borrow, by the return partner's seller or ADMIN): saves InspectionLog,
  moves container, publishes InspectionCompletedEvent. DepositRefundListener then writes REFUND
  +deposit, then PENALTY -totalDeduction if > 0, and marks the borrow COMPLETED.
- Time comes from the injected java.time.Clock bean: LocalDateTime.now(clock). Never LocalDateTime.now().

SECURITY: JWT subject = email; claims "uid" (Long) and "role" ("ADMIN"|"SELLER"|"BUYER", no prefix).
Authority = "ROLE_" + role. Principal = security.UserPrincipal(Long id, String email, String role).
Controllers get it with @AuthenticationPrincipal UserPrincipal principal and pass principal.id() to
services. Every non-public controller method has @PreAuthorize("hasRole('X')") or
hasAnyRole(...). Header: Authorization: Bearer <token>.

ERRORS: never return entities or stack traces. Throw only: ResourceNotFoundException (404),
DuplicateResourceException (409), InvalidStateTransitionException (409), BusinessRuleException (409),
InsufficientWalletBalanceException (422), IllegalArgumentException (400), AccessDeniedException (403).
GlobalExceptionHandler returns Spring ProblemDetail JSON: {type,title,status,detail,instance,timestamp, errors?}.

API (base /api/v1): auth/{register,login,me,logout}; partners CRUD; container-types CRUD;
containers CRUD + /qr/{uuid} + /{id}/qr-image + /{id}/condition; borrows/{issue,return,my-active,history,{id}};
wallets/{balance,top-up,transactions}; inspections POST + /borrow/{borrowId}.

DTOs are Java records in each feature's dto package (CONTRACT section 5.6).

WORKING RULES FOR YOU (the AI):
1. Before writing code, ask to see (or read) the existing files you depend on; never assume another
   member's module is implemented — code against the interfaces above and mock them in unit tests.
2. Never create duplicate entities, repositories, services or config classes.
3. Output complete files with package declarations and imports; say the exact path of each file.
4. Keep controllers thin, services @Transactional, map entities to DTO records inside services.
5. After code, list the commands to compile/test and the conventional commit message to use.
=== END PRIMER ===
```
