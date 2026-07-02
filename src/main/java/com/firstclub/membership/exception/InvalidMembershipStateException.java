package com.firstclub.membership.exception;

public class InvalidMembershipStateException extends MembershipException {
    public InvalidMembershipStateException(String message) {
        super(message);
    }
}
