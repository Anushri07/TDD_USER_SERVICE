package com.service;

import com.data.UserRepository;
import com.model.User;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @InjectMocks
    UserServiceImpl userService;
    @Mock
    UserRepository userRepository;

    @Mock
   EmailVerificationServiceImpl emailVerificationService ;

    String id;
    String firstName;
    String lastName;
    String email;
    String password;
    String repeatPassword;

    @BeforeEach
    void init(){
         id="101";
        firstName = "Ross";
        lastName = "Geller";
         email = "ross@gmail.com";
         password = "ross123";
         repeatPassword = "ross123";
    }

    @DisplayName("User Object Created")
    @Test
    void testCreateUser_whenUserDetailsProvided_returnUserObject(){
        // Arrange
        when(userRepository.save(Mockito.any(User.class))).thenReturn(true);
        // Act
        User user = userService.createUser(id,firstName,lastName,email,password,repeatPassword);
        // Assert
        assertNotNull(user,"CreateUser() should not return null");
        assertEquals(firstName,user.getFirstName(),"User's firstname is incorrect");
        assertEquals(lastName,user.getLastname(),"User's lastname is incorrect");
        assertEquals(email,user.getEmail(),"User's email is incorrect");
        assertNotNull(user.getId(),"User id is missing");
        Mockito.verify(userRepository,Mockito.times(1)).save(Mockito.any(User.class));
    }

    @Test
    void testCreateUser_whenFirstNameIsEmpty_throwsIllegalArgumentException(){
        // Arrange
        firstName = " ";
        String expectedMessage = "User's firstname is empty or null";
        // Act & Assert
       IllegalArgumentException actualMessage = Assertions.assertThrows(IllegalArgumentException.class,()->{
           User user = userService.createUser(id,firstName,lastName,email,password,repeatPassword);
       },"Empty firstname should have caused an Illegal Argument Exception");

        // Assert
        assertEquals(expectedMessage,actualMessage.getMessage(),"Exception Message is Incorrect");
    }

    @DisplayName("If save() method causes RuntimeException, a UserServiceException is thrown")
    @Test
    void testCreateUser_whenSaveMethodThrowsException_thenThrowUserServiceException(){
        // Arrange
        when(userRepository.save(any(User.class))).thenThrow(RuntimeException.class);
        // Act
         assertThrows(UserServiceException.class,()->{
             User user = userService.createUser(id,firstName,lastName,email,password,repeatPassword);
         },"Should have thrown User Service Exception");
        // Assert
    }

    @DisplayName("EmailNotificationException is handled")
    @Test
    void testCreateUser_whenEmailNotificationExceptionThrown_throwsUserServiceException(){
        // Arrange
    when(userRepository.save(any(User.class))).thenReturn(true);
   // when(emailVerificationService.scheduleEmailConfirmation(any(User.class))).thenThrow();
        doThrow(EmailNotificationServiceException.class)
                .when(emailVerificationService).scheduleEmailConfirmation(any(User.class));
    //    doNothing().when(emailVerificationService).scheduleEmailConfirmation(any(User.class));
        // Act & Assert
        assertThrows(UserServiceException.class,()->{
           userService.createUser(id,firstName,lastName,email,password,repeatPassword);
        },"Should have thrown User Service Exception");

        // Assert
        verify(emailVerificationService,times(1)).scheduleEmailConfirmation(any(User.class));
    }

    @DisplayName("Schedule Email Confirmation is Executed")
    @Test
    void testCreateUser_whenUserCreated_ScheduleUserConfirmation(){
        // Arrange
        when(userRepository.save(any(User.class))).thenReturn(true);
        doCallRealMethod().when(emailVerificationService).scheduleEmailConfirmation(any(User.class));
        // Act
        userService.createUser(id,firstName,lastName,email,password,repeatPassword);
        // Assert
        verify(emailVerificationService,times(1)).scheduleEmailConfirmation(any(User.class));
    }

}
