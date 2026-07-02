package com.firstclub.membership.repository;

import com.firstclub.membership.model.Membership;

import java.util.List;
import java.util.Optional;


public interface MembershipRepository {
    void append(Membership membership);

    Optional<Membership> getCurrent(String userId);

    List<Membership> getHistory(String userId);
}
