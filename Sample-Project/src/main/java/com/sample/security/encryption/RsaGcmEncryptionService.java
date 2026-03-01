package com.sample.security.encryption;

import org.springframework.stereotype.Service;

import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.Base64;

@Service
public class RsaGcmEncryptionService implements EncryptionService {

    private static final String VERSION = "v1";
    private static final int AES_KEY_SIZE = 256;
    private static final int IV_LENGTH = 12;
    private static final int TAG_LENGTH = 128;

    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public EncryptionAlgorithm getAlgorithm() {
        return EncryptionAlgorithm.RSA_GCM;
    }

    @Override
    public String encrypt(String plaintext, String base64PublicKey) {

        try {
            // 1️⃣ Generate AES key
            KeyGenerator keyGen = KeyGenerator.getInstance("AES");
            keyGen.init(AES_KEY_SIZE);
            SecretKey aesKey = keyGen.generateKey();

            // 2️⃣ Encrypt data with AES-GCM
            byte[] iv = new byte[IV_LENGTH];
            secureRandom.nextBytes(iv);

            Cipher aesCipher = Cipher.getInstance("AES/GCM/NoPadding");
            aesCipher.init(Cipher.ENCRYPT_MODE, aesKey,
                    new GCMParameterSpec(TAG_LENGTH, iv));

            byte[] cipherText = aesCipher.doFinal(
                    plaintext.getBytes(StandardCharsets.UTF_8)
            );

            // 3️⃣ Encrypt AES key with RSA public key
            PublicKey publicKey = loadPublicKey(base64PublicKey);

            Cipher rsaCipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
            rsaCipher.init(Cipher.ENCRYPT_MODE, publicKey);

            byte[] encryptedKey = rsaCipher.doFinal(aesKey.getEncoded());

            return VERSION + ":" +
                    Base64.getEncoder().encodeToString(encryptedKey) + ":" +
                    Base64.getEncoder().encodeToString(iv) + ":" +
                    Base64.getEncoder().encodeToString(cipherText);

        } catch (Exception e) {
            throw new IllegalStateException("RSA-GCM encryption failed", e);
        }
    }

    @Override
    public String decrypt(String encrypted, String base64PrivateKey) {

        try {
            String[] parts = encrypted.split(":");

            byte[] encryptedKey = Base64.getDecoder().decode(parts[1]);
            byte[] iv = Base64.getDecoder().decode(parts[2]);
            byte[] cipherText = Base64.getDecoder().decode(parts[3]);

            // 1️⃣ Decrypt AES key
            PrivateKey privateKey = loadPrivateKey(base64PrivateKey);

            Cipher rsaCipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
            rsaCipher.init(Cipher.DECRYPT_MODE, privateKey);

            byte[] aesKeyBytes = rsaCipher.doFinal(encryptedKey);
            SecretKey aesKey = new SecretKeySpec(aesKeyBytes, "AES");

            // 2️⃣ Decrypt data
            Cipher aesCipher = Cipher.getInstance("AES/GCM/NoPadding");
            aesCipher.init(Cipher.DECRYPT_MODE, aesKey,
                    new GCMParameterSpec(TAG_LENGTH, iv));

            byte[] plain = aesCipher.doFinal(cipherText);

            return new String(plain, StandardCharsets.UTF_8);

        } catch (AEADBadTagException e) {
            throw new IllegalArgumentException("Invalid key or corrupted data");
        } catch (Exception e) {
            throw new IllegalStateException("RSA-GCM decryption failed", e);
        }
    }

    private PublicKey loadPublicKey(String base64) throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(base64);
        return KeyFactory.getInstance("RSA")
                .generatePublic(new java.security.spec.X509EncodedKeySpec(keyBytes));
    }

    private PrivateKey loadPrivateKey(String base64) throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(base64);
        return KeyFactory.getInstance("RSA")
                .generatePrivate(new java.security.spec.PKCS8EncodedKeySpec(keyBytes));
    }
}