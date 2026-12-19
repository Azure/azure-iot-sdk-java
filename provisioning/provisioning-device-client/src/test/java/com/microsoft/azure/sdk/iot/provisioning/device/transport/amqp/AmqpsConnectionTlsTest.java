// Copyright (c) Microsoft. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

package com.microsoft.azure.sdk.iot.provisioning.device.transport.amqp;

import com.microsoft.azure.sdk.iot.provisioning.device.ProvisioningDeviceClient;
import com.microsoft.azure.sdk.iot.provisioning.device.ProvisioningDeviceClientTransportProtocol;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.exceptions.ProvisioningDeviceClientException;
import com.microsoft.azure.sdk.iot.provisioning.security.SecurityProviderSymmetricKey;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.asn1.x509.BasicConstraints;
import org.bouncycastle.asn1.x509.Extension;
import org.bouncycastle.asn1.x509.GeneralName;
import org.bouncycastle.asn1.x509.GeneralNames;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;
import org.junit.BeforeClass;
import org.junit.Test;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.TrustManagerFactory;
import java.io.DataInputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.net.BindException;
import java.net.InetSocketAddress;
import java.net.SocketTimeoutException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.cert.X509Certificate;
import java.util.Date;
import java.util.Set;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Verifies that AMQPS connections to the provisioning service validate the host name in the server certificate.
 */
public class AmqpsConnectionTlsTest
{
    private static final String HOST_NAME = "localhost";
    private static final int AMQPS_PORT = 5671;
    private static final int TIMEOUT_MILLISECONDS = 10000;
    private static final int CLIENT_TIMEOUT_SECONDS = 2;
    private static final int BIND_TIMEOUT_MILLISECONDS = 60000;
    private static final int BIND_RETRY_MILLISECONDS = 500;
    private static final String REACTOR_THREAD_NAME = "azure-iot-sdk-ReactorRunner";
    private static final String SYMMETRIC_KEY = "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=";
    private static final X500Name ISSUER = new X500Name("CN=Test CA");
    private static KeyPair issuerKeys;
    private static X509Certificate issuer;
    private static SSLContext trustedClientContext;

    @BeforeClass
    public static void createTestAuthority() throws Exception
    {
        issuerKeys = generateKeys();
        issuer = issueCertificate(issuerKeys, null);

        KeyStore trustStore = KeyStore.getInstance(KeyStore.getDefaultType());
        trustStore.load(null, null);
        trustStore.setCertificateEntry("issuer", issuer);
        TrustManagerFactory trustManagers = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        trustManagers.init(trustStore);
        trustedClientContext = SSLContext.getInstance("TLSv1.2");
        trustedClientContext.init(null, trustManagers.getTrustManagers(), null);
    }

    @Test
    public void acceptsTrustedCertificateForServiceName() throws Exception
    {
        assertTrue(handshake(HOST_NAME));
    }

    @Test
    public void rejectsTrustedCertificateForDifferentName() throws Exception
    {
        assertFalse(handshake("wrong.example"));
    }

    private static boolean handshake(String dnsName) throws Exception
    {
        try (SSLServerSocket server = listen(dnsName))
        {
            Set<Thread> existingThreads = Thread.getAllStackTraces().keySet();
            SecurityProviderSymmetricKey securityProvider = new SecurityProviderSymmetricKey(SYMMETRIC_KEY, SYMMETRIC_KEY, "registration")
            {
                @Override
                public SSLContext getSSLContext()
                {
                    return trustedClientContext;
                }
            };
            ProvisioningDeviceClient client = ProvisioningDeviceClient.create(
                HOST_NAME, "0ne00000000", ProvisioningDeviceClientTransportProtocol.AMQPS, securityProvider);
            FutureTask<Boolean> handshake = new FutureTask<>(() -> acceptConnection(server));
            new Thread(handshake, "AMQPS test listener").start();
            Exception clientError = null;
            try
            {
                client.registerDeviceSync(CLIENT_TIMEOUT_SECONDS);
            }
            catch (ProvisioningDeviceClientException e)
            {
                clientError = e;
            }
            finally
            {
                client.close();
            }

            // The listener closes before AMQP opens, so a client error alone does not imply TLS rejection.
            boolean accepted = handshake.get(TIMEOUT_MILLISECONDS, TimeUnit.MILLISECONDS);
            if (!accepted)
            {
                assertNotNull("The client must report a failed TLS handshake", clientError);
                // A rejected handshake fails the registration, which must release the AMQP reactor thread.
                assertReactorThreadsStop(existingThreads);
            }

            return accepted;
        }
    }

