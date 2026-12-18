// Copyright (c) Microsoft. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

package com.microsoft.azure.sdk.iot.device.auth;

import org.mockito.MockedStatic;
import org.mockito.InOrder;
import org.junit.Test;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.security.KeyManagementException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Collection;

import static junit.framework.TestCase.assertEquals;
import static junit.framework.TestCase.assertNotNull;
import static org.junit.Assert.assertArrayEquals;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

public class IotHubSSLContextTest
{
    SSLContext mockSSLContext = mock(SSLContext.class);

    CertificateFactory mockCertificateFactory = mock(CertificateFactory.class);

    KeyStore mockKeyStore = mock(KeyStore.class);

    X509Certificate mockCertificate = mock(X509Certificate.class);

    TrustManagerFactory mockTrustManagerFactory = mock(TrustManagerFactory.class);

    private String DIGICERT_GLOBAL_ROOT_G2_PUBLIC_CERTIFICATE =
        "-----BEGIN CERTIFICATE-----\n" +
        "MIIDjjCCAnagAwIBAgIQAzrx5qcRqaC7KGSxHQn65TANBgkqhkiG9w0BAQsFADBh\n" +
        "MQswCQYDVQQGEwJVUzEVMBMGA1UEChMMRGlnaUNlcnQgSW5jMRkwFwYDVQQLExB3\n" +
        "d3cuZGlnaWNlcnQuY29tMSAwHgYDVQQDExdEaWdpQ2VydCBHbG9iYWwgUm9vdCBH\n" +
        "MjAeFw0xMzA4MDExMjAwMDBaFw0zODAxMTUxMjAwMDBaMGExCzAJBgNVBAYTAlVT\n" +
        "MRUwEwYDVQQKEwxEaWdpQ2VydCBJbmMxGTAXBgNVBAsTEHd3dy5kaWdpY2VydC5j\n" +
        "b20xIDAeBgNVBAMTF0RpZ2lDZXJ0IEdsb2JhbCBSb290IEcyMIIBIjANBgkqhkiG\n" +
        "9w0BAQEFAAOCAQ8AMIIBCgKCAQEAuzfNNNx7a8myaJCtSnX/RrohCgiN9RlUyfuI\n" +
        "2/Ou8jqJkTx65qsGGmvPrC3oXgkkRLpimn7Wo6h+4FR1IAWsULecYxpsMNzaHxmx\n" +
        "1x7e/dfgy5SDN67sH0NO3Xss0r0upS/kqbitOtSZpLYl6ZtrAGCSYP9PIUkY92eQ\n" +
        "q2EGnI/yuum06ZIya7XzV+hdG82MHauVBJVJ8zUtluNJbd134/tJS7SsVQepj5Wz\n" +
        "tCO7TG1F8PapspUwtP1MVYwnSlcUfIKdzXOS0xZKBgyMUNGPHgm+F6HmIcr9g+UQ\n" +
        "vIOlCsRnKPZzFBQ9RnbDhxSJITRNrw9FDKZJobq7nMWxM4MphQIDAQABo0IwQDAP\n" +
        "BgNVHRMBAf8EBTADAQH/MA4GA1UdDwEB/wQEAwIBhjAdBgNVHQ4EFgQUTiJUIBiV\n" +
        "5uNu5g/6+rkS7QYXjzkwDQYJKoZIhvcNAQELBQADggEBAGBnKJRvDkhj6zHd6mcY\n" +
        "1Yl9PMWLSn/pvtsrF9+wX3N3KjITOYFnQoQj8kVnNeyIv/iPsGEMNKSuIEyExtv4\n" +
        "NeF22d+mQrvHRAiGfzZ0JFrabA0UWTW98kndth/Jsw1HKj2ZL7tcu7XUIOGZX1NG\n" +
        "Fdtom/DzMNU+MeKNhJ7jitralj41E6Vf8PlwUHBHQRFXGU7Aj64GxJUTFy8bJZ91\n" +
        "8rGOmaFvE7FBcf6IKshPECBV1/MUReXgRPTqh5Uykw7+U0b6LJ3/iyK5S9kJRaTe\n" +
        "pLiaWN0bfVKfjllDiIGknibVb63dDcY3fe0Dkhvld1927jyNxF1WW6LZZm6zNTfl\n" +
        "MrY=\n" +
        "-----END CERTIFICATE-----\n";

    @Test
    public void defaultConstructor() throws NoSuchAlgorithmException, KeyManagementException
    {
        try (MockedStatic<SSLContext> contexts = mockStatic(SSLContext.class))
        {
            contexts.when(() -> SSLContext.getInstance("TLSv1.2")).thenReturn(mockSSLContext);
            new IotHubSSLContext();
            contexts.verify(() -> SSLContext.getInstance("TLSv1.2"));
            verify(mockSSLContext).init(isNull(), isNull(), any(SecureRandom.class));
        }
    }

