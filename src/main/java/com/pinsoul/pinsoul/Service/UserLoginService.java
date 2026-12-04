package com.pinsoul.pinsoul.Service;

import org.springframework.stereotype.Service;

import com.pinsoul.pinsoul.Model.UserLogin;

@Service 
public interface UserLoginService {

   public String UserSignup(UserLogin user);

}
