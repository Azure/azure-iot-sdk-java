/*
 * Copyright (c) Microsoft. All rights reserved.
 * Licensed under the MIT license. See LICENSE file in the project root for full license information.
 */

package com.microsoft.azure.sdk.iot.device.hsm;

import com.microsoft.azure.sdk.iot.device.auth.IotHubSasToken;
import com.microsoft.azure.sdk.iot.device.auth.SignatureProvider;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import org.junit.Test;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class IotHubSasTokenHsmAuthenticationProviderTest
{
    private final SignatureProvider mockedSignatureProvider = mock(SignatureProvider.class);
    private static final String expectedHostname = "hostname";
    private static final String expectedGatewayHostname = "gatewayHostname";
    private static final String expectedDeviceId = "device";
    private static final String expectedModuleId = "module";
    private static final int expectedTimeToLive = 56;
    private static final int expectedBufferPercent = 25;
    private static final String expectedSignature = "someSignature";
    private static final String expectedSharedAccessToken = "someSharedAccessToken";

    @Test
    public void staticConstructorSuccess() throws Exception
    {
        assertTokenConstruction(expectedGatewayHostname, false);
    }

    @Test
    public void staticConstructorSuccessWithGatewayHostname() throws Exception
    {
        assertTokenConstruction(expectedGatewayHostname, false);
    }

    @Test
    public void staticConstructorSuccessWithoutGatewayHostname() throws Exception
    {
        assertTokenConstruction(null, false);
    }

    @Test
    public void refreshSasTokenCreatesNewSasToken() throws Exception
    {
        assertTokenConstruction("", true);
    }

    private void assertTokenConstruction(String gateway, boolean refresh) throws Exception
    {
        List<List<?>> constructorArguments = new ArrayList<>();
        when(mockedSignatureProvider.sign(eq(expectedModuleId), anyString(), eq("gen1"))).thenReturn(expectedSignature);
        long earliestExpiry = System.currentTimeMillis() / 1000 + expectedTimeToLive;
        try (MockedStatic<IotHubSasToken> tokens = mockStatic(IotHubSasToken.class);
             MockedConstruction<IotHubSasToken> constructed = mockConstruction(IotHubSasToken.class, (token, context) ->
             {
                 constructorArguments.add(new ArrayList<>(context.arguments()));
                 when(token.getSasToken()).thenReturn(expectedSharedAccessToken);
             }))
        {
            tokens.when(() -> IotHubSasToken.buildSharedAccessToken(anyString(), eq(expectedSignature), anyLong()))
                .thenReturn(expectedSharedAccessToken);

            IotHubSasTokenHsmAuthenticationProvider auth = IotHubSasTokenHsmAuthenticationProvider.create(
                mockedSignatureProvider, expectedDeviceId, expectedModuleId, expectedHostname, gateway,
                "gen1", expectedTimeToLive, expectedBufferPercent);
            int initialCount = constructed.constructed().size();
            if (refresh)
            {
                auth.refreshSasToken();
                assertEquals(initialCount + 1, constructed.constructed().size());
                assertSame(constructed.constructed().get(initialCount), TestReflection.getField(auth, "sasToken"));
            }

            long latestExpiry = System.currentTimeMillis() / 1000 + expectedTimeToLive;
            List<?> arguments = constructorArguments.get(refresh ? initialCount : 0);
            assertEquals(gateway == null || gateway.isEmpty() ? expectedHostname : gateway, arguments.get(0));
            assertEquals(expectedDeviceId, arguments.get(1));
            assertNull(arguments.get(2));
            assertEquals(expectedSharedAccessToken, arguments.get(3));
            assertEquals(expectedModuleId, arguments.get(4));
            long expiry = (Long) arguments.get(5);
            assertTrue(expiry >= earliestExpiry && expiry <= latestExpiry);
            verify(mockedSignatureProvider, times(refresh ? 2 : 1))
                .sign(eq(expectedModuleId), anyString(), eq("gen1"));
            tokens.verify(() -> IotHubSasToken.buildSharedAccessToken(anyString(), eq(expectedSignature), anyLong()),
                times(refresh ? 2 : 1));
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void staticConstructorThrowsForNullSignatureProvider() throws Exception
    {
        IotHubSasTokenHsmAuthenticationProvider.create(null, expectedDeviceId, expectedModuleId,
            expectedHostname, expectedGatewayHostname, "gen1", expectedTimeToLive, expectedBufferPercent);
    }
}
