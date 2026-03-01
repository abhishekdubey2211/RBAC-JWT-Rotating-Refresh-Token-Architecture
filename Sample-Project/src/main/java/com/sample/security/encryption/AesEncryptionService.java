package com.sample.security.encryption;

import org.springframework.stereotype.Service;

import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

@Service
public class AesEncryptionService implements EncryptionService {

	private static final int IV_LENGTH = 12;
	private static final int TAG_LENGTH = 128;
	private static final String CIPHER = "AES/GCM/NoPadding";

	private final SecureRandom secureRandom = new SecureRandom();

	@Override
	public EncryptionAlgorithm getAlgorithm() {
		return EncryptionAlgorithm.AES;
	}

	@Override
	public String encrypt(String plaintext, String base64Key) {
		try {
			byte[] keyBytes = Base64.getDecoder().decode(base64Key);
			SecretKey key = new javax.crypto.spec.SecretKeySpec(keyBytes, "AES");
			byte[] iv = new byte[IV_LENGTH];
			secureRandom.nextBytes(iv);
			Cipher cipher = Cipher.getInstance(CIPHER);
			cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH, iv));
			byte[] cipherText = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
			return Base64.getEncoder().encodeToString(iv) + ":" + Base64.getEncoder().encodeToString(cipherText);
		} catch (Exception e) {
			throw new IllegalStateException("AES encryption failed", e);
		}
	}

	@Override
	public String decrypt(String encrypted, String base64Key) {
		try {
			String[] parts = encrypted.split(":");
			byte[] iv = Base64.getDecoder().decode(parts[0]);
			byte[] cipherText = Base64.getDecoder().decode(parts[1]);
			byte[] keyBytes = Base64.getDecoder().decode(base64Key);
			SecretKey key = new javax.crypto.spec.SecretKeySpec(keyBytes, "AES");
			Cipher cipher = Cipher.getInstance(CIPHER);
			cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH, iv));
			byte[] plain = cipher.doFinal(cipherText);
			return new String(plain, StandardCharsets.UTF_8);
		} catch (AEADBadTagException e) {
			throw new IllegalArgumentException("Invalid key or corrupted data");
		} catch (Exception e) {
			throw new IllegalStateException("AES decryption failed", e);
		}
	}
}