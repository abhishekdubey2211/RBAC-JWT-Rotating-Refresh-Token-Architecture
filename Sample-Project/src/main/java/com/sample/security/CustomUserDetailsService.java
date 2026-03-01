package com.sample.security;

import com.sample.exceptions.UsernameNotFoundException;
import com.sample.model.entity.UserEntity;
import com.sample.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

	private final UserRepository userRepository;

	@Override
	public CustomUserDetails loadUserByUsername(String login) throws UsernameNotFoundException {

		UserEntity user = userRepository.findByEmailIdOrUserNameOrContactNo(login, login, login)
				.orElseThrow(() -> new UsernameNotFoundException("User","username", login));

		return new CustomUserDetails(user);
	}
}