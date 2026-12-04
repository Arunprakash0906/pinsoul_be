package com.pinsoul.pinsoul.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.pinsoul.pinsoul.Model.UserLogin;
import com.pinsoul.pinsoul.Repository.UserLoginRepository;

@Service 
public class UserLoginServiceImpl implements UserLoginService{
    @Autowired 
    private UserLoginRepository userepo;

    @Override
    public String UserSignup(UserLogin user) {
       return userepo.save(user);
    }

    
}
