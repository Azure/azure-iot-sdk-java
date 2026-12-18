/*
*  Copyright (c) Microsoft. All rights reserved.
*  Licensed under the MIT license. See LICENSE file in the project root for full license information.
*/

package com.microsoft.azure.sdk.iot.device.auth;

import com.microsoft.azure.sdk.iot.provisioning.security.SecurityProvider;
import com.microsoft.azure.sdk.iot.provisioning.security.SecurityProviderTpm;
import com.microsoft.azure.sdk.iot.provisioning.security.exceptions.SecurityProviderException;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.apache.commons.codec.binary.Base64.encodeBase64;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/** Unit tests for IotHubSasTokenHardwareAuthenticationProvider. */
public class IotHubSasTokenHardwareAuthenticationProviderTest
{
    SecurityProvider mockSecurityProvider = mock(SecurityProvider.class);
    SecurityProviderTpm mockSecurityProviderTpm = mock(SecurityProviderTpm.class);
    SSLContext mockSSLContext = mock(SSLContext.class);

    private static final String encodingName = StandardCharsets.UTF_8.displayName();
    private static final String expectedDeviceId = "deviceId";
    private static final String expectedModuleId = "moduleId";
    private static final String expectedHostname = "hostname";
    private static final String expectedGatewayHostname = "gateway";
    private static final String expectedSasToken = "sasToken";

