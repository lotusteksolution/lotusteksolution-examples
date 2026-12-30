package com.example.sales;

import java.security.Principal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController {

  public record CurrentUser(String name) {
  }

  @GetMapping("/api/me")
  public CurrentUser me(Principal principal) {
    return new CurrentUser(principal.getName());
  }
}
