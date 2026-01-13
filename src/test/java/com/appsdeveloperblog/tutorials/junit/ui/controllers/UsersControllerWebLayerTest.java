package com.appsdeveloperblog.tutorials.junit.ui.controllers;

import com.appsdeveloperblog.tutorials.junit.service.UsersService;
import com.appsdeveloperblog.tutorials.junit.service.UsersServiceImpl;
import com.appsdeveloperblog.tutorials.junit.shared.UserDto;
import com.appsdeveloperblog.tutorials.junit.ui.request.UserDetailsRequestModel;
import com.appsdeveloperblog.tutorials.junit.ui.response.UserRest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@WebMvcTest(controllers = UsersController.class
,excludeAutoConfiguration = {SecurityAutoConfiguration.class})
//@AutoConfigureMockMvc(addFilters = false)

//@MockBean({UsersServiceImpl.class})
public class UsersControllerWebLayerTest {
    @Autowired
    private MockMvc mockMvc;

   // @Autowired
    @MockBean
    UsersService usersService;

    @Test
    @DisplayName("Users can be created")
    void testCreateUser_whenValidUsersDetailsProvided_returnsCreatedUserDetails() throws Exception {
        // Arrange
        UserDetailsRequestModel userDetailsRequestModel = new UserDetailsRequestModel();
        userDetailsRequestModel.setFirstName("Anushri");
        userDetailsRequestModel.setLastName("Chitte");
        userDetailsRequestModel.setEmail("anushri@test.com");
        userDetailsRequestModel.setPassword("12345678");
        userDetailsRequestModel.setRepeatPassword("12345678");

        UserDto userDto = new ModelMapper().map(userDetailsRequestModel,UserDto.class);
        userDto.setUserId(UUID.randomUUID().toString());
        when(usersService.createUser(any(UserDto.class))).thenReturn(userDto);


       RequestBuilder requestBuilder =  MockMvcRequestBuilders.post("/users").
               contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
               .content(new ObjectMapper().writeValueAsString(userDetailsRequestModel));

       // Act
        MvcResult mvcResult = mockMvc.perform(requestBuilder).andReturn();
        String reponseBodyAsString  = mvcResult.getResponse().getContentAsString();
        UserRest createdUser = new ObjectMapper().readValue(reponseBodyAsString,UserRest.class);

        // Assert
        Assertions.assertEquals(userDetailsRequestModel.getFirstName(),
                createdUser.getFirstName(),"Returned users firstname is incorrect");
        Assertions.assertEquals(userDetailsRequestModel.getLastName(),
                createdUser.getLastName(),"Returned users lastname is incorrect");
        Assertions.assertEquals(userDetailsRequestModel.getEmail(),
                createdUser.getEmail(),"Returned users Email is incorrect");
        Assertions.assertFalse(createdUser.getUserId().isEmpty(),"User's Id should no be empty");
    }

    @Test
    @DisplayName("First name is not empty")
    void testCreateUser_whenUserDetailsIsNotProvided_return400StatusCode() throws JsonProcessingException {
        // Arrange
        UserDetailsRequestModel userDetailsRequestModel = new UserDetailsRequestModel();
        userDetailsRequestModel.setFirstName("Anushri");
        userDetailsRequestModel.setLastName("Chitte");
        userDetailsRequestModel.setEmail("anushri@test.com");
        userDetailsRequestModel.setPassword("12345678");
        userDetailsRequestModel.setRepeatPassword("12345678");

        RequestBuilder requestBuilder =  MockMvcRequestBuilders.post("/users").
                contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(userDetailsRequestModel));
    }





}
