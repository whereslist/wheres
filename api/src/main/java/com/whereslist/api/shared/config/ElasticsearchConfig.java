package com.whereslist.api.shared.config;

import org.apache.http.conn.ssl.TrustAllStrategy;
import org.apache.http.ssl.SSLContextBuilder;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.elasticsearch.client.ClientConfiguration;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchConfiguration;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;

@Configuration
public class ElasticsearchConfig extends ElasticsearchConfiguration {

    @Override
    public ClientConfiguration clientConfiguration() {
        return ClientConfiguration.builder().connectedTo("localhost:9200")
                .usingSsl(buildSSLContext())
                .withBasicAuth("elastic", "Wjez2xeG1CBh1ymQUD3s").build();
    }

    private static SSLContext buildSSLContext() {
        try (InputStream caCertStream = ElasticsearchConfig.class.getResourceAsStream("/ca.crt")) {
            if (caCertStream == null) {
                throw new FileNotFoundException("Certificate file not found in classpath");
            }
            // Load the CA certificate
            CertificateFactory cf = CertificateFactory.getInstance("X.509");
            Certificate caCert = cf.generateCertificate(caCertStream);

            // Create a KeyStore containing the CA certificate
            KeyStore trustStore = KeyStore.getInstance(KeyStore.getDefaultType());
            trustStore.load(null, null);  // Initialize the KeyStore
            trustStore.setCertificateEntry("ca", caCert);

            // Create a TrustManager that trusts the CA in our KeyStore
            TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
            tmf.init(trustStore);

            // Initialize the SSLContext with the TrustManager
            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(null, tmf.getTrustManagers(), new SecureRandom());

            return sslContext;
        } catch (Exception e) {
            throw new RuntimeException("Failed to build SSLContext", e);
        }
    }

    private static String getCertificateFingerprint(Certificate cert) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256"); // ou "SHA-1", "MD5"
        byte[] fingerprint = md.digest(cert.getEncoded());

        // Converter o fingerprint para uma representação hexadecimal
        StringBuilder hexString = new StringBuilder();
        for (byte b : fingerprint) {
            hexString.append(String.format("%02X", b));
        }

        return hexString.toString();
    }

}