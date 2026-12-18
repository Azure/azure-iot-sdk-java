/*
 *
 *  Copyright (c) Microsoft. All rights reserved.
 *  Licensed under the MIT license. See LICENSE file in the project root for full license information.
 *
 */

package com.microsoft.azure.sdk.iot.provisioning.security;

import com.microsoft.azure.sdk.iot.provisioning.security.exceptions.SecurityProviderException;
import org.mockito.MockedStatic;
import org.mockito.MockedConstruction;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import org.junit.Test;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.net.ssl.SSLContext;

import java.nio.charset.StandardCharsets;
import java.security.*;

import static junit.framework.TestCase.assertEquals;

/*
     Unit tests for SecurityProviderTpm and SecurityProvider
     Coverage :
     SecurityProvider : 100% lines, 100% methods
     SecurityProviderTpm : 95% lines, 100% methods

 */
public class SecurityProviderSymmetricKeyTest
{
    private static final byte[] testSymKey = "symmkey".getBytes(StandardCharsets.UTF_8);
    private static final String testRegId = "regId";

    private static final String testPrimaryKey = "12345";
    private static final String testSecondaryKey = "6789";

    @Test
    public void testConstructorSucceeds() throws SecurityProviderException
    {
        //act
        SecurityProviderSymmetricKey securityProviderSymmetricKey = new SecurityProviderSymmetricKey(testSymKey, testRegId);
        //assert
        assertEquals(securityProviderSymmetricKey.getSymmetricKey(), testSymKey);
        assertEquals(securityProviderSymmetricKey.getRegistrationId(), testRegId);
    }

    @Test
    public void testConstructorWithBothKeysSucceeds() throws SecurityProviderException
    {
        //act
        SecurityProviderSymmetricKey securityProviderSymmetricKey = new SecurityProviderSymmetricKey(testPrimaryKey, testSecondaryKey, testRegId);

        //assert
        assertEquals(testPrimaryKey, new String(securityProviderSymmetricKey.getSymmetricKey(), StandardCharsets.UTF_8));
        assertEquals(testSecondaryKey, new String(securityProviderSymmetricKey.getSecondaryKey(), StandardCharsets.UTF_8));
        assertEquals(testRegId, securityProviderSymmetricKey.getRegistrationId());
    }

    @Test (expected = IllegalArgumentException.class)
    public void testSymmetrickeyNull()
    {
        //act
        SecurityProviderSymmetricKey securityProviderSymmetricKey = new SecurityProviderSymmetricKey(null, testRegId);
        //assert
    }

    @Test (expected = IllegalArgumentException.class)
    public void constructorWithBothKeysThrowsIfPrimaryNull()
    {
        //act
        SecurityProviderSymmetricKey securityProviderSymmetricKey = new SecurityProviderSymmetricKey(null, testSecondaryKey, testRegId);
    }

    @Test (expected = IllegalArgumentException.class)
    public void constructorWithBothKeysThrowsIfPrimaryEmpty()
    {
        //act
        SecurityProviderSymmetricKey securityProviderSymmetricKey = new SecurityProviderSymmetricKey("", testSecondaryKey, testRegId);
    }

    @Test (expected = IllegalArgumentException.class)
    public void constructorWithBothKeysThrowsIfSecondaryNull()
    {
        //act
        SecurityProviderSymmetricKey securityProviderSymmetricKey = new SecurityProviderSymmetricKey(testPrimaryKey, null, testRegId);
    }

    @Test (expected = IllegalArgumentException.class)
    public void constructorWithBothKeysThrowsIfSecondaryEmpty()
    {
        //act
        SecurityProviderSymmetricKey securityProviderSymmetricKey = new SecurityProviderSymmetricKey(testPrimaryKey, "", testRegId);
    }

    @Test (expected = IllegalArgumentException.class)
    public void testRegIdNull()
    {
        //act
        SecurityProviderSymmetricKey securityProviderSymmetricKey = new SecurityProviderSymmetricKey(testSymKey, null);
        //assert
    }

    @Test
    public void testSignData() throws Exception
    {
        byte[] signature = "testSignature".getBytes(StandardCharsets.UTF_8);
        byte[] key = "base64DecodedKey".getBytes(StandardCharsets.UTF_8);
        Mac mac = mock(Mac.class);
        try (MockedStatic<Mac> macFactory = mockStatic(Mac.class);
             MockedConstruction<SecretKeySpec> keys = mockConstruction(SecretKeySpec.class,
                     (mock, context) -> {
                         assertEquals("HmacSHA256", context.arguments().get(1));
                         org.junit.Assert.assertArrayEquals(key, (byte[]) context.arguments().get(0));
                     }))
        {
            macFactory.when(() -> Mac.getInstance("HmacSHA256")).thenReturn(mac);
            SecurityProviderSymmetricKey provider = new SecurityProviderSymmetricKey(testSymKey, testRegId);
            provider.HMACSignData(signature, key);
            assertEquals(1, keys.constructed().size());
            verify(mac).doFinal(signature);
        }
    }

    @Test
    public void testSignDataThrowsSecurityProviderExceptionOnNullKey()
    {
        SecurityProviderSymmetricKey provider = new SecurityProviderSymmetricKey(testSymKey, testRegId);
        try (MockedStatic<Mac> macFactory = mockStatic(Mac.class);
             MockedConstruction<SecretKeySpec> keys = mockConstruction(SecretKeySpec.class))
        {
            org.junit.Assert.assertThrows(SecurityProviderException.class,
                    () -> provider.HMACSignData("testSignature".getBytes(StandardCharsets.UTF_8), null));
            macFactory.verifyNoInteractions();
            assertEquals(0, keys.constructed().size());
        }
    }

    @Test
    public void testSignDataThrowsSecurityProviderExceptionOnEmptyKey()
    {
        SecurityProviderSymmetricKey provider = new SecurityProviderSymmetricKey(testSymKey, testRegId);
        try (MockedStatic<Mac> macFactory = mockStatic(Mac.class);
             MockedConstruction<SecretKeySpec> keys = mockConstruction(SecretKeySpec.class))
        {
            org.junit.Assert.assertThrows(SecurityProviderException.class,
                    () -> provider.HMACSignData("testSignature".getBytes(StandardCharsets.UTF_8), new byte[0]));
            macFactory.verifyNoInteractions();
            assertEquals(0, keys.constructed().size());
        }
    }

    @Test
    public void testSignDataThrowsSecurityProviderExceptionOnNullSignature()
    {
        SecurityProviderSymmetricKey provider = new SecurityProviderSymmetricKey(testSymKey, testRegId);
        try (MockedStatic<Mac> macFactory = mockStatic(Mac.class);
             MockedConstruction<SecretKeySpec> keys = mockConstruction(SecretKeySpec.class))
        {
            org.junit.Assert.assertThrows(SecurityProviderException.class,
                    () -> provider.HMACSignData(null, "base64DecodedKey".getBytes(StandardCharsets.UTF_8)));
            macFactory.verifyNoInteractions();
            assertEquals(0, keys.constructed().size());
        }
    }

    @Test
    public void testSignDataThrowsSecurityProviderExceptionOnEmptySignature()
    {
        SecurityProviderSymmetricKey provider = new SecurityProviderSymmetricKey(testSymKey, testRegId);
        try (MockedStatic<Mac> macFactory = mockStatic(Mac.class);
             MockedConstruction<SecretKeySpec> keys = mockConstruction(SecretKeySpec.class))
        {
            org.junit.Assert.assertThrows(SecurityProviderException.class,
                    () -> provider.HMACSignData(new byte[0], "base64DecodedKey".getBytes(StandardCharsets.UTF_8)));
            macFactory.verifyNoInteractions();
            assertEquals(0, keys.constructed().size());
        }
    }

    @Test (expected = SecurityProviderException.class)
    public void testSignDataThrowsSecurityProviderExceptionOnInvalidKey() throws Exception
    {
        Mac mac = mock(Mac.class);
        try (MockedStatic<Mac> macFactory = mockStatic(Mac.class);
             MockedConstruction<SecretKeySpec> keys = mockConstruction(SecretKeySpec.class,
                     (mock, context) -> assertEquals("HmacSHA256", context.arguments().get(1))))
        {
            macFactory.when(() -> Mac.getInstance("HmacSHA256")).thenReturn(mac);
            doThrow(new InvalidKeyException()).when(mac).init(any(Key.class));
            SecurityProviderSymmetricKey provider = new SecurityProviderSymmetricKey(testSymKey, testRegId);
            try
            {
                provider.HMACSignData("testSignature".getBytes(StandardCharsets.UTF_8),
                        "InvalidKey".getBytes(StandardCharsets.UTF_8));
            }
            finally
            {
                assertEquals(1, keys.constructed().size());
                verify(mac).init(any(SecretKeySpec.class));
                verify(mac, never()).doFinal(any(byte[].class));
            }
        }
    }

    @Test
    public void getSSLContextSucceeds() throws SecurityProviderException, KeyManagementException, NoSuchAlgorithmException
    {
        SSLContext sslContext = mock(SSLContext.class);
        try (MockedStatic<SSLContext> factory = mockStatic(SSLContext.class))
        {
            factory.when(() -> SSLContext.getInstance("TLSv1.2")).thenReturn(sslContext);
            SecurityProviderSymmetricKey provider = new SecurityProviderSymmetricKey(testSymKey, testRegId);
            org.junit.Assert.assertSame(sslContext, provider.getSSLContext());
            factory.verify(() -> SSLContext.getInstance("TLSv1.2"));
            verify(sslContext).init(isNull(), isNull(), any(SecureRandom.class));
        }
    }

    @Test (expected = IllegalArgumentException.class)
    public void testConstructorThrowsForInvalidChar() throws SecurityProviderException
    {
        SecurityProviderSymmetricKey securityProviderSymmetricKey = new SecurityProviderSymmetricKey(testSymKey, "some/invalidRegistrationId");
    }

    @Test (expected = IllegalArgumentException.class)
    public void testConstructorThrowsForInvalidChar2() throws SecurityProviderException
    {
        SecurityProviderSymmetricKey securityProviderSymmetricKey = new SecurityProviderSymmetricKey(testSymKey, "some\\invalidRegistrationId");
    }

    @Test (expected = IllegalArgumentException.class)
    public void testConstructorThrowsForInvalidChar3() throws SecurityProviderException
    {
        SecurityProviderSymmetricKey securityProviderSymmetricKey = new SecurityProviderSymmetricKey(new byte[10], "some/invalidRegistrationId");
    }

    @Test (expected = IllegalArgumentException.class)
    public void testConstructorThrowsForInvalidChar4() throws SecurityProviderException
    {
        SecurityProviderSymmetricKey securityProviderSymmetricKey = new SecurityProviderSymmetricKey(new byte[10], "some\\invalidRegistrationId");
    }
}
