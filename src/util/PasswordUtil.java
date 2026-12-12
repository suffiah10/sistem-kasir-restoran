
package util;

import java.security.SecureRandom;
import java.security.MessageDigest;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordUtil {

    private static final int ITERASI = 600000;

    private static byte[] hash(String password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(), salt, ITERASI, 256);

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256");

            return factory.generateSecret(spec).getEncoded();

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Gagal memproses password", e);
        } finally {
            spec.clearPassword();
        }
    }

    public static String hashPassword(String password) {

        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        byte[] hasil = hash(password, salt);

        return Base64.getEncoder().encodeToString(salt)
                + ":" +
                Base64.getEncoder().encodeToString(hasil);
    }

    public static boolean verifikasiPassword(
            String password, String passwordHash) {

        if (passwordHash == null) {
            return false;
        }

        String[] bagian = passwordHash.split(":");

        if (bagian.length != 2) {
            return false;
        }

        try {
            byte[] salt = Base64.getDecoder()
                    .decode(bagian[0]);

            byte[] hashLama = Base64.getDecoder()
                    .decode(bagian[1]);

            byte[] hashBaru = hash(password, salt);

            return MessageDigest.isEqual(hashLama, hashBaru);

        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
