package com.sample.service.impl;

import com.sample.model.dto.UserCreateRequestDTO;
import com.sample.model.dto.UserResponseDTO;
import com.sample.model.entity.Address;
import com.sample.model.entity.Group;
import com.sample.model.entity.Password;
import com.sample.model.entity.UserEntity;
import com.sample.repository.GroupRepository;
import com.sample.repository.UserRepository;
import com.sample.security.SecurityUtil;
import com.sample.security.encryption.EncryptionAlgorithm;
import com.sample.security.encryption.EncryptionServiceFactory;
import com.sample.security.hashing.HashAlgorithm;
import com.sample.security.hashing.HashingServiceFactory;
import com.sample.model.mapper.UserMapper;
import com.sample.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.util.List;
import java.util.Set;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class UserServiceImpl implements UserService {

	private final UserRepository userRepository;
	private final UserMapper userMapper;
	private final HashingServiceFactory factory;
	private final EncryptionServiceFactory encfactory;
    private final GroupRepository groupRepository;
    private final PasswordEncoder pass;

	@Override
	@Transactional
	public UserResponseDTO createUser(UserCreateRequestDTO userDTO) throws Exception {
		// 1️⃣ Validate duplicate email
		if (userRepository.existsByEmailId(userDTO.getEmailId())) {
			throw new RuntimeException("Email already exists");
		}

		// 2️⃣ Validate duplicate username
		if (userRepository.existsByUserName(userDTO.getUserName())) {
			throw new RuntimeException("Username already exists");
		}

		// 3️⃣ Convert DTO → User Entity
		UserEntity userEntity = userMapper.toEntity(userDTO);

		// 4️⃣ HASH PASSWORD (IMPORTANT — do NOT store plain password)
		String hashedPassword = userDTO.getPassword();

		String salt = hashPassword(hashedPassword, SecurityUtil.generateSalt(), HashAlgorithm.MD5);

		Password password = Password.builder().hashedPassword(pass.encode(userDTO.getPassword()))
				.salt(salt).user(userEntity).build();

		userEntity.setPassword(password);

		// 5️⃣ Handle Addresses (if provided)
		if (userDTO.getAddresses() != null && !userDTO.getAddresses().isEmpty()) {

			List<Address> addressList = userDTO.getAddresses().stream().map(addressDTO -> {
				Address address = userMapper.toAddressEntity(addressDTO);
				address.setUser(userEntity);
				return address;
			}).toList();

			long primaryCount = addressList.stream().filter(Address::isPrimary).count();

			// ❌ Case 1: More than one primary → error
			if (primaryCount > 1) {
				throw new RuntimeException("Only one address can be primary");
			}

			// ✅ Case 2 & 3: No primary → auto assign
			if (primaryCount == 0) {

				if (addressList.size() == 1) {
					// Only one address → make it primary
					addressList.get(0).setPrimary(true);
				} else {
					// Multiple addresses → make first primary
					addressList.get(0).setPrimary(true);
				}
			}
			userEntity.setAddresses(addressList);
		}

		Group group = groupRepository.findByName("CEO")
		        .orElseThrow(() -> new RuntimeException("Group not found"));

		userEntity.setGroups(Set.of(group));
		// 6️⃣ Save user (cascade saves password + addresses)
		UserEntity savedUser = userRepository.save(userEntity);

		// 7️⃣ Return response
		return userMapper.toResponseDTO(savedUser);
	}

	public String hashPassword(String password, String salt, HashAlgorithm algorithm) {
		return factory.get(algorithm).hash(password, salt);
	}

	public boolean verifyPassword(String raw, String salt, String stored, HashAlgorithm algorithm) {
		return factory.get(algorithm).matches(raw, salt, stored);
	}

	public String encrypt(String data, String password,EncryptionAlgorithm algorithm) {
		return encfactory.get(algorithm).encrypt(data, password);
	}

	public String decrypt(String encrypted, String password,EncryptionAlgorithm algorithm) {
		return encfactory.get(algorithm).decrypt(encrypted, password);
	}
}