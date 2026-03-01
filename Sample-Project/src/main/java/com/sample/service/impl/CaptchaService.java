package com.sample.service.impl;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import javax.imageio.ImageIO;

import org.springframework.stereotype.Service;

import com.sample.model.dto.CaptchaResponse;

@Service
public class CaptchaService {

	private static final int WIDTH = 155;
	private static final int HEIGHT = 40;
	private static final String CHAR_SET = "125698745631";
	private static final long CAPTCHA_TTL_MS = 2 * 60 * 1000; // 2 minutes

	private final Map<String, CaptchaSession> captchaStore = new ConcurrentHashMap<>();

	public CaptchaResponse generateCaptcha(boolean dotted) throws IOException {
		String text = generateCaptchaText(6);
		String token = UUID.randomUUID().toString();
		String image = generateImage(text, dotted);
		captchaStore.put(token, new CaptchaSession(hash(text), System.currentTimeMillis() + CAPTCHA_TTL_MS));
		return new CaptchaResponse(token, "data:image/png;base64,"+image);
	}

	public void validateCaptcha(String token, String inputText) {

		CaptchaSession session = captchaStore.get(token);

		if (session == null)
			throw new RuntimeException("CAPTCHA_NOT_FOUND");

		if (System.currentTimeMillis() > session.expiry()) {
			captchaStore.remove(token);
			throw new RuntimeException("CAPTCHA_EXPIRED");
		}

		if (!session.hash().equals(hash(inputText))) {
			throw new RuntimeException("CAPTCHA_INVALID");
		}

		// Remove after success (one-time use)
		captchaStore.remove(token);
	}

	private String generateCaptchaText(int length) {
		SecureRandom random = new SecureRandom();
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < length; i++)
			sb.append(CHAR_SET.charAt(random.nextInt(CHAR_SET.length())));
		return sb.toString();
	}

	private String generateImage(String text, boolean dotted) throws IOException {

		BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = image.createGraphics();

		g.setColor(new Color(232, 236, 238));
		g.fillRect(0, 0, WIDTH, HEIGHT);

		g.setFont(new Font("Arial", Font.BOLD, 24));
		SecureRandom random = new SecureRandom();

		for (int i = 0; i < text.length(); i++) {
			g.setColor(new Color(37, 110, 255));
			g.drawString(String.valueOf(text.charAt(i)), 20 + i * 20, 30 + random.nextInt(5));
		}

		if (dotted) {
			for (int i = 0; i < 18; i++) {
				g.setColor(new Color(random.nextInt(255), random.nextInt(255), random.nextInt(255)));
				g.fillOval(random.nextInt(WIDTH), random.nextInt(HEIGHT), 2, 2);
				if(i < 5) {
				g.drawLine(random.nextInt(WIDTH), random.nextInt(HEIGHT), random.nextInt(WIDTH),
						random.nextInt(HEIGHT));
			}}
		} else {
			for (int i = 0; i < 4; i++) {
				g.setColor(new Color(random.nextInt(200), random.nextInt(200), random.nextInt(200)));
				g.drawLine(random.nextInt(WIDTH), random.nextInt(HEIGHT), random.nextInt(WIDTH),
						random.nextInt(HEIGHT));
			}
		}

		g.dispose();

		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		ImageIO.write(image, "png", baos);

		return Base64.getEncoder().encodeToString(baos.toByteArray());
	}

	public String hash(String rawToken) {
		MessageDigest digest;
		try {
			digest = MessageDigest.getInstance("SHA-256");
			String saltedInput = rawToken;
			byte[] hashedBytes = digest.digest(saltedInput.getBytes(StandardCharsets.UTF_8));
			return Base64.getEncoder().encodeToString(hashedBytes);
		} catch (NoSuchAlgorithmException e) {
			e.printStackTrace();
		}
		return null;
	}

	private record CaptchaSession(String hash, long expiry) {
	}
}