/*
 *
 *  Copyright (c) Microsoft. All rights reserved.
 *  Licensed under the MIT license. See LICENSE file in the project root for full license information.
 *
 */

package com.microsoft.azure.sdk.iot.provisioning.security;

import com.microsoft.azure.sdk.iot.provisioning.security.exceptions.SecurityProviderException;
import org.apache.commons.codec.binary.Base32;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.MockedConstruction;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

import javax.net.ssl.SSLContext;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.cert.CertificateException;

import static junit.framework.TestCase.assertNotNull;
import static org.junit.Assert.*;

/*
     Unit tests for SecurityProviderTpm and SecurityProvider
     Coverage :
     SecurityProvider : 100% lines, 100% methods
     SecurityProviderTpm : 95% lines, 100% methods

 */
public class SecurityProviderTpmTest
{
    private static final byte[] ENROLLMENT_KEY = "testEk".getBytes(StandardCharsets.UTF_8);
    private static final byte[] STORAGE_ROOT_KEY = "testSRK".getBytes(StandardCharsets.UTF_8);
    private static final byte[] TEST_SIGN_DATA = "testSignData".getBytes(StandardCharsets.UTF_8);
    private static final byte[] TEST_ACTIVATION = "testActivation".getBytes(StandardCharsets.UTF_8);

    static class SecurityProviderTPMTestImpl extends SecurityProviderTpm
    {
        byte[] ek;

        @SuppressWarnings("SameParameterValue") // Since this is a constructor "ek" can be passed any value.
        SecurityProviderTPMTestImpl(byte[] ek)
        {
            this.ek = ek;
        }

        @Override
        public byte[] activateIdentityKey(byte[] key) throws SecurityProviderException
        {
            return TEST_ACTIVATION;
        }

        @Override
        public byte[] getEndorsementKey() throws SecurityProviderException
        {
            return ek;
        }

        @Override
        public byte[] getStorageRootKey() throws SecurityProviderException
        {
            return STORAGE_ROOT_KEY;
        }

        @Override
        public byte[] signWithIdentity(byte[] data) throws SecurityProviderException
        {
            return TEST_SIGN_DATA;
        }

    }

    //SRS_SecurityClientTpm_25_001: [ This method shall retrieve the EnrollmentKey from the implementation of this abstract class. ]
    //SRS_SecurityClientTpm_25_002: [ This method shall hash the EnrollmentKey using SHA-256. ]
    //SRS_SecurityClientTpm_25_003: [ This method shall convert the resultant hash to Base32 to convert all the data to be case agnostic and remove "=" from the string. ]
    @Test
    public void getRegistrationIdSucceeds() throws Exception
    {
        MessageDigest digest = mock(MessageDigest.class);
        byte[] hash = "hash".getBytes(StandardCharsets.UTF_8);
        when(digest.digest(ENROLLMENT_KEY)).thenReturn(hash);
        try (MockedStatic<MessageDigest> factory = mockStatic(MessageDigest.class);
             MockedConstruction<Base32> encoders = mockConstruction(Base32.class,
                     (mock, context) -> when(mock.encode(hash)).thenReturn("ID=".getBytes(StandardCharsets.UTF_8))))
        {
            factory.when(() -> MessageDigest.getInstance("SHA-256")).thenReturn(digest);
            SecurityProviderTpm provider = new SecurityProviderTPMTestImpl(ENROLLMENT_KEY);
            String actualRegistrationId = provider.getRegistrationId();
            assertNotNull(actualRegistrationId);
            assertEquals(actualRegistrationId, actualRegistrationId.toLowerCase());
            assertFalse(actualRegistrationId.contains("="));
            verify(digest).digest(ENROLLMENT_KEY);
            assertEquals(1, encoders.constructed().size());
            verify(encoders.constructed().get(0)).encode(hash);
        }
    }

    //SRS_SecurityClientTpm_25_008: [ This method shall throw SecurityProviderException if any of the underlying API's in generating registration Id. ]
    @Test (expected = SecurityProviderException.class)
    public void getRegistrationIdThrowsSecurityClientException() throws SecurityProviderException, NoSuchAlgorithmException
    {
        try (MockedStatic<MessageDigest> factory = mockStatic(MessageDigest.class))
        {
            factory.when(() -> MessageDigest.getInstance("SHA-256")).thenThrow(new NoSuchAlgorithmException());
            new SecurityProviderTPMTestImpl(ENROLLMENT_KEY).getRegistrationId();
        }
    }

    //SRS_SecurityClientTpm_25_004: [ This method shall generate SSLContext for this flow. ]
    //SRS_SecurityClientTpm_25_006: [ This method shall load the keystore with TrustedCerts. ]
    //SRS_SecurityClientTpm_25_007: [ This method shall initialize SSLContext with the default trustManager loaded with keystore. ]
    //SRS_SecurityClient_25_001: [ This method shall retrieve the default instance of keystore using default algorithm type. ]
    //SRS_SecurityClient_25_002: [ This method shall retrieve the default CertificateFactory instance. ]
    //SRS_SecurityClient_25_003: [ This method shall load all the trusted certificates to the keystore. ]
    @Test
    public void getSSLContextSucceeds() throws SecurityProviderException, KeyManagementException, KeyStoreException, CertificateException, NoSuchAlgorithmException
    {
        SSLContext sslContext = mock(SSLContext.class);
        try (MockedStatic<SSLContext> factory = mockStatic(SSLContext.class))
        {
            factory.when(() -> SSLContext.getInstance("TLSv1.2")).thenReturn(sslContext);
            SecurityProviderTpm provider = new SecurityProviderTPMTestImpl(ENROLLMENT_KEY);
            org.junit.Assert.assertSame(sslContext, provider.getSSLContext());
            factory.verify(() -> SSLContext.getInstance("TLSv1.2"));
            verify(sslContext).init(isNull(), isNull(), any(SecureRandom.class));
        }
    }
}
