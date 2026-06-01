package org.eclipse.edc.datagora.runtime;

import org.eclipse.edc.runtime.metamodel.annotation.Inject;
import org.eclipse.edc.spi.security.Vault;
import org.eclipse.edc.spi.system.ServiceExtension;
import org.eclipse.edc.spi.system.ServiceExtensionContext;

import java.security.GeneralSecurityException;
import java.security.KeyPairGenerator;
import java.security.spec.ECGenParameterSpec;
import java.util.Base64;

public class SeedStsKeysExtension implements ServiceExtension {
    private static final String STS_PRIVATE_KEY_ALIAS = "edc.iam.sts.privatekey.alias";
    private static final String STS_PUBLIC_KEY_ID = "edc.iam.sts.publickey.id";
    private static final String DEFAULT_PRIVATE_KEY_ALIAS = "shared-private-key";
    private static final String DEFAULT_PUBLIC_KEY_ID = "shared-key";

    @Inject
    private Vault vault;

    @Override
    public void initialize(ServiceExtensionContext context) {
        var privateKeyAlias = context.getSetting(STS_PRIVATE_KEY_ALIAS, DEFAULT_PRIVATE_KEY_ALIAS);
        var publicKeyId = context.getSetting(STS_PUBLIC_KEY_ID, DEFAULT_PUBLIC_KEY_ID);

        if (hasText(vault.resolveSecret(privateKeyAlias))
                && hasText(vault.resolveSecret(publicKeyId))) {
            return;
        }

        try {
            var keyPair = generateKeyPair();
            vault.storeSecret(privateKeyAlias, toPem("PRIVATE KEY", keyPair.getPrivate().getEncoded()));
            vault.storeSecret(publicKeyId, toPem("PUBLIC KEY", keyPair.getPublic().getEncoded()));
            context.getMonitor().warning("Seeded generated Datagora transitional STS keys into the federated catalog vault.");
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Failed to generate Datagora transitional STS keys", e);
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private java.security.KeyPair generateKeyPair() throws GeneralSecurityException {
        var generator = KeyPairGenerator.getInstance("EC");
        generator.initialize(new ECGenParameterSpec("secp256r1"));
        return generator.generateKeyPair();
    }

    private String toPem(String type, byte[] encoded) {
        var base64 = Base64.getMimeEncoder(64, new byte[]{ '\n' }).encodeToString(encoded);
        return "-----BEGIN " + type + "-----\n"
                + base64
                + "\n-----END " + type + "-----\n";
    }
}
