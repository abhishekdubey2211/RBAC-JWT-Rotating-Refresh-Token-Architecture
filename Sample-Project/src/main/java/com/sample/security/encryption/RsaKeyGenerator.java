package com.sample.security.encryption;

import java.security.*;
import java.util.Base64;

public final class RsaKeyGenerator {

//	private static final int KEY_SIZE = 3072;
	private static final int KEY_SIZE = 2048;
	private static final RsaGcmEncryptionService SERVICE = new RsaGcmEncryptionService();

	private RsaKeyGenerator() {
		// Utility class
	}

	public static void main(String[] args) throws Exception {

		// 1️⃣ Generate RSA Key Pair
		String passphrase = "AbhishekDubey221100"; // Set if you want deterministic key 
		KeyPair pair = generateKeyPair(passphrase);
		
		// 2️⃣ Convert to PEM format (for display / storage)
		String publicPem = toPem("PUBLIC KEY", pair.getPublic().getEncoded());
		String privatePem = toPem("PRIVATE KEY", pair.getPrivate().getEncoded());

		System.out.println("=== PUBLIC KEY ===");
		System.out.println(publicPem);

		System.out.println("=== PRIVATE KEY ===");
		System.out.println(privatePem);

		// 3️⃣ Extract clean Base64 (required by encryption service)
		String publicKeyBase64 = extractBase64(publicPem);
		String privateKeyBase64 = extractBase64(privatePem);

		// 4️⃣ Test Encryption / Decryption
		String original = "MySecurePassword@2026";

		String encrypted = SERVICE.encrypt(original, publicKeyBase64);
		String decrypted = SERVICE.decrypt(encrypted, privateKeyBase64);

		System.out.println("\n=== TEST RESULT ===");
		System.out.println("Original  : " + original);
		System.out.println("Encrypted : " + encrypted);
		System.out.println("Decrypted : " + decrypted);
		System.out.println("Match     : " + original.equals(decrypted));
	}

	public static KeyPair generateKeyPair(String passphrase) throws Exception {
		KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
		SecureRandom secureRandom;
		if (passphrase != null && !passphrase.isBlank()) {
			// ⚠ Deterministic generation reduces entropy — use only if required
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			byte[] seed = digest.digest(passphrase.getBytes());
			secureRandom = SecureRandom.getInstance("SHA1PRNG");
			secureRandom.setSeed(seed);
		} else {
			secureRandom = SecureRandom.getInstanceStrong();
		}

		generator.initialize(KEY_SIZE, secureRandom);
		return generator.generateKeyPair();
	}

	private static String toPem(String type, byte[] keyBytes) {
		String base64 = Base64.getEncoder().encodeToString(keyBytes).replaceAll("(.{64})", "$1\n");
		return "-----BEGIN " + type + "-----\n" + base64 + "\n-----END " + type + "-----";
	}

	/**
	 * Extracts raw Base64 key from PEM formatted key.
	 */
	private static String extractBase64(String pem) {
		return pem.replaceAll("-----BEGIN (.*)-----", "").replaceAll("-----END (.*)-----", "").replaceAll("\\s", "");
	}
}