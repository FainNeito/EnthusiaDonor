package com.enthusia.donors.glorious;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.*;
import java.security.spec.X509EncodedKeySpec;
import java.util.*;

/** The reviewer controls the private key. Neither the trust anchor nor signatures come from SQL. */
public final class AccountApprovals {
    private final Path directory;
    private final UUID reviewer;
    private final PublicKey key;

    private AccountApprovals(Path directory, UUID reviewer, PublicKey key) {
        this.directory = directory;
        this.reviewer = reviewer;
        this.key = key;
    }

    public static AccountApprovals load(Path directory) throws IOException, GeneralSecurityException {
        String[] fields = read(directory.resolve("reviewer.pub")).split(" ", -1);
        if (fields.length != 2) throw new IOException("Invalid Glorious reviewer file");
        UUID reviewer = UUID.fromString(fields[0]);
        if (!reviewer.toString().equals(fields[0]) || reviewer.equals(new UUID(0, 0)))
            throw new IOException("Invalid Glorious reviewer UUID");
        var spec = new X509EncodedKeySpec(Base64.getDecoder().decode(fields[1]));
        PublicKey key = KeyFactory.getInstance("Ed25519").generatePublic(spec);
        return new AccountApprovals(directory, reviewer, key);
    }

    private static String read(Path file) throws IOException {
        if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS) || Files.size(file) > 512)
            throw new IOException("Missing or invalid Glorious approval file");
        return Files.readString(file, StandardCharsets.US_ASCII).strip();
    }

    public boolean accepts(String source, UUID store, UUID minecraft, UUID signer, String digest) {
        if (!reviewer.equals(signer) || signer.equals(store) || signer.equals(minecraft)
                || !source.matches("[a-z0-9_.-]{1,64}") || !digest.matches("[0-9a-f]{64}")) return false;
        try {
            byte[] signature = Base64.getDecoder().decode(read(directory.resolve(store + ".sig")));
            Signature verifier = Signature.getInstance("Ed25519");
            verifier.initVerify(key);
            verifier.update(("glorious-account-v1\n" + source + "\n" + store + "\n" + minecraft
                    + "\n" + signer + "\n" + digest + "\n").getBytes(StandardCharsets.US_ASCII));
            return verifier.verify(signature);
        } catch (IOException | GeneralSecurityException | IllegalArgumentException invalid) {
            return false;
        }
    }
}
