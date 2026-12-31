package com.example.userservice.service;

import java.util.ArrayList;
import java.util.List;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

@Service
public class UserImportService {

    public record Row(String name, String email) {
    }

    private final UserService userService;

    public UserImportService(UserService userService) {
        this.userService = userService;
    }

    /** Imports each row in its own transaction and returns the emails that failed. */
    public List<String> importAll(List<Row> rows) {
        List<String> failed = new ArrayList<>();
        for (Row row : rows) {
            try {
                userService.register(row.name(), row.email());
            } catch (EmailTakenException | DataAccessException e) {
                failed.add(row.email());
            }
        }
        return failed;
    }
}
