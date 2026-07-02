package com.firstclub.membership.exception;

public class IneligibleForUpgradeException extends MembershipException {
    public IneligibleForUpgradeException(String message) {
        super(message);
    }
}
