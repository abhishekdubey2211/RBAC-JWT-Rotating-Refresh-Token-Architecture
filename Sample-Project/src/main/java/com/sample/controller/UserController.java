package com.sample.controller;

import com.sample.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

	private final UserService userService;

	@PreAuthorize("hasAuthority('user_create')")
	@PostMapping
	public String createUser() {
		return "User Created";
	}

	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/admin/dashboard")
	public String adminDashboard() {
		return "Only Admin";
	}
}