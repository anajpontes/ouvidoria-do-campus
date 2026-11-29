package br.com.senac.ouvidoria.service;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class FollowUpCodeService {

    private static final String DERIVATION_LABEL = "ouvidoria-follow-up-code-key-v1";
    private static final String CODE_LABEL = "ouvidoria-follow-up-code-v1:";
    private static final int ACCESS_CODE_BYTES = 16;

    private final byte[] codeKey;

    public FollowUpCodeService(
            @Value("${app.crypto.follow-up-email-key}") String encodedMasterKey) {
        byte[] masterKey;
        try {
            masterKey = Base64.getDecoder().decode(encodedMasterKey);
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException(
                    "The follow-up code key must be Base64 encoded.", exception);
        }
        if (masterKey.length != 32) {
            throw new IllegalStateException(
                    "The follow-up code key must decode to 32 bytes.");
        }
        codeKey = hmac(masterKey, DERIVATION_LABEL.getBytes(StandardCharsets.UTF_8));
    }

    public String generate(String protocol) {
        if (protocol == null || protocol.isBlank()) {
            throw new IllegalArgumentException("The report protocol must not be blank.");
        }

        return encode(Arrays.copyOf(digest(protocol), ACCESS_CODE_BYTES));
    }

    public boolean matches(String protocol, String submittedCode) {
        if (protocol == null || protocol.isBlank()
                || submittedCode == null || submittedCode.isBlank()) {
            return false;
        }

        byte[] digest = digest(protocol);
        byte[] expected = encode(Arrays.copyOf(digest, ACCESS_CODE_BYTES))
                .getBytes(StandardCharsets.US_ASCII);
        byte[] legacyExpected = encode(digest).getBytes(StandardCharsets.US_ASCII);
        byte[] submitted = submittedCode.getBytes(StandardCharsets.US_ASCII);
        return MessageDigest.isEqual(expected, submitted)
                | MessageDigest.isEqual(legacyExpected, submitted);
    }

    private byte[] digest(String protocol) {
        if (protocol == null || protocol.isBlank()) {
            throw new IllegalArgumentException("The report protocol must not be blank.");
        }

        byte[] value = (CODE_LABEL + protocol).getBytes(StandardCharsets.UTF_8);
        return hmac(codeKey, value);
    }

    private static String encode(byte[] value) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(value);
    }

    private static byte[] hmac(byte[] key, byte[] value) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key, "HmacSHA256"));
            return mac.doFinal(value);
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Could not generate the follow-up code.", exception);
        }
    }
}
