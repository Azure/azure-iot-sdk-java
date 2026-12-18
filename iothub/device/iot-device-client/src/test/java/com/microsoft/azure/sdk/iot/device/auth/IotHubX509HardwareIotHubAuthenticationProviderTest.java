/*
*  Copyright (c) Microsoft. All rights reserved.
*  Licensed under the MIT license. See LICENSE file in the project root for full license information.
*/

package com.microsoft.azure.sdk.iot.device.auth;

import com.microsoft.azure.sdk.iot.device.transport.TransportException;
import com.microsoft.azure.sdk.iot.provisioning.security.SecurityProvider;
import com.microsoft.azure.sdk.iot.provisioning.security.SecurityProviderX509;
import com.microsoft.azure.sdk.iot.provisioning.security.exceptions.SecurityProviderException;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import org.junit.Test;

import javax.net.ssl.SSLContext;
import java.io.IOException;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

/**
 * Unit tests for IotHubX509HardwareAuthenticationProvider.java
 * Methods: 100%
 * Lines: 100%
 */
public class IotHubX509HardwareIotHubAuthenticationProviderTest
{
    SecurityProviderX509 mockSecurityProviderX509 = mock(SecurityProviderX509.class);
    SecurityProvider mockSecurityProvider = mock(SecurityProvider.class);
    SSLContext mockSSLContext = mock(SSLContext.class);

    private static final String hostname = "hostname";
    private static final String gatewayHostname = "gateway";
    private static final String deviceId = "deviceId";
    private static final String moduleId = "moduleId";

    //Tests_SRS_IOTHUBX509HARDWAREAUTHENTICATION_34_001: [This function shall save the provided security provider.]
    @Test
    public void constructorSuccess()
    {
        //act
        IotHubAuthenticationProvider authentication = new IotHubX509HardwareAuthenticationProvider(hostname, gatewayHostname, deviceId, moduleId, mockSecurityProviderX509);

        //assert
        SecurityProvider actualSecurityProvider = TestReflection.getField(authentication, "securityProviderX509");
        assertEquals(mockSecurityProviderX509, actualSecurityProvider);
    }

    //Tests_SRS_IOTHUBX509HARDWAREAUTHENTICATION_34_002: [If the provided security provider is not an instance of SecurityProviderX509, an IllegalArgumentException shall be thrown.]
    @Test (expected = IllegalArgumentException.class)
    public void constructorThrowsForInvalidSecurityProviderInstance()
    {
        //act
        IotHubAuthenticationProvider authentication = new IotHubX509HardwareAuthenticationProvider(hostname, gatewayHostname, deviceId, moduleId, mockSecurityProvider);
    }

    //Tests_SRS_IOTHUBX509HARDWAREAUTHENTICATION_34_004: [If the security provider throws a SecurityProviderException while generating an SSLContext, this function shall throw an IOException.]
    @Test (expected = IOException.class)
    public void getSSLContextThrowsIOExceptionIfExceptionEncountered() throws SecurityProviderException, IOException, TransportException
    {
        //arrange
        IotHubAuthenticationProvider authentication = new IotHubX509HardwareAuthenticationProvider(hostname, gatewayHostname, deviceId, moduleId, mockSecurityProviderX509);

        when(mockSecurityProviderX509.getSSLContext()).thenThrow(new SecurityProviderException(""));

        //act
        authentication.getSSLContext();
    }

    //Tests_SRS_IOTHUBX509HARDWAREAUTHENTICATION_34_003: [If this object's ssl context has not been generated yet, this function shall generate it from the saved security provider.]
    //Tests_SRS_IOTHUBX509HARDWAREAUTHENTICATION_34_005: [This function shall return the saved IotHubSSLContext.]
    @Test
    public void getSSLContextSuccess() throws SecurityProviderException, IOException, TransportException
    {
        //arrange
        IotHubAuthenticationProvider authentication = new IotHubX509HardwareAuthenticationProvider(hostname, gatewayHostname, deviceId, moduleId, mockSecurityProviderX509);

        when(mockSecurityProviderX509.getSSLContext()).thenReturn(mockSSLContext);

        TestReflection.setField(authentication, "iotHubSSLContext", null);

        //act
        SSLContext actualSSLContext = authentication.getSSLContext();
        assertEquals(mockSSLContext, actualSSLContext);
    }
}
