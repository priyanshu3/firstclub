package com.firstclub.membership.service;

import com.firstclub.membership.benefit.CheckoutContext;
import com.firstclub.membership.catalog.TierCatalog;
import com.firstclub.membership.model.Membership;
import com.firstclub.membership.model.Tier;

import java.math.BigDecimal;
import java.util.Optional;


public final class DefaultBenefitApplicationService implements BenefitApplicationService {

    private final MembershipService membershipService;
    private final TierCatalog tierCatalog;

    public DefaultBenefitApplicationService(MembershipService membershipService, TierCatalog tierCatalog) {
        this.membershipService = membershipService;
        this.tierCatalog = tierCatalog;
    }

    @Override
    public CheckoutContext applyBenefits(String userId, BigDecimal cartAmount, String category) {
        CheckoutContext context = new CheckoutContext(userId, cartAmount, category);

        Optional<Membership> membershipOpt = membershipService.getCurrentMembership(userId);
        if (membershipOpt.isPresent() && membershipOpt.get().isActive()) {
            Tier tier = tierCatalog.get(membershipOpt.get().getTierLevel());
            tier.getBenefits().forEach(benefit -> benefit.applyTo(context));
        }
        return context;
    }
}