    @Test
    public void constructorWithSSLContext() throws NoSuchAlgorithmException
    {
        try (MockedStatic<SSLContext> contexts = mockStatic(SSLContext.class))
        {
            IotHubSSLContext testIotHubSSLContext = new IotHubSSLContext(mockSSLContext);

            assertEquals(mockSSLContext, testIotHubSSLContext.getSSLContext());
            contexts.verify(() -> SSLContext.getInstance("TLSv1.2"), never());
        }
    }

    @Test
    public void getCertificateFromString() throws CertificateException, NoSuchAlgorithmException, KeyStoreException, KeyManagementException, IOException
    {
        final Collection<Certificate> mockCertificates = new ArrayList<>();
        mockCertificates.add(mockCertificate);

        verifyCertificateParsing(mockCertificates);
    }

    @Test
    public void getCertificateFromStringMultipleCertificates() throws CertificateException, NoSuchAlgorithmException, KeyStoreException, KeyManagementException, IOException
    {
        final Collection<Certificate> mockCertificates = new ArrayList<>();
        mockCertificates.add(mockCertificate);
        mockCertificates.add(mockCertificate);
        mockCertificates.add(mockCertificate);

        verifyCertificateParsing(mockCertificates);
    }

    private void verifyCertificateParsing(Collection<Certificate> certificates) throws CertificateException, NoSuchAlgorithmException, KeyStoreException, KeyManagementException, IOException
    {
        String keyStoreType = KeyStore.getDefaultType();
        String algorithm = TrustManagerFactory.getDefaultAlgorithm();
        try (MockedStatic<CertificateFactory> factories = mockStatic(CertificateFactory.class);
             MockedStatic<KeyStore> keyStores = mockStatic(KeyStore.class);
             MockedStatic<TrustManagerFactory> trustManagers = mockStatic(TrustManagerFactory.class);
             MockedStatic<SSLContext> contexts = mockStatic(SSLContext.class))
        {
            contexts.when(() -> SSLContext.getInstance("TLSv1.2")).thenReturn(mockSSLContext);
            factories.when(() -> CertificateFactory.getInstance("X.509")).thenReturn(mockCertificateFactory);
            when(mockCertificateFactory.generateCertificates(any(ByteArrayInputStream.class))).thenAnswer(invocation -> {
                ByteArrayInputStream stream = invocation.getArgument(0);
                byte[] bytes = new byte[stream.available()];
                assertEquals(bytes.length, stream.read(bytes));
                assertArrayEquals(DIGICERT_GLOBAL_ROOT_G2_PUBLIC_CERTIFICATE.getBytes(java.nio.charset.StandardCharsets.UTF_8), bytes);
                return certificates;
            });
            keyStores.when(KeyStore::getDefaultType).thenReturn(keyStoreType);
            keyStores.when(() -> KeyStore.getInstance(keyStoreType)).thenReturn(mockKeyStore);
            trustManagers.when(TrustManagerFactory::getDefaultAlgorithm).thenReturn(algorithm);
            trustManagers.when(() -> TrustManagerFactory.getInstance(algorithm)).thenReturn(mockTrustManagerFactory);

            IotHubSSLContext.getSSLContextFromString(DIGICERT_GLOBAL_ROOT_G2_PUBLIC_CERTIFICATE);

            factories.verify(() -> CertificateFactory.getInstance("X.509"));
            verify(mockCertificateFactory).generateCertificates(any(ByteArrayInputStream.class));
            keyStores.verify(() -> KeyStore.getInstance(keyStoreType));
            InOrder order = inOrder(mockKeyStore, mockTrustManagerFactory);
            order.verify(mockKeyStore).load(null);
            order.verify(mockKeyStore, times(certificates.size())).setCertificateEntry(anyString(), same(mockCertificate));
            order.verify(mockTrustManagerFactory).init(mockKeyStore);
            trustManagers.verify(() -> TrustManagerFactory.getInstance(algorithm));
            verify(mockSSLContext).init(isNull(), isNull(), any(SecureRandom.class));
        }
    }

    @Test
    public void getCertificateFromStringWithoutMocking() throws CertificateException, NoSuchAlgorithmException, KeyStoreException, KeyManagementException, IOException
    {
        assertNotNull(IotHubSSLContext.getSSLContextFromString(DIGICERT_GLOBAL_ROOT_G2_PUBLIC_CERTIFICATE));
    }
}
