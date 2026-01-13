package com.data;

import com.model.User;

public interface UserRepository {
    boolean save(User user);
}
