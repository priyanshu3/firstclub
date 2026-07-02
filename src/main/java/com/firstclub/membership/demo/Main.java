package com.firstclub.membership.demo;

import com.firstclub.membership.api.ApiResponse;
import com.firstclub.membership.api.MembershipApi;
import com.firstclub.membership.api.dto.CheckoutResultDto;
import com.firstclub.membership.api.dto.MembershipDto;
import com.firstclub.membership.api.dto.PlanDto;
import com.firstclub.membership.api.dto.TierDto;
import com.firstclub.membership.config.AppBootstrap;
import com.firstclub.membership.model.PlanType;
import com.firstclub.membership.model.TierLevel;
import com.firstclub.membership.util.MutableClock;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public final class Main {

    public static void main(String[] args) throws InterruptedException {
        MutableClock clock = MutableClock.startingNow();
        MembershipApi api = AppBootstrap.bootstrap(clock);

        section("1. Catalog: available plans & tiers");
        printPlans(api);
        printTiers(api);

        section("2. u1 subscribes to MONTHLY plan (no order history -> lands on SILVER)");
        print(api.subscribe("u1", PlanType.MONTHLY));
        print(api.getCurrentMembership("u1"));

        section("3. u1 places orders crossing the GOLD threshold -> auto tier-up via recordOrder()");
        for (int i = 1; i <= 10; i++) {
            api.recordOrder("u1", new BigDecimal("600"));
        }
        print(api.getCurrentMembership("u1"));

        section("4. Checkout for u1 at GOLD -> free delivery + 5% discount applied");
        print(api.applyBenefitsAtCheckout("u1", new BigDecimal("2000"), "electronics"));

        section("5. u1 places more orders to cross PLATINUM threshold (25+ orders AND 15000+ this month), then explicit upgradeTier() call");
        for (int i = 1; i <= 15; i++) {
            api.recordOrder("u1", new BigDecimal("700"));
        }
        // recordOrder() already auto-upgrades on every call; calling upgrade() explicitly here
        // demonstrates the API is safe to call redundantly - already at the top tier, so it
        // reports ineligible-for-higher rather than erroring or double-applying anything.
        ApiResponse<MembershipDto> explicitUpgrade = api.upgrade("u1");
        System.out.println("Explicit upgrade() call result (expected: already at PLATINUM): " + explicitUpgrade);
        print(api.getCurrentMembership("u1"));

        section("6. Checkout for u1 at PLATINUM -> 10% discount, early access, priority support");
        print(api.applyBenefitsAtCheckout("u1", new BigDecimal("2000"), "electronics"));

        section("7. u1 voluntarily downgrades to SILVER (self-serve, always permitted)");
        print(api.downgrade("u1", TierLevel.SILVER));
        print(api.applyBenefitsAtCheckout("u1", new BigDecimal("2000"), "electronics"));

        section("8. u1 cancels membership -> checkout falls back to no benefits");
        print(api.cancel("u1"));
        print(api.applyBenefitsAtCheckout("u1", new BigDecimal("2000"), "electronics"));

        section("9. u2 is tagged into the PREMIUM cohort and subscribes -> still SILVER at signup (tier is earned, not chosen)");
        api.assignCohort("u2", "PREMIUM");
        print(api.subscribe("u2", PlanType.YEARLY));
        print(api.getCurrentMembership("u2"));

        section("10. u2 places 25 orders (meets PLATINUM's order-count leg); cohort covers the value/cohort leg -> auto PLATINUM");
        for (int i = 1; i <= 25; i++) {
            api.recordOrder("u2", new BigDecimal("50"));
        }
        print(api.getCurrentMembership("u2"));

        section("11. Expiry: u3 subscribes to MONTHLY, clock fast-forwards 31 days -> lazily flips to EXPIRED on read");
        print(api.subscribe("u3", PlanType.MONTHLY));
        clock.advance(Duration.ofDays(31));
        print(api.getCurrentMembership("u3"));
        System.out.println("Checkout after expiry (no benefits expected):");
        print(api.applyBenefitsAtCheckout("u3", new BigDecimal("1000"), "grocery"));

        section("12. Error handling: double-subscribe and invalid downgrade are rejected cleanly");
        api.subscribe("u4", PlanType.MONTHLY);
        System.out.println("Re-subscribe while active: " + api.subscribe("u4", PlanType.YEARLY));
        System.out.println("Downgrade to a HIGHER tier: " + api.downgrade("u4", TierLevel.PLATINUM));

        section("13. Concurrency: 50 threads recordOrder() for the same user simultaneously");
        concurrencyDemo(api);

        section("Done.");
    }

    private static void concurrencyDemo(MembershipApi api) throws InterruptedException {
        String userId = "concurrent-user";
        api.subscribe(userId, PlanType.MONTHLY);

        int threadCount = 50;
        ExecutorService pool = Executors.newFixedThreadPool(16);
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch doneGate = new CountDownLatch(threadCount);

        for (int i = 0; i < threadCount; i++) {
            pool.submit(() -> {
                try {
                    startGate.await();
                    api.recordOrder(userId, new BigDecimal("250"));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneGate.countDown();
                }
            });
        }
        startGate.countDown(); // release all threads at once
        doneGate.await();
        pool.shutdown();

        // Per-user ReentrantLock in UserLockRegistry serializes each recordOrder() call for this
        // user, so all 50 increments land with no lost updates despite the concurrent submission.
        System.out.println("After 50 concurrent orders, membership state: " + api.getCurrentMembership(userId));
        System.out.println("(Expect tier auto-upgraded to GOLD: 50 orders >= 10-order threshold, no race lost any of them)");
    }

    private static void printPlans(MembershipApi api) {
        ApiResponse<java.util.List<PlanDto>> plans = api.getPlans();
        plans.getData().forEach(p -> System.out.println("  " + p));
    }

    private static void printTiers(MembershipApi api) {
        ApiResponse<java.util.List<TierDto>> tiers = api.getTiers();
        tiers.getData().forEach(t -> System.out.println("  " + t));
    }

    private static void print(Object apiResponse) {
        System.out.println("  " + apiResponse);
    }

    private static void section(String title) {
        System.out.println();
        System.out.println("=== " + title + " ===");
    }
}
