package com.pinsoul.pinsoul.Controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pinsoul.pinsoul.Model.LoginResponse;
import com.pinsoul.pinsoul.Model.UserLogin;
import com.pinsoul.pinsoul.Service.AdminService;
import com.pinsoul.pinsoul.Service.UserLoginService;
import com.pinsoul.pinsoul.Security.JwtService;

@RestController
@RequestMapping("/user")
@CrossOrigin(origins = "*")
public class UserLoginController {
   private final UserLoginService userser;
   private final AdminService adminService;
   private final JwtService jwtService;

   public UserLoginController(
      UserLoginService userser,
      AdminService adminService,
      JwtService jwtService
   ) {
      this.userser = userser;
      this.adminService = adminService;
      this.jwtService = jwtService;
   }

   @PostMapping("/signup")
   public ResponseEntity<String> UserSignUp(@RequestBody UserLogin user) {
      return ResponseEntity.status(HttpStatus.CREATED).body(userser.UserSignup(user));
   }

   @PostMapping("/signin")
   public ResponseEntity<LoginResponse> UserSignIn(@RequestBody UserLogin user) {
      if (adminService.authenticate(user.getUsername(), user.getPassword())) {
         return ResponseEntity.<LoginResponse>status(HttpStatus.FORBIDDEN).build();
      }

      Integer userId = userser.UserSignin(user);
      String token = jwtService.generateToken(String.valueOf(userId), "USER");
      return ResponseEntity.ok(new LoginResponse(
         "USER",
         userId,
         token,
         "Bearer",
         jwtService.getExpirationMs()
      ));
   }

   @PostMapping("/signout")
   public ResponseEntity<Void> UserSignOut() {
      return ResponseEntity.noContent().build();
   }
}
