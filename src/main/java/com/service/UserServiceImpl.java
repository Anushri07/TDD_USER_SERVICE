package com.service;


import com.data.UserRepository;
import com.data.UserRepositoryImpl;
import com.model.User;

public class UserServiceImpl implements UserService{
    UserRepository userRepository;
    EmailVerificationService emailVerificationService;
    public UserServiceImpl(UserRepository userRepository,EmailVerificationService  emailVerificationService) {
        this.userRepository = userRepository;
        this.emailVerificationService=emailVerificationService;
    }

    @Override
    public User createUser(String id,String firstName, String lastName, String email,
                           String password, String repeatPassword) {

        if(firstName== null || firstName.trim().length()==0){
            throw new IllegalArgumentException("User's firstname is empty or null");
        }

        if(lastName== null || lastName.trim().length()==0){
            throw new IllegalArgumentException("User's lastName is empty or null");
        }
        User user = new User(id,firstName,lastName,email);
        boolean isUserCreated=false;
        try{
            isUserCreated = userRepository.save(user);
        }catch(RuntimeException e){
            throw new UserServiceException(e.getMessage());
        }
        if(!isUserCreated){
            throw  new UserServiceException("Could not Create User");
        }
        try{
            emailVerificationService.scheduleEmailConfirmation(user);
        }catch(Exception e){
            throw new UserServiceException(e.getMessage());
        }

        return user;
    }

}
