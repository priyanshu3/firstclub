package com.firstclub.membership.config;

import com.firstclub.membership.api.MembershipApi;
import com.firstclub.membership.benefit.Benefit;
import com.firstclub.membership.benefit.BenefitConfig;
import com.firstclub.membership.benefit.BenefitFactory;
import com.firstclub.membership.benefit.BenefitType;
import com.firstclub.membership.catalog.PlanCatalog;
import com.firstclub.membership.catalog.TierCatalog;
import com.firstclub.membership.concurrency.UserLockRegistry;
import com.firstclub.membership.criteria.AlwaysEligibleCriteria;
import com.firstclub.membership.criteria.AndCriteria;
import com.firstclub.membership.criteria.CohortMembershipCriteria;
import com.firstclub.membership.criteria.MinMonthlyOrderValueCriteria;
import com.firstclub.membership.criteria.MinOrderCountCriteria;
import com.firstclub.membership.criteria.OrCriteria;
import com.firstclub.membership.criteria.TierUpgradeCriteria;
import com.firstclub.membership.event.EventPublisher;
import com.firstclub.membership.event.LoggingMembershipEventListener;
import com.firstclub.membership.model.Plan;
import com.firstclub.membership.model.PlanType;
import com.firstclub.membership.model.Tier;
import com.firstclub.membership.model.TierLevel;
import com.firstclub.membership.repository.InMemoryMembershipRepository;
import com.firstclub.membership.repository.InMemoryUserActivityRepository;
import com.firstclub.membership.repository.MembershipRepository;
import com.firstclub.membership.repository.UserActivityRepository;
import com.firstclub.membership.service.BenefitApplicationService;
import com.firstclub.membership.service.DefaultBenefitApplicationService;
import com.firstclub.membership.service.DefaultMembershipService;
import com.firstclub.membership.service.DefaultOrderActivityService;
import com.firstclub.membership.service.DefaultTierEvaluationService;
import com.firstclub.membership.service.MembershipService;
import com.firstclub.membership.service.OrderActivityService;
import com.firstclub.membership.service.TierEvaluationService;
import com.firstclub.membership.service.DefaultUserProfileService;
import com.firstclub.membership.service.UserProfileService;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;


public final class AppBootstrap {

    public static MembershipApi bootstrap(Clock clock) {
        // --- Catalogs & factories ---
        PlanCatalog planCatalog = new PlanCatalog();
        registerDefaultPlans(planCatalog);

        BenefitFactory benefitFactory = new BenefitFactory();
        TierCatalog tierCatalog = new TierCatalog();
        registerDefaultTiers(tierCatalog, benefitFactory);

        // --- Repositories ---
        MembershipRepository membershipRepository = new InMemoryMembershipRepository();
        UserActivityRepository userActivityRepository = new InMemoryUserActivityRepository();

        // --- Cross-cutting infra ---
        EventPublisher eventPublisher = new EventPublisher();
        eventPublisher.register(new LoggingMembershipEventListener());
        UserLockRegistry lockRegistry = new UserLockRegistry();

        // --- Services ---
        TierEvaluationService tierEvaluationService = new DefaultTierEvaluationService(tierCatalog, userActivityRepository);

        MembershipService membershipService = new DefaultMembershipService(
                planCatalog, tierCatalog, membershipRepository, tierEvaluationService,
                eventPublisher, lockRegistry, clock);

        OrderActivityService orderActivityService = new DefaultOrderActivityService(
                userActivityRepository, membershipService, lockRegistry, clock);

        BenefitApplicationService benefitApplicationService = new DefaultBenefitApplicationService(membershipService, tierCatalog);
        UserProfileService userProfileService = new DefaultUserProfileService(userActivityRepository, lockRegistry);

        return new MembershipApi(membershipService, orderActivityService, benefitApplicationService, userProfileService);
    }

    private static void registerDefaultPlans(PlanCatalog catalog) {
        catalog.register(new Plan(PlanType.MONTHLY, new BigDecimal("299"), 30));
        catalog.register(new Plan(PlanType.QUARTERLY, new BigDecimal("799"), 90));
        catalog.register(new Plan(PlanType.YEARLY, new BigDecimal("2499"), 365));
    }

    private static void registerDefaultTiers(TierCatalog catalog, BenefitFactory benefitFactory) {
        // SILVER - entry tier, everyone qualifies, no perks beyond membership itself.
        catalog.register(new Tier(TierLevel.SILVER, List.of(), new AlwaysEligibleCriteria()));

        // GOLD - 10+ lifetime orders OR ₹5000+ spent this month.
        TierUpgradeCriteria goldCriteria = new OrCriteria(List.of(
                new MinOrderCountCriteria(10),
                new MinMonthlyOrderValueCriteria(new BigDecimal("5000"))
        ));
        List<Benefit> goldBenefits = List.of(
                benefitFactory.create(new BenefitConfig(BenefitType.FREE_DELIVERY,
                        java.util.Map.of("minOrderAmount", "0"))),
                benefitFactory.create(new BenefitConfig(BenefitType.PERCENTAGE_DISCOUNT,
                        java.util.Map.of("percentage", "5")))
        );
        catalog.register(new Tier(TierLevel.GOLD, goldBenefits, goldCriteria));

        // PLATINUM - 25+ lifetime orders AND (₹15000+ spent this month OR in the PREMIUM cohort).
        TierUpgradeCriteria platinumCriteria = new AndCriteria(List.of(
                new MinOrderCountCriteria(25),
                new OrCriteria(List.of(
                        new MinMonthlyOrderValueCriteria(new BigDecimal("15000")),
                        new CohortMembershipCriteria("PREMIUM")
                ))
        ));
        List<Benefit> platinumBenefits = List.of(
                benefitFactory.create(new BenefitConfig(BenefitType.FREE_DELIVERY,
                        java.util.Map.of("minOrderAmount", "0"))),
                benefitFactory.create(new BenefitConfig(BenefitType.PERCENTAGE_DISCOUNT,
                        java.util.Map.of("percentage", "10"))),
                benefitFactory.create(new BenefitConfig(BenefitType.EARLY_ACCESS, java.util.Map.of())),
                benefitFactory.create(new BenefitConfig(BenefitType.PRIORITY_SUPPORT, java.util.Map.of()))
        );
        catalog.register(new Tier(TierLevel.PLATINUM, platinumBenefits, platinumCriteria));
    }

    private AppBootstrap() {
    }
}