    @Test
    public void securityProviderConstructorSavesNeededInfo() throws Exception
    {
        final byte[] tokenBytes = "someToken".getBytes(StandardCharsets.UTF_8);
        when(mockSecurityProviderTpm.signWithIdentity(any(byte[].class))).thenReturn(tokenBytes);
        when(mockSecurityProviderTpm.getSSLContext()).thenReturn(mockSSLContext);
        long before = System.currentTimeMillis() / 1000;

        IotHubSasTokenAuthenticationProvider sasTokenAuthentication = new IotHubSasTokenHardwareAuthenticationProvider(expectedHostname, expectedGatewayHostname, expectedDeviceId, expectedModuleId, mockSecurityProviderTpm);

        String actualHostname = sasTokenAuthentication.getHostname();
        String actualDeviceId = sasTokenAuthentication.getDeviceId();
        String actualModuleId = sasTokenAuthentication.getModuleId();
        SecurityProviderTpm actualSecurityProvider = TestReflection.getField(sasTokenAuthentication, "securityProvider");
        assertEquals(expectedHostname, actualHostname);
        assertEquals(expectedDeviceId, actualDeviceId);
        assertEquals(expectedModuleId, actualModuleId);
        assertEquals(mockSecurityProviderTpm, actualSecurityProvider);
        InOrder order = inOrder(mockSecurityProviderTpm);
        order.verify(mockSecurityProviderTpm).signWithIdentity(any(byte[].class));
        order.verify(mockSecurityProviderTpm).getSSLContext();
        assertSame(mockSSLContext, sasTokenAuthentication.getSSLContext());
        assertSignedToken(TestReflection.<IotHubSasToken>getField(sasTokenAuthentication, "sasToken").toString(), before, 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void securityProviderConstructorThrowsForInvalidSecurityProviderInstance() throws Exception
    {
        new IotHubSasTokenHardwareAuthenticationProvider(expectedHostname, expectedGatewayHostname, expectedDeviceId, expectedModuleId, mockSecurityProvider);
    }

    @Test(expected = IOException.class)
    public void securityProviderConstructorThrowsIfRetrievingSSLContextFromSecurityProviderThrows() throws Exception
    {
        when(mockSecurityProviderTpm.signWithIdentity(any(byte[].class))).thenReturn("someToken".getBytes(StandardCharsets.UTF_8));
        when(mockSecurityProviderTpm.getSSLContext()).thenThrow(new SecurityProviderException(""));
        new IotHubSasTokenHardwareAuthenticationProvider(expectedHostname, expectedGatewayHostname, expectedDeviceId, expectedModuleId, mockSecurityProviderTpm);
    }

    @Test
    public void getRenewedSasTokenAutoRenewsFromSecurityProvider() throws Exception
    {
        when(mockSecurityProviderTpm.signWithIdentity(any(byte[].class))).thenReturn("someToken".getBytes(StandardCharsets.UTF_8));
        when(mockSecurityProviderTpm.getSSLContext()).thenReturn(mockSSLContext);
        IotHubSasTokenAuthenticationProvider sasAuth = new IotHubSasTokenHardwareAuthenticationProvider(expectedHostname, expectedGatewayHostname, expectedDeviceId, expectedModuleId, mockSecurityProviderTpm);
        TestReflection.setField(sasAuth, "sasToken", new IotHubSasToken(expectedHostname, expectedDeviceId, null, "SharedAccessSignature sr=scope&sig=signature&se=1", expectedModuleId, 0));
        long before = System.currentTimeMillis() / 1000;

        char[] renewed = sasAuth.getSasToken();

        verify(mockSecurityProviderTpm, times(2)).signWithIdentity(any(byte[].class));
        assertSignedToken(String.valueOf(renewed), before, 2);
    }

    @Test
    public void getRenewedSasTokenProactivelyRenewsFromSecurityProvider() throws Exception
    {
        when(mockSecurityProviderTpm.signWithIdentity(any(byte[].class))).thenReturn("someToken".getBytes(StandardCharsets.UTF_8));
        when(mockSecurityProviderTpm.getSSLContext()).thenReturn(mockSSLContext);
        IotHubSasTokenAuthenticationProvider sasAuth = new IotHubSasTokenHardwareAuthenticationProvider(expectedHostname, expectedGatewayHostname, expectedDeviceId, expectedModuleId, mockSecurityProviderTpm);
        assertFalse(sasAuth.isSasTokenExpired());
        long before = System.currentTimeMillis() / 1000;

        char[] renewed = sasAuth.getSasToken();

        verify(mockSecurityProviderTpm, times(2)).signWithIdentity(any(byte[].class));
        assertSignedToken(String.valueOf(renewed), before, 2);
    }

    @Test
    public void getRenewedSasTokenForciblyRenewsFromSecurityProvider() throws Exception
    {
        when(mockSecurityProviderTpm.signWithIdentity(any(byte[].class))).thenReturn("someToken".getBytes(StandardCharsets.UTF_8));
        when(mockSecurityProviderTpm.getSSLContext()).thenReturn(mockSSLContext);
        try (MockedConstruction<IotHubSasToken> tokens = mockConstruction(IotHubSasToken.class,
            (mock, context) -> {
                assertEquals(Arrays.asList(expectedHostname, expectedDeviceId, null), context.arguments().subList(0, 3));
                assertEquals(expectedModuleId, context.arguments().get(4));
                assertEquals(0L, context.arguments().get(5));
                when(mock.toString()).thenReturn(expectedSasToken);
            }))
        {
            IotHubSasTokenAuthenticationProvider sasAuth = new IotHubSasTokenHardwareAuthenticationProvider(expectedHostname, expectedGatewayHostname, expectedDeviceId, expectedModuleId, mockSecurityProviderTpm);
            sasAuth.getSasToken();
            verify(mockSecurityProviderTpm, times(2)).signWithIdentity(any(byte[].class));
            assertEquals(2, tokens.constructed().size());
        }
    }

    @Test
    public void getSasTokenReturnsSavedValue() throws Exception
    {
        when(mockSecurityProviderTpm.signWithIdentity(any(byte[].class))).thenReturn("some token".getBytes(StandardCharsets.UTF_8));
        when(mockSecurityProviderTpm.getSSLContext()).thenReturn(mockSSLContext);
        try (MockedConstruction<IotHubSasToken> tokens = mockConstruction(IotHubSasToken.class,
            (mock, context) -> {
                when(mock.toString()).thenReturn(expectedSasToken);
                when(mock.isExpired()).thenReturn(false);
            }))
        {
            IotHubSasTokenAuthenticationProvider sasAuth = new IotHubSasTokenHardwareAuthenticationProvider(expectedHostname, expectedGatewayHostname, expectedDeviceId, expectedModuleId, mockSecurityProviderTpm);
            char[] actualSasToken = sasAuth.getSasToken();
            assertEquals(tokens.constructed().get(1).toString(), String.valueOf(actualSasToken));
        }
    }

    @Test
    public void getSSLContextSuccess() throws Exception
    {
        when(mockSecurityProviderTpm.signWithIdentity(any(byte[].class))).thenReturn("someToken".getBytes(StandardCharsets.UTF_8));
        when(mockSecurityProviderTpm.getSSLContext()).thenReturn(mockSSLContext);
        IotHubSasTokenAuthenticationProvider sasTokenAuthentication = new IotHubSasTokenHardwareAuthenticationProvider(expectedHostname, expectedGatewayHostname, expectedDeviceId, expectedModuleId, mockSecurityProviderTpm);
        SSLContext actualSSLContext = sasTokenAuthentication.getSSLContext();
        assertEquals(mockSSLContext, actualSSLContext);
    }

    @Test(expected = IOException.class)
    public void generateSasTokenSignatureFromSecurityProviderFailsToEncodeTokenScopeThrowsIOException() throws Exception
    {
        try (MockedStatic<URLEncoder> encoder = mockStatic(URLEncoder.class))
        {
            encoder.when(() -> URLEncoder.encode(anyString(), eq(encodingName))).thenReturn(null);
            new IotHubSasTokenHardwareAuthenticationProvider(expectedHostname, expectedGatewayHostname, expectedDeviceId, expectedModuleId, mockSecurityProviderTpm);
        }
    }

    @Test(expected = IOException.class)
    public void generateSasTokenSignatureFromSecurityProviderFailsToSignWithIdentityAndReturnsNullThrowsIOException() throws Exception
    {
        when(mockSecurityProviderTpm.signWithIdentity(any(byte[].class))).thenReturn(null);
        new IotHubSasTokenHardwareAuthenticationProvider(expectedHostname, expectedGatewayHostname, expectedDeviceId, expectedModuleId, mockSecurityProviderTpm);
    }

    @Test(expected = IOException.class)
    public void generateSasTokenSignatureFromSecurityProviderFailsToSignWithIdentityAndReturnsEmptyBytesThrowsIOException() throws Exception
    {
        when(mockSecurityProviderTpm.signWithIdentity(any(byte[].class))).thenReturn(new byte[] {});
        new IotHubSasTokenHardwareAuthenticationProvider(expectedHostname, expectedGatewayHostname, expectedDeviceId, expectedModuleId, mockSecurityProviderTpm);
    }

    @Test(expected = IOException.class)
    public void generateSasTokenSignatureThrowsUnsupportedEncodingWrappedInIOException() throws Exception
    {
        try (MockedStatic<URLEncoder> encoder = mockStatic(URLEncoder.class))
        {
            encoder.when(() -> URLEncoder.encode(anyString(), eq(encodingName))).thenThrow(new UnsupportedEncodingException());
            new IotHubSasTokenHardwareAuthenticationProvider(expectedHostname, expectedGatewayHostname, expectedDeviceId, expectedModuleId, mockSecurityProviderTpm);
        }
    }

    @Test(expected = IOException.class)
    public void generateSasTokenSignatureFromSecurityProviderThrowsDuringSignWithIdentityThrowsIOException() throws Exception
    {
        when(mockSecurityProviderTpm.signWithIdentity(any(byte[].class))).thenThrow(new SecurityProviderException(""));
        new IotHubSasTokenHardwareAuthenticationProvider(expectedHostname, expectedGatewayHostname, expectedDeviceId, expectedModuleId, mockSecurityProviderTpm);
    }

    @Test
    public void isRenewalNecessaryReturnsFalse() throws Exception
    {
        when(mockSecurityProviderTpm.signWithIdentity(any(byte[].class))).thenReturn("someToken".getBytes(StandardCharsets.UTF_8));
        when(mockSecurityProviderTpm.getSSLContext()).thenReturn(mockSSLContext);
        IotHubSasTokenAuthenticationProvider sasTokenAuthentication = new IotHubSasTokenHardwareAuthenticationProvider(expectedHostname, expectedGatewayHostname, expectedDeviceId, expectedModuleId, mockSecurityProviderTpm);
        boolean result = sasTokenAuthentication.isAuthenticationProviderRenewalNecessary();
        assertFalse(result);
    }

    @Test
    public void canRefreshTokenReturnsTrue() throws Exception
    {
        when(mockSecurityProviderTpm.signWithIdentity(any(byte[].class))).thenReturn("someToken".getBytes(StandardCharsets.UTF_8));
        when(mockSecurityProviderTpm.getSSLContext()).thenReturn(mockSSLContext);
        IotHubSasTokenAuthenticationProvider sasTokenAuthentication = new IotHubSasTokenHardwareAuthenticationProvider(expectedHostname, expectedGatewayHostname, expectedDeviceId, expectedModuleId, mockSecurityProviderTpm);
        boolean result = sasTokenAuthentication.canRefreshToken();
        assertTrue(result);
    }

    private void assertSignedToken(String token, long before, int signingCount) throws Exception
    {
        long expiry = IotHubSasToken.getExpiryTimeFromToken(token);
        assertTrue(expiry >= before + 3600);
        assertTrue(expiry <= System.currentTimeMillis() / 1000 + 3600);
        String scope = URLEncoder.encode(expectedHostname + "/devices/" + expectedDeviceId, encodingName);
        String signature = URLEncoder.encode(new String(encodeBase64("someToken".getBytes(StandardCharsets.UTF_8)), StandardCharsets.UTF_8), encodingName);
        assertEquals("SharedAccessSignature sr=" + scope + "&sig=" + signature + "&se=" + expiry, token);
        ArgumentCaptor<byte[]> signed = ArgumentCaptor.forClass(byte[].class);
        verify(mockSecurityProviderTpm, times(signingCount)).signWithIdentity(signed.capture());
        assertArrayEquals((scope + "\n" + expiry).getBytes(StandardCharsets.UTF_8), signed.getAllValues().get(signingCount - 1));
    }
}
