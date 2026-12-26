package com.pinsoul.pinsoul.Service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.pinsoul.pinsoul.Exception.UserException;
import com.pinsoul.pinsoul.Model.UserLogin;
import com.pinsoul.pinsoul.Repository.UserActivityRepository;
import com.pinsoul.pinsoul.Repository.UserLoginRepository;

@Service
public class UserLoginServiceImpl implements UserLoginService {
    private final UserLoginRepository userRepository;
    private final UserActivityRepository userActivityRepository;
    private final PasswordEncoder passwordEncoder;

    public UserLoginServiceImpl(
        UserLoginRepository userRepository,
        UserActivityRepository userActivityRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.userActivityRepository = userActivityRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public String UserSignup(UserLogin user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new UserException("Username already exists");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        String response = userRepository.save(user);
        Integer userId = userRepository.findIdByUsername(user.getUsername());
        userActivityRepository.save(userId.longValue(), "ACCOUNT_CREATED", "Created an account");
        return response;
    }

    @Override
    @Transactional
    public Integer UserSignin(UserLogin user) {
        Integer result = userRepository.signin(user);
        if (result != null) {
            userActivityRepository.save(result.longValue(), "SIGNED_IN", "Signed in");
            return result;
        }
        throw new UserException("Invalid username or password");
    }
}
