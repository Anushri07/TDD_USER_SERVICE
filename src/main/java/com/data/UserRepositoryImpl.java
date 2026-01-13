package com.data;

import com.model.User;

import java.util.HashMap;
import java.util.Map;

public class UserRepositoryImpl implements UserRepository{
    Map<String , User> map = new HashMap<>();
    boolean returnedValue=false;
    @Override
    public boolean save(User user) {
        if(!map.containsKey(user.getId())){
            map.put(user.getId(),user);
            returnedValue=true;
        }
        return returnedValue;
    }
}
