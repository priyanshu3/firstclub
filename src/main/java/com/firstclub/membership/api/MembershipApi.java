package com.firstclub.membership.api;

import com.firstclub.membership.api.dto.CheckoutResultDto;
import com.firstclub.membership.api.dto.MembershipDto;
import com.firstclub.membership.api.dto.PlanDto;
import com.firstclub.membership.api.dto.TierDto;
import com.firstclub.membership.exception.MembershipException;
import com.firstclub.membership.model.Membership;
import com.firstclub.membership.model.PlanType;
import com.firstclub.membership.model.TierLevel;
import com.firstclub.membership.service.BenefitApplicationService;
import com.firstclub.membership.service.MembershipService;
import com.firstclub.membership.service.OrderActivityService;
import com.firstclub.membership.service.UserProfileService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public final class MembershipApi {

    private final MembershipService membershipService;
    private final OrderActivityService orderActivityService;
    private final BenefitApplicationService benefitApplicationService;
    private final UserProfileService userProfileService;

    public MembershipApi(MembershipService membershipService,
                          OrderActivityService orderActivityService,
                          BenefitApplicationService benefitApplicationService,
                          UserProfileService userProfileService) {
        this.membershipService = membershipService;
        this.orderActivityService = orderActivityService;
        this.benefitApplicationService = benefitApplicationService;
        this.userProfileService = userProfileService;
    }

    public ApiResponse<List<PlanDto>> getPlans() {
        return safe(() -> membershipService.getPlans().stream().map(PlanDto::from).toList());
    }

    public ApiResponse<List<TierDto>> getTiers() {
        return safe(() -> membershipService.getTiers().stream().map(TierDto::from).toList());
    }

    public ApiResponse<MembershipDto> subscribe(String userId, PlanType planType) {
        return safe(() -> MembershipDto.from(membershipService.subscribe(userId, planType)));
    }

    public ApiResponse<MembershipDto> upgrade(String userId) {
        return safe(() -> MembershipDto.from(membershipService.upgradeTier(userId)));
    }

    public ApiResponse<MembershipDto> downgrade(String userId, TierLevel targetTier) {
        return safe(() -> MembershipDto.from(membershipService.downgradeTier(userId, targetTier)));
    }

    public ApiResponse<MembershipDto> cancel(String userId) {
        return safe(() -> MembershipDto.from(membershipService.cancel(userId)));
    }

    public ApiResponse<MembershipDto> getCurrentMembership(String userId) {
        return safe(() -> {
            Optional<Membership> membership = membershipService.getCurrentMembership(userId);
            return membership.map(MembershipDto::from)
                    .orElseThrow(() -> new MembershipException("No membership found for user " + userId));
        });
    }

    public ApiResponse<Void> recordOrder(String userId, BigDecimal orderValue) {
        return safe(() -> {
            orderActivityService.recordOrder(userId, orderValue);
            return null;
        });
    }

    public ApiResponse<CheckoutResultDto> applyBenefitsAtCheckout(String userId, BigDecimal cartAmount, String category) {
        return safe(() -> CheckoutResultDto.from(benefitApplicationService.applyBenefits(userId, cartAmount, category)));
    }

    /** Not in the original endpoint list - added so the demo can show cohort-based eligibility (e.g. PREMIUM cohort). */
    public ApiResponse<Void> assignCohort(String userId, String cohort) {
        return safe(() -> {
            userProfileService.assignCohort(userId, cohort);
            return null;
        });
    }

    private <T> ApiResponse<T> safe(java.util.function.Supplier<T> action) {
        try {
            return ApiResponse.ok(action.get());
        } catch (MembershipException ex) {
            return ApiResponse.error(ex.getMessage());
        } catch (RuntimeException ex) {
            return ApiResponse.error("Unexpected error: " + ex.getMessage());
        }
    }
}
