package com.sample.security;

import com.sample.model.entity.Permission;
import com.sample.model.entity.Role;
import com.sample.model.entity.UserEntity;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@RequiredArgsConstructor
@ToString
public class CustomUserDetails implements UserDetails {

	private static final long serialVersionUID = 1L;

	private final UserEntity user;
//	@PreAuthorize("hasRole('ADMIN')")
//	@PreAuthorize("hasAuthority('user_create')")
//	@PreAuthorize("hasAnyAuthority('user_view','user_create')")
	
	
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {

		// 1️⃣ Get all roles from groups
		Set<Role> roles = user.getGroups().stream().flatMap(group -> group.getRoles().stream())
				.collect(Collectors.toSet());

		// 2️⃣ Convert roles to ROLE_XXX format
		Set<GrantedAuthority> roleAuthorities = roles.stream()
				.map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName())).collect(Collectors.toSet());

		// 3️⃣ Extract permissions from roles
		Set<Permission> permissions = roles.stream().flatMap(role -> role.getPermissions().stream())
				.collect(Collectors.toSet());

		// 4️⃣ Convert permission flags into authorities
		Set<GrantedAuthority> permissionAuthorities = permissions.stream().flatMap(this::mapPermissionToAuthorities)
				.collect(Collectors.toSet());

		// 5️⃣ Combine both
		return Stream.concat(roleAuthorities.stream(), permissionAuthorities.stream()).collect(Collectors.toSet());
	}

	// 🔥 Convert module + flags → modulename_action
	private Stream<GrantedAuthority> mapPermissionToAuthorities(Permission permission) {

		String module = permission.getModule().getModuleName().toLowerCase(); // user, role, project

		List<GrantedAuthority> authorities = new ArrayList<>();

		if (permission.isCanCreate())
			authorities.add(new SimpleGrantedAuthority(module + "_create"));

		if (permission.isCanRead())
			authorities.add(new SimpleGrantedAuthority(module + "_view"));

		if (permission.isCanUpdate())
			authorities.add(new SimpleGrantedAuthority(module + "_update"));

		if (permission.isCanDelete())
			authorities.add(new SimpleGrantedAuthority(module + "_delete"));

		return authorities.stream();
	}

	@Override
	public String getPassword() {
		return user.getPassword().getHashedPassword();
	}

	@Override
	public String getUsername() {
		return user.getEmailId();
	}

	public String getUserUniqueId() {
		return user.getUserUniqueId();
	}

	@Override
	public boolean isAccountNonExpired() {
		return user.isAccountNonExpired();
	}

	@Override
	public boolean isAccountNonLocked() {
		return user.isAccountNonLocked();
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return !user.getPassword().isExpired();
	}

	@Override
	public boolean isEnabled() {
		return user.isEnabled();
	}
}