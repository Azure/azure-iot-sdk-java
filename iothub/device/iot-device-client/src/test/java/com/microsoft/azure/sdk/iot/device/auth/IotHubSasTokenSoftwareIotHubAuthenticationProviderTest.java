/*
*  Copyright (c) Microsoft. All rights reserved.
*  Licensed under the MIT license. See LICENSE file in the project root for full license information.
*/

package com.microsoft.azure.sdk.iot.device.auth;

import com.microsoft.azure.sdk.iot.test.TestReflection;
import org.junit.Test;
import org.mockito.MockedConstruction;

import javax.net.ssl.SSLContext;
import java.util.Arrays;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/** Unit tests for IotHubSasTokenSoftwareAuthenticationProvider. */
public class IotHubSasTokenSoftwareIotHubAuthenticationProviderTest
{
    private static final String expectedDeviceId = "deviceId";
    private static final String expectedHostname = "hostname";
    private static final String expectedGatewayHostname = "gateway";
    private static final String expectedModuleId = "moduleId";
    private static final String expectedDeviceKey = "deviceKey";
    private static final String expectedSasToken = "SharedAccessSignature sr=scope&sig=signature&se=" + Long.MAX_VALUE;

    @Test
    public void constructorSavesArguments()
    {
        try (MockedConstruction<IotHubSasToken> tokens = mockConstruction(IotHubSasToken.class,
            (mock, context) -> when(mock.toString()).thenReturn(expectedSasToken)))
        {
            IotHubSasTokenSoftwareAuthenticationProvider sasAuth = new IotHubSasTokenSoftwareAuthenticationProvider(expectedHostname, expectedGatewayHostname, expectedDeviceId, expectedModuleId, expectedDeviceKey, expectedSasToken);
            assertSavedArguments(sasAuth);
            assertEquals(1, tokens.constructed().size());
        }
    }

    @Test
    public void constructorSavesArgumentsWithSSLContext()
    {
        SSLContext sslContext = mock(SSLContext.class);
        try (MockedConstruction<IotHubSasToken> tokens = mockConstruction(IotHubSasToken.class,
            (mock, context) -> when(mock.toString()).thenReturn(expectedSasToken)))
        {
            IotHubSasTokenSoftwareAuthenticationProvider sasAuth = new IotHubSasTokenSoftwareAuthenticationProvider(expectedHostname, expectedGatewayHostname, expectedDeviceId, expectedModuleId, expectedDeviceKey, expectedSasToken, sslContext);
            assertSavedArguments(sasAuth);
            assertEquals(1, tokens.constructed().size());
            assertSame(sslContext, TestReflection.<IotHubSSLContext>getField(sasAuth, "iotHubSSLContext").getSSLContext());
        }
    }

    @Test
    public void overloadedConstructorSavesArguments()
    {
        try (MockedConstruction<IotHubSasToken> tokens = mockConstruction(IotHubSasToken.class,
            (mock, context) -> when(mock.toString()).thenReturn(expectedSasToken)))
        {
            IotHubSasTokenSoftwareAuthenticationProvider sasAuth = new IotHubSasTokenSoftwareAuthenticationProvider(expectedHostname, expectedGatewayHostname, expectedDeviceId, expectedModuleId, expectedDeviceKey, expectedSasToken, 10, 10);
            assertSavedArguments(sasAuth);
            assertEquals(1, tokens.constructed().size());
        }
    }

    private void assertSavedArguments(IotHubSasTokenSoftwareAuthenticationProvider sasAuth)
    {
        String actualDeviceId = sasAuth.getDeviceId();
        String actualModuleId = sasAuth.getModuleId();
        String actualHostName = sasAuth.getHostname();
        String actualDeviceKey = TestReflection.getField(sasAuth, "deviceKey");
        IotHubSasToken actualSasToken = TestReflection.getField(sasAuth, "sasToken");
        assertEquals(expectedDeviceId, actualDeviceId);
        assertEquals(expectedModuleId, actualModuleId);
        assertEquals(expectedHostname, actualHostName);
        assertEquals(expectedDeviceKey, actualDeviceKey);
        assertEquals(expectedSasToken, actualSasToken.toString());
    }

    @Test
    public void getRenewedSasTokenAutoRenews()
    {
        IotHubSasTokenSoftwareAuthenticationProvider sasAuth = new IotHubSasTokenSoftwareAuthenticationProvider(expectedHostname, expectedGatewayHostname, expectedDeviceId, expectedModuleId, expectedDeviceKey, expectedSasToken);
        TestReflection.setField(sasAuth, "sasToken", new IotHubSasToken(expectedHostname, expectedDeviceId, null, "SharedAccessSignature sr=scope&sig=signature&se=1", expectedModuleId, 0));
        long before = System.currentTimeMillis() / 1000;
        try (MockedConstruction<IotHubSasToken> tokens = mockConstruction(IotHubSasToken.class,
            (mock, context) -> {
                assertEquals(Arrays.asList(expectedHostname, expectedDeviceId, expectedDeviceKey, null, expectedModuleId),
                    context.arguments().subList(0, 5));
                long expiry = (Long) context.arguments().get(5);
                assertTrue(expiry >= before + 3601);
                assertTrue(expiry <= System.currentTimeMillis() / 1000 + 3601);
                when(mock.toString()).thenReturn(expectedSasToken);
            }))
        {
            sasAuth.getSasToken();
            assertEquals(1, tokens.constructed().size());
        }
    }

    @Test
    public void getRenewedSasTokenProactivelyRenews()
    {
        IotHubSasTokenSoftwareAuthenticationProvider sasAuth = spy(new IotHubSasTokenSoftwareAuthenticationProvider(expectedHostname, expectedGatewayHostname, expectedDeviceId, expectedModuleId, expectedDeviceKey, expectedSasToken));
        doReturn(true).when(sasAuth).shouldRefreshToken(anyBoolean());
        long before = System.currentTimeMillis() / 1000;
        try (MockedConstruction<IotHubSasToken> tokens = mockConstruction(IotHubSasToken.class,
            (mock, context) -> {
                assertEquals(Arrays.asList(expectedHostname, expectedDeviceId, expectedDeviceKey, null, expectedModuleId),
                    context.arguments().subList(0, 5));
                long expiry = (Long) context.arguments().get(5);
                assertTrue(expiry >= before + 3601);
                assertTrue(expiry <= System.currentTimeMillis() / 1000 + 3601);
                when(mock.toString()).thenReturn(expectedSasToken);
            }))
        {
            sasAuth.getSasToken();
            assertEquals(1, tokens.constructed().size());
        }
    }

    @Test
    public void getRenewedSasTokenForciblyRenews()
    {
        long before = System.currentTimeMillis() / 1000;
        try (MockedConstruction<IotHubSasToken> tokens = mockConstruction(IotHubSasToken.class,
            (mock, context) -> {
                assertEquals(Arrays.asList(expectedHostname, expectedDeviceId, expectedDeviceKey, context.getCount() == 1 ? expectedSasToken : null, expectedModuleId),
                    context.arguments().subList(0, 5));
                long expiry = (Long) context.arguments().get(5);
                assertTrue(expiry >= before + 3601);
                assertTrue(expiry <= System.currentTimeMillis() / 1000 + 3601);
                when(mock.toString()).thenReturn(expectedSasToken);
            }))
        {
            IotHubSasTokenSoftwareAuthenticationProvider sasAuth = spy(new IotHubSasTokenSoftwareAuthenticationProvider(expectedHostname, expectedGatewayHostname, expectedDeviceId, expectedModuleId, expectedDeviceKey, expectedSasToken));
            doReturn(false).when(sasAuth).shouldRefreshToken(anyBoolean());
            sasAuth.getSasToken();
            assertEquals(2, tokens.constructed().size());
        }
    }

    @Test
    public void getRenewedSasTokenDoesntProactivelyRenewIfShouldntRefreshToken()
    {
        IotHubSasTokenSoftwareAuthenticationProvider sasAuth = spy(new IotHubSasTokenSoftwareAuthenticationProvider(expectedHostname, expectedGatewayHostname, expectedDeviceId, expectedModuleId, expectedDeviceKey, expectedSasToken));
        doReturn(false).when(sasAuth).shouldRefreshToken(anyBoolean());
        long before = System.currentTimeMillis() / 1000;
        long expiry = IotHubSasToken.getExpiryTimeFromToken(String.valueOf(sasAuth.getSasToken()));
        assertTrue(expiry >= before + 3601);
        assertTrue(expiry <= System.currentTimeMillis() / 1000 + 3601);
    }