    // Another test in the same build may still hold the fixed AMQPS port for a few seconds.
    private static SSLServerSocket listen(String dnsName) throws Exception
    {
        SSLContext context = serverContext(dnsName);
        InetSocketAddress address = new InetSocketAddress(HOST_NAME, AMQPS_PORT);
        assertTrue(address.getAddress().isLoopbackAddress());
        long deadline = System.currentTimeMillis() + BIND_TIMEOUT_MILLISECONDS;
        while (true)
        {
            SSLServerSocket server = (SSLServerSocket) context.getServerSocketFactory().createServerSocket();
            server.setReuseAddress(true);
            server.setSoTimeout(TIMEOUT_MILLISECONDS);
            try
            {
                server.bind(address);
                return server;
            }
            catch (BindException portInUse)
            {
                server.close();
                if (System.currentTimeMillis() > deadline)
                {
                    throw portInUse;
                }

                Thread.sleep(BIND_RETRY_MILLISECONDS);
            }
        }
    }

    private static void assertReactorThreadsStop(Set<Thread> existingThreads) throws InterruptedException
    {
        long deadline = System.currentTimeMillis() + TIMEOUT_MILLISECONDS;
        for (Thread thread : Thread.getAllStackTraces().keySet())
        {
            if (!existingThreads.contains(thread) && thread.getName().contains(REACTOR_THREAD_NAME))
            {
                thread.join(Math.max(1, deadline - System.currentTimeMillis()));
                assertFalse("AMQP reactor thread still running after close: " + thread.getName(), thread.isAlive());
            }
        }
    }

    private static boolean acceptConnection(SSLServerSocket server) throws IOException
    {
        try (SSLSocket socket = (SSLSocket) server.accept())
        {
            socket.setSoTimeout(TIMEOUT_MILLISECONDS);
            try
            {
                socket.startHandshake();
            }
            catch (SocketTimeoutException stalled)
            {
                throw stalled;
            }
            catch (IOException rejected) // The client either sends an alert or resets the connection.
            {
                return false;
            }

            byte[] header = new byte[4];
            new DataInputStream(socket.getInputStream()).readFully(header);
            assertArrayEquals(new byte[] {'A', 'M', 'Q', 'P'}, header);
            return true;
        }
    }

    private static KeyPair generateKeys() throws Exception
    {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        return generator.generateKeyPair();
    }

    private static X509Certificate issueCertificate(KeyPair keys, String dnsName) throws Exception
    {
        boolean isAuthority = dnsName == null;
        long now = System.currentTimeMillis();
        JcaX509v3CertificateBuilder builder = new JcaX509v3CertificateBuilder(
            ISSUER, BigInteger.valueOf(now), new Date(now - TimeUnit.MINUTES.toMillis(1)),
            new Date(now + TimeUnit.DAYS.toMillis(1)), isAuthority ? ISSUER : new X500Name("CN=Test server"), keys.getPublic());
        builder.addExtension(Extension.basicConstraints, true, new BasicConstraints(isAuthority));
        if (!isAuthority)
        {
            builder.addExtension(Extension.subjectAlternativeName, false, new GeneralNames(new GeneralName(GeneralName.dNSName, dnsName)));
        }

        return new JcaX509CertificateConverter().getCertificate(
            builder.build(new JcaContentSignerBuilder("SHA256withRSA").build(issuerKeys.getPrivate())));
    }

    private static SSLContext serverContext(String dnsName) throws Exception
    {
        KeyPair keys = generateKeys();
        X509Certificate certificate = issueCertificate(keys, dnsName);
        KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
        keyStore.load(null, null);
        char[] password = new char[0];
        keyStore.setKeyEntry("server", keys.getPrivate(), password, new X509Certificate[] {certificate, issuer});
        KeyManagerFactory keyManagers = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        keyManagers.init(keyStore, password);
        SSLContext context = SSLContext.getInstance("TLSv1.2");
        context.init(keyManagers.getKeyManagers(), null, null);
        return context;
    }
}
