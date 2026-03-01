package com.sample.security;

import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.spec.KeySpec;
import java.util.Base64;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

public final class SecurityUtil {

	// =============================
	// PASSWORD ENCODERS
	// =============================

	private static final PasswordEncoder ARGON2_ENCODER = new Argon2PasswordEncoder(
			16, // salt length
			32, // hash length
			1, // parallelism
			65536, // memory (64MB)
			3 // iterations
	);

	private static final PasswordEncoder BCRYPT_ENCODER = new BCryptPasswordEncoder();

	private SecurityUtil() {
		// utility class
	}

	// =============================
	// ARGON2
	// =============================

	public static String hashWithArgon2(String rawPassword) {
		return ARGON2_ENCODER.encode(rawPassword);
	}

	public static boolean matchesArgon2(String rawPassword, String encodedPassword) {
		return ARGON2_ENCODER.matches(rawPassword, encodedPassword);
	}

	// =============================
	// BCRYPT
	// =============================

	public static String hashWithBCrypt(String rawPassword) {
		return BCRYPT_ENCODER.encode(rawPassword);
	}

	public static boolean matchesBCrypt(String rawPassword, String encodedPassword) {
		return BCRYPT_ENCODER.matches(rawPassword, encodedPassword);
	}

	// =============================
	// MD5 (⚠️ NOT RECOMMENDED)
	// =============================

	public static String hashWithMD5(String input) {
		try {
			MessageDigest md = MessageDigest.getInstance("MD5");
			byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
			return bytesToHex(digest);
		} catch (NoSuchAlgorithmException e) {
			throw new RuntimeException("MD5 algorithm not found", e);
		}
	}

	public static boolean matchesMD5(String raw, String hashed) {
		return hashWithMD5(raw).equalsIgnoreCase(hashed);
	}

	public static String bytesToHex(byte[] bytes) {
		StringBuilder hex = new StringBuilder();
		for (byte b : bytes) {
			hex.append(String.format("%02x", b));
		}
		return hex.toString();
	}
    private static final int KEY_LENGTH = 256;
    private static final int ITERATIONS = 100_000;
    private static final int IV_LENGTH = 12;     // GCM standard
    private static final int TAG_LENGTH = 128;   // Authentication tag

    // ============================
    // Encrypt
    // ============================
    public static String AES_ENCRYPT(String plaintext, String password) throws Exception {

        byte[] salt = generateRandom(16);
        byte[] iv = generateRandom(IV_LENGTH);

        SecretKey key = deriveKey(password, salt);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH, iv));

        byte[] cipherText = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));

        // Combine salt + iv + ciphertext
        ByteBuffer buffer = ByteBuffer.allocate(4 + salt.length + iv.length + cipherText.length);
        buffer.putInt(salt.length);
        buffer.put(salt);
        buffer.put(iv);
        buffer.put(cipherText);

        return Base64.getEncoder().encodeToString(buffer.array());
    }

    // ============================
    // Decrypt
    // ============================
    public static String AES_DECRYPY(String encrypted, String password) throws Exception {

        byte[] input = Base64.getDecoder().decode(encrypted);
        ByteBuffer buffer = ByteBuffer.wrap(input);

        int saltLength = buffer.getInt();
        byte[] salt = new byte[saltLength];
        buffer.get(salt);

        byte[] iv = new byte[IV_LENGTH];
        buffer.get(iv);

        byte[] cipherText = new byte[buffer.remaining()];
        buffer.get(cipherText);

        SecretKey key = deriveKey(password, salt);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH, iv));

        byte[] plain = cipher.doFinal(cipherText);
        return new String(plain, StandardCharsets.UTF_8);
    }

    // ============================
    // Key derivation
    // ============================
    private static SecretKey deriveKey(String password, byte[] salt) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH);
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        return new SecretKeySpec(factory.generateSecret(spec).getEncoded(), "AES");
    }

    private static byte[] generateRandom(int length) {
        byte[] bytes = new byte[length];
        new SecureRandom().nextBytes(bytes);
        return bytes;
    }

    public static String generateSalt() {
        byte[] salt = new byte[16]; // 128-bit salt
        SecureRandom secureRandom = new SecureRandom();
        secureRandom.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    public static void main(String[] args) {
        try {
            String secretText = "MySuperSecretPassword123!";
            String masterPassword = "StrongMasterKey@2025";

            System.out.println("Original  : " + secretText);

            // Encrypt
            String encrypted = SecurityUtil.AES_ENCRYPT(secretText, masterPassword);
            System.out.println("Encrypted : " + encrypted);

            // Decrypt
            String decrypted = SecurityUtil.AES_DECRYPY("AAAAEGbEWuq8MVzv79kkDJoxS6Fqbvzqgs7A0wA2E6ULkjXT9J0HN7jg+A7onQyVcUxCd67Qo57ZTw==", "USR-1766692639938$$$$20251226012719938");
            System.out.println("Decrypted : " + decrypted);

            // Verify
            System.out.println("Match     : " + secretText.equals(decrypted));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


}
