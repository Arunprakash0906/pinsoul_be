package com.pinsoul.pinsoul.Model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@AllArgsConstructor 
@NoArgsConstructor 
public class UserLogin {
    private Integer userloginId;
    private String username;
    private String password;
    
}