    @Test
    public void getSasTokenReturnsSavedValue()
    {
        try (MockedConstruction<IotHubSasToken> tokens = mockConstruction(IotHubSasToken.class,
            (mock, context) -> when(mock.toString()).thenReturn("some token")))
        {
            IotHubSasTokenSoftwareAuthenticationProvider sasAuth = new IotHubSasTokenSoftwareAuthenticationProvider(expectedHostname, expectedGatewayHostname, expectedDeviceId, expectedModuleId, expectedDeviceKey, expectedSasToken);
            char[] actualSasToken = sasAuth.getSasToken();
            assertEquals(tokens.constructed().get(1).toString(), String.valueOf(actualSasToken));
        }
    }

    @Test
    public void isRenewalNecessaryReturnsTrueWhenTokenHasExpiredAndNoDeviceKeyIsPresent()
    {
        IotHubSasTokenSoftwareAuthenticationProvider sasAuth = new IotHubSasTokenSoftwareAuthenticationProvider(expectedHostname, expectedGatewayHostname, expectedDeviceId, expectedModuleId, null, "SharedAccessSignature sr=scope&sig=signature&se=1");
        boolean needsToRenew = TestReflection.invoke(sasAuth, "isAuthenticationProviderRenewalNecessary");
        assertTrue(needsToRenew);
    }

    @Test
    public void isRenewalNecessaryReturnsFalseDeviceKeyPresent()
    {
        try (MockedConstruction<IotHubSasToken> tokens = mockConstruction(IotHubSasToken.class,
            (mock, context) -> {
                assertEquals(Arrays.asList(expectedHostname, expectedDeviceId, expectedDeviceKey, expectedSasToken, expectedModuleId),
                    context.arguments().subList(0, 5));
                when(mock.isExpired()).thenReturn(true);
            }))
        {
            IotHubSasTokenSoftwareAuthenticationProvider sasAuth = new IotHubSasTokenSoftwareAuthenticationProvider(expectedHostname, expectedGatewayHostname, expectedDeviceId, expectedModuleId, expectedDeviceKey, expectedSasToken);
            boolean needsToRenew = TestReflection.invoke(sasAuth, "isAuthenticationProviderRenewalNecessary");
            assertFalse(needsToRenew);
            assertEquals(1, tokens.constructed().size());
            verify(tokens.constructed().get(0)).isExpired();
            verifyNoMoreInteractions(tokens.constructed().get(0));
        }
    }

    @Test
    public void isRenewalNecessaryReturnsFalseWhenTokenHasNotExpired()
    {
        IotHubSasTokenSoftwareAuthenticationProvider sasAuth = new IotHubSasTokenSoftwareAuthenticationProvider(expectedHostname, expectedGatewayHostname, expectedDeviceId, expectedModuleId, expectedDeviceKey, expectedSasToken);
        boolean needsToRenew = TestReflection.invoke(sasAuth, "isAuthenticationProviderRenewalNecessary");
        assertFalse(needsToRenew);
    }

    @Test
    public void isRenewalNecessaryReturnsTrueIfDeviceKeyPresent()
    {
        IotHubSasTokenSoftwareAuthenticationProvider sasAuth = new IotHubSasTokenSoftwareAuthenticationProvider(expectedHostname, expectedGatewayHostname, expectedDeviceId, expectedModuleId, expectedDeviceKey, expectedSasToken);
        boolean result = sasAuth.isAuthenticationProviderRenewalNecessary();
        assertFalse(result);
    }

    @Test
    public void canRefreshTokenReturnsTrueIfDeviceKeyPresent()
    {
        IotHubSasTokenSoftwareAuthenticationProvider sasAuth = new IotHubSasTokenSoftwareAuthenticationProvider(expectedHostname, expectedGatewayHostname, expectedDeviceId, expectedModuleId, expectedDeviceKey, expectedSasToken);
        boolean result = sasAuth.canRefreshToken();
        assertTrue(result);
    }

    @Test
    public void canRefreshTokenReturnsFalseIfDeviceKeyAbsent()
    {
        IotHubSasTokenSoftwareAuthenticationProvider sasAuth = new IotHubSasTokenSoftwareAuthenticationProvider(expectedHostname, expectedGatewayHostname, expectedDeviceId, expectedModuleId, null, expectedSasToken);
        boolean result = sasAuth.canRefreshToken();
        assertFalse(result);
    }
}
