import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.*;
import java.util.*;

/** Run locally with Java 21+. Never install this tool or its keystore on the publisher. */
public final class SignGlorious {
    private static UUID uuid(String text) {
        UUID id = UUID.fromString(text);
        if (!id.toString().equals(text) || id.equals(new UUID(0, 0)))
            throw new IllegalArgumentException("Use a canonical nonzero UUID");
        return id;
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 7 || !"approve".equals(args[0]))
            throw new IllegalArgumentException("approve <keystore> <reviewer> <source> <store> <minecraft> <final-evidence-file>");
        UUID reviewer = uuid(args[2]), store = uuid(args[4]), player = uuid(args[5]);
        String source = args[3];
        if (!source.matches("[a-z0-9_.-]{1,64}") || reviewer.equals(store) || reviewer.equals(player))
            throw new IllegalArgumentException("Invalid source or self-approval");
        Path evidence = Path.of(args[6]);
        if (!Files.isRegularFile(evidence) || Files.size(evidence) == 0 || Files.size(evidence) > 1048576)
            throw new IllegalArgumentException("Provide a finalized review record of 1 byte to 1 MiB");
        String digest = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(evidence)));
        var console = System.console();
        if (console == null) throw new IllegalStateException("Run in a private interactive terminal");
        console.printf("Review %s on %s for Minecraft %s%nEvidence SHA-256 %s%n", store, source, player, digest);
        if (!"VERIFIED".equals(console.readLine("Type VERIFIED only after independent ownership verification: ")))
            throw new IllegalArgumentException("Approval cancelled");
        char[] password = console.readPassword("Local PKCS12 password: ");
        if (password == null || password.length == 0) throw new IllegalArgumentException("Password required");
        sign(Path.of(args[1]), password, reviewer, source, store, player, digest);
        console.printf("Signed. SQL parameter order: %s %s %s %s %s%n", source, store, player, reviewer, digest);
    }

    static void sign(Path keystore, char[] password, UUID reviewer, String source, UUID store, UUID player,
                     String digest) throws Exception {
        KeyStore vault = KeyStore.getInstance("PKCS12");
        Signature signature = Signature.getInstance("Ed25519");
        try (var input = Files.newInputStream(keystore)) {
            vault.load(input, password);
            signature.initSign((PrivateKey) vault.getKey("glorious", password));
        } finally {
            Arrays.fill(password, '\0');
        }
        String anchor = reviewer + " " + Base64.getEncoder().encodeToString(vault.getCertificate("glorious").getPublicKey().getEncoded());
        Path folder = Path.of("glorious-approvals");
        Files.createDirectories(folder);
        Path pub = folder.resolve("reviewer.pub");
        if (!Files.exists(pub)) Files.writeString(pub, anchor, StandardOpenOption.CREATE_NEW);
        if (!Files.readString(pub).strip().equals(anchor)) throw new IllegalStateException("Different reviewer already pinned");
        signature.update(("glorious-account-v1\n" + source + "\n" + store + "\n" + player
                + "\n" + reviewer + "\n" + digest + "\n").getBytes(StandardCharsets.US_ASCII));
        Files.writeString(folder.resolve(store + ".sig"), Base64.getEncoder().encodeToString(signature.sign()), StandardOpenOption.CREATE_NEW);
    }
}
