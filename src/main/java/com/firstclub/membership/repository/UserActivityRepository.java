package com.firstclub.membership.repository;

import com.firstclub.membership.model.UserActivitySnapshot;

public interface UserActivityRepository {
    UserActivitySnapshot getOrCreate(String userId);
}
