Membership Program
Java 17, no external deps. Plain service layer (no Spring) - MembershipApi is a facade whose methods map 1:1 to REST endpoints, so wrapping in @RestController later is mechanical.
Run
mvn compile exec:java
or without maven:
find src/main/java -name "*.java" > sources.txt
javac -d target/classes @sources.txt
java -cp target/classes com.firstclub.membership.demo.Main
Main scripts through subscribe -> auto tier-upgrade from orders -> checkout benefits at each tier -> downgrade -> cancel -> cohort-based tier -> expiry -> error cases -> 50-thread concurrency check on one user.
Layout

model - Plan, Tier, Membership, enums
benefit - Benefit strategy + 4 perks + factory
criteria - tier eligibility rules, composable via And/Or
catalog - Plan/Tier registries
repository - append-only membership store, activity store
concurrency - per-user lock registry
service - MembershipService, TierEvaluationService, OrderActivityService, BenefitApplicationService
event - membership lifecycle events, observer-style publisher
api - facade + DTOs
config - AppBootstrap, wires everything, holds default plan/tier config
demo - Main

