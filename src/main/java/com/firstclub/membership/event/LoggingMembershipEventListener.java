package com.firstclub.membership.event;

public final class LoggingMembershipEventListener implements MembershipEventListener {
    @Override
    public void onEvent(MembershipEvent event) {
        System.out.println(event);
    }
}
