package com.firstclub.membership.exception;

public class UserNotSubscribedException extends MembershipException {
    public UserNotSubscribedException(String message) {
        super(message);
    }
}
