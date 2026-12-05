
package ca.campusbank.atm.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public class PinHasher {

	public static String sha256(String pin) {

		try {
			MessageDigest md = MessageDigest.getInstance("SHA-256");

			byte[] hashed = md.digest(pin.getBytes(StandardCharsets.UTF_8));

			return HexFormat.of().formatHex(hashed);

		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}
}
