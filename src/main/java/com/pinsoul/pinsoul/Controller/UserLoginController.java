package com.pinsoul.pinsoul.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pinsoul.pinsoul.Model.UserLogin;
import com.pinsoul.pinsoul.Service.UserLoginService;

@RestController 
@RequestMapping ("/students")
@CrossOrigin (origins = "*")
public class UserLoginController {
   @Autowired 
   private UserLoginService userser;

   @PostMapping("/signup")
   public String UserSignUp(@RequestBody  UserLogin user){
    return userser.UserSignup(user);
   }
}
