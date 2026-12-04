package com.pinsoul.pinsoul.Repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.pinsoul.pinsoul.Model.UserLogin;

@Repository 
public class UserLoginRepository {
    @Autowired 
    public JdbcTemplate jdbc;
     public String save(UserLogin u) {

        String sql = "INSERT INTO userlogin (username, password) VALUES (?, ?)";

        int result = jdbc.update(
            sql,
            u.getUsername(),
            u.getPassword()
        );

        if (result > 0) {
            return "Signup Successfully";
        }

        return "Signup Failed";
    }
}
