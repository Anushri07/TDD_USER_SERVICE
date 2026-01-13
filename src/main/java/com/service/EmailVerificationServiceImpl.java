package com.service;

import com.model.User;

public class EmailVerificationServiceImpl implements EmailVerificationService {
    @Override
    public void scheduleEmailConfirmation(User user) {
    // put the user details into email queue
        System.out.println("Email Confirmation Done");
    }
}
