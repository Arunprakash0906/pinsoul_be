package com.pinsoul.pinsoul.Repository;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.pinsoul.pinsoul.Exception.UserException;
import com.pinsoul.pinsoul.Model.UserLogin;

@Repository 
public class UserLoginRepository {
    @Autowired 
    public JdbcTemplate jdbc;
    @Autowired
    private PasswordEncoder passwordEncoder;
    public String save(UserLogin u) {
        String sql = "INSERT INTO userlogin (username, password) VALUES (?, ?)";
        try {
            int result = jdbc.update(sql, u.getUsername(), u.getPassword());
            if (result > 0) {
                return "Signup Successfully";
            }
            throw new UserException("Signup failed");
        } catch (DataAccessException e) {
            throw new UserException("Unable to complete signup");
        }
    }

    public boolean existsByUsername(String username) {
        Boolean exists = jdbc.queryForObject(
            "SELECT EXISTS (SELECT 1 FROM userlogin WHERE username = ?)",
            Boolean.class,
            username
        );
        return Boolean.TRUE.equals(exists);
    }

    public boolean existsByUsernameAndPassword(String username, String password) {
        try {
            String storedPassword = jdbc.queryForObject(
                "SELECT password FROM userlogin WHERE username = ?",
                String.class,
                username
            );
            return passwordEncoder.matches(password, storedPassword)
                || password.equals(storedPassword);
        } catch (EmptyResultDataAccessException e) {
            return false;
        } catch (DataAccessException e) {
            throw new UserException("Unable to complete signin");
        }
    }

    public Integer signin(UserLogin user) {
        String sql = "SELECT userloginid, password FROM userlogin WHERE username = ?";
        try {
            UserLoginCredentials credentials = jdbc.queryForObject(
                sql,
                (resultSet, rowNumber) -> new UserLoginCredentials(
                    resultSet.getInt("userloginid"),
                    resultSet.getString("password")
                ),
                user.getUsername()
            );
            if (credentials != null
                && (passwordEncoder.matches(user.getPassword(), credentials.password())
                    || user.getPassword().equals(credentials.password()))) {
                return credentials.userId();
            }
            throw new UserException("Invalid username or password");
        } catch (EmptyResultDataAccessException e) {
            throw new UserException("Invalid username or password");
        } catch (DataAccessException e) {
            throw new UserException("Unable to complete signin");
        }
    }

    private record UserLoginCredentials(Integer userId, String password) {}

    public List<UserLogin> findAll() {
        String sql = """
            SELECT userloginid, username
            FROM userlogin
            ORDER BY userloginid
            """;
        try {
            return jdbc.query(sql, (resultSet, rowNumber) -> new UserLogin(
                resultSet.getInt("userloginid"),
                resultSet.getString("username"),
                null
            ));
        } catch (DataAccessException e) {
            throw new UserException("Unable to retrieve users");
        }
    }

    public long countAll() {
        Long count = jdbc.queryForObject("SELECT COUNT(*) FROM userlogin", Long.class);
        return count == null ? 0 : count;
    }

    public Integer findIdByUsername(String username) {
        return jdbc.queryForObject(
            "SELECT userloginid FROM userlogin WHERE username = ?",
            Integer.class,
            username
        );
    }
}