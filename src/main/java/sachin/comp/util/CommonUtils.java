package sachin.comp.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;


public class CommonUtils {
    private static final SecureRandom SECURE_RANDOM =  new SecureRandom();
    public static String encryptSHA256Algo(String value) {
           byte[] hash = shaAlgo256(value);
            return HexFormat.of().formatHex(hash);
    }

    public static byte[] shaAlgo256(String value) {
        try {
        MessageDigest digest =
                MessageDigest.getInstance("SHA-256");

        return digest.digest(
                value.getBytes(StandardCharsets.UTF_8)
        );
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public static String generateSecret(int length) {

        byte[] bytes = new byte[length];

        SECURE_RANDOM.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }
}
