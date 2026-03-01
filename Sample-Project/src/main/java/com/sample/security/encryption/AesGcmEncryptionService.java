package com.sample.security.encryption;

import org.springframework.stereotype.Service;

import javax.crypto.*;
import javax.crypto.spec.*;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;

@Service
public class AesGcmEncryptionService implements EncryptionService {

	private static final String VERSION = "v1";

	private static final int SALT_LENGTH = 16; // 128-bit
	private static final int IV_LENGTH = 12; // 96-bit (GCM recommended)
	private static final int TAG_LENGTH = 128; // bits
	private static final int KEY_LENGTH = 256; // bits
	private static final int ITERATIONS = 150_000;
	private static final String CIPHER = "AES/GCM/NoPadding";
	private static final String KDF = "PBKDF2WithHmacSHA256";

	private final SecureRandom secureRandom = new SecureRandom();

	// =========================
	// Encrypt
	// =========================
	@Override
	public String encrypt(String plaintext, String password) {
		try {
			byte[] salt = randomBytes(SALT_LENGTH);
			byte[] iv = randomBytes(IV_LENGTH);
			SecretKey key = deriveKey(password, salt);
			Cipher cipher = Cipher.getInstance(CIPHER);
			cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH, iv));
			byte[] cipherText = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
			String payload = VERSION + ":" + Base64.getEncoder().encodeToString(salt) + ":"+ Base64.getEncoder().encodeToString(iv) + ":" + Base64.getEncoder().encodeToString(cipherText);
			return Base64.getEncoder().encodeToString(payload.getBytes(StandardCharsets.UTF_8));
		} catch (Exception e) {
			throw new IllegalStateException("Encryption failed", e);
		}
	}

	// =========================
	// Decrypt
	// =========================
	@Override
	public String decrypt(String encrypted, String password) {
		try {
			encrypted = new String(Base64.getDecoder().decode(encrypted), StandardCharsets.UTF_8);
			String[] parts = encrypted.split(":");
			if (parts.length != 4) {
				throw new IllegalArgumentException("Invalid encrypted format");
			}
			String version = parts[0];
			if (!VERSION.equals(version)) {
				throw new IllegalArgumentException("Unsupported version: " + version);
			}
			byte[] salt = Base64.getDecoder().decode(parts[1]);
			byte[] iv = Base64.getDecoder().decode(parts[2]);
			byte[] cipherText = Base64.getDecoder().decode(parts[3]);
			SecretKey key = deriveKey(password, salt);
			Cipher cipher = Cipher.getInstance(CIPHER);
			cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH, iv));
			byte[] plain = cipher.doFinal(cipherText);
			return new String(plain, StandardCharsets.UTF_8);
		} catch (AEADBadTagException e) {
			throw new IllegalArgumentException("Invalid password or corrupted data");
		} catch (Exception e) {
			throw new IllegalStateException("Decryption failed", e);
		}
	}

	// =========================
	// Key Derivation
	// =========================
	private SecretKey deriveKey(String password, byte[] salt) throws Exception {
		SecretKeyFactory factory = SecretKeyFactory.getInstance(KDF);
		KeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH);
		byte[] keyBytes = factory.generateSecret(spec).getEncoded();
		return new SecretKeySpec(keyBytes, "AES");
	}

	private byte[] randomBytes(int length) {
		byte[] bytes = new byte[length];
		secureRandom.nextBytes(bytes);
		return bytes;
	}

	@Override
	public EncryptionAlgorithm getAlgorithm() {
		return EncryptionAlgorithm.AES_GCM;
	}
}


//const ITERATIONS = 150000;
//const SALT_LENGTH = 16; // 128-bit
//const IV_LENGTH = 12;   // 96-bit
//const KEY_LENGTH = 256; // bits
//
//// ===============================
//// Utilities
//// ===============================
//const encoder = new TextEncoder();
//const decoder = new TextDecoder();
//
//function toBase64(bytes) {
//    return btoa(String.fromCharCode(...bytes));
//}
//
//function fromBase64(base64) {
//    return Uint8Array.from(atob(base64), c => c.charCodeAt(0));
//}
//
//function randomBytes(length) {
//    const array = new Uint8Array(length);
//    crypto.getRandomValues(array);
//    return array;
//}
//
//// ===============================
//// Key Derivation (PBKDF2 SHA-256)
//// ===============================
//async function deriveKey(password, salt) {
//    const keyMaterial = await crypto.subtle.importKey(
//        "raw",
//        encoder.encode(password),
//        "PBKDF2",
//        false,
//        ["deriveKey"]
//    );
//
//    return crypto.subtle.deriveKey(
//        {
//            name: "PBKDF2",
//            salt: salt,
//            iterations: ITERATIONS,
//            hash: "SHA-256"
//        },
//        keyMaterial,
//        {
//            name: "AES-GCM",
//            length: KEY_LENGTH
//        },
//        false,
//        ["encrypt", "decrypt"]
//    );
//}
//
//// ===============================
//// Encrypt
//// ===============================
//async function encrypt(plaintext, password) {
//    const salt = randomBytes(SALT_LENGTH);
//    const iv = randomBytes(IV_LENGTH);
//    const key = await deriveKey(password, salt);
//
//    const cipherBuffer = await crypto.subtle.encrypt(
//        {
//            name: "AES-GCM",
//            iv: iv,
//            tagLength: 128
//        },
//        key,
//        encoder.encode(plaintext)
//    );
//
//    const cipherBytes = new Uint8Array(cipherBuffer);
//
//    const payload =
//        toBase64(salt) + ":" +
//        toBase64(iv) + ":" +
//        toBase64(cipherBytes);
//
//    return btoa(payload);
//}
//
//// ===============================
//// Decrypt
//// ===============================
//async function decrypt(encrypted, password) {
//    const decoded = atob(encrypted);
//    const parts = decoded.split(":");
//
//    if (parts.length !== 3) {
//        throw new Error("Invalid encrypted format");
//    }
//
//    const salt = fromBase64(parts[0]);
//    const iv = fromBase64(parts[1]);
//    const cipherBytes = fromBase64(parts[2]);
//
//    const key = await deriveKey(password, salt);
//
//    const plainBuffer = await crypto.subtle.decrypt(
//        {
//            name: "AES-GCM",
//            iv: iv,
//            tagLength: 128
//        },
//        key,
//        cipherBytes
//    );
//
//    return decoder.decode(plainBuffer);
//}
//
//// ===============================
//// Test
//// ===============================
//(async () => {
//    const plaintext = "9769078266";
//    const password = "StrongMasterPassword@2026";
//
//    const encrypted = await encrypt(plaintext, password);
//    const decrypted = await decrypt(encrypted, password);
//
//    console.log("Encrypted:", encrypted);
//    console.log("Decrypted:", decrypted);
//    console.log("Match:", plaintext === decrypted);
//})();