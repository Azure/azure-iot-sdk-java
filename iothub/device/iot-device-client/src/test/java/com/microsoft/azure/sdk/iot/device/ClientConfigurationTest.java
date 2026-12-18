// Copyright (c) Microsoft. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

package com.microsoft.azure.sdk.iot.device;

import com.microsoft.azure.sdk.iot.device.twin.Pair;
import com.microsoft.azure.sdk.iot.device.auth.*;
import com.microsoft.azure.sdk.iot.device.transport.ExponentialBackoffWithJitter;
import com.microsoft.azure.sdk.iot.device.transport.RetryPolicy;
import com.microsoft.azure.sdk.iot.provisioning.security.SecurityProvider;
import com.microsoft.azure.sdk.iot.provisioning.security.SecurityProviderSymmetricKey;
import com.microsoft.azure.sdk.iot.provisioning.security.SecurityProviderTpm;
import com.microsoft.azure.sdk.iot.provisioning.security.SecurityProviderX509;
import com.microsoft.azure.sdk.iot.provisioning.security.exceptions.SecurityProviderException;
import org.junit.Test;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.After;
import org.mockito.MockedConstruction;
import static org.mockito.Mockito.*;
import static org.mockito.AdditionalAnswers.delegatesTo;
import com.microsoft.azure.sdk.iot.test.TestReflection;

import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.*;

/**
 * Unit tests for deviceClientConfig.
 * Methods: 97%
 * Lines: 91%
 * (Untested lines and method are the unused default constructor)
 */
public class ClientConfigurationTest
{
    private MockedConstruction<IotHubSasTokenSoftwareAuthenticationProvider> constructedIotHubSasTokenSoftwareAuthenticationProvider;
    private final List<List<?>> argumentsIotHubSasTokenSoftwareAuthenticationProvider = new ArrayList<>();
    private MockedConstruction<IotHubX509SoftwareAuthenticationProvider> constructedIotHubX509SoftwareAuthenticationProvider;
    private final List<List<?>> argumentsIotHubX509SoftwareAuthenticationProvider = new ArrayList<>();
    private MockedConstruction<IotHubX509HardwareAuthenticationProvider> constructedIotHubX509HardwareAuthenticationProvider;
    private final List<List<?>> argumentsIotHubX509HardwareAuthenticationProvider = new ArrayList<>();
    private MockedConstruction<IotHubSasTokenHardwareAuthenticationProvider> constructedIotHubSasTokenHardwareAuthenticationProvider;
    private final List<List<?>> argumentsIotHubSasTokenHardwareAuthenticationProvider = new ArrayList<>();
    private MockedConstruction<ProductInfo> constructedProductInfo;
    private final List<List<?>> argumentsProductInfo = new ArrayList<>();

    @Before
    public void setUpMockito() throws Exception
    {
        constructedIotHubSasTokenSoftwareAuthenticationProvider = mockConstruction(IotHubSasTokenSoftwareAuthenticationProvider.class, withSettings().defaultAnswer(delegatesTo(mockSasTokenSoftwareAuthentication)), (mock, context) -> argumentsIotHubSasTokenSoftwareAuthenticationProvider.add(context.arguments()));
        constructedIotHubX509SoftwareAuthenticationProvider = mockConstruction(IotHubX509SoftwareAuthenticationProvider.class, withSettings().defaultAnswer(delegatesTo(mockX509SoftwareAuthentication)), (mock, context) -> argumentsIotHubX509SoftwareAuthenticationProvider.add(context.arguments()));
        constructedIotHubX509HardwareAuthenticationProvider = mockConstruction(IotHubX509HardwareAuthenticationProvider.class, withSettings().defaultAnswer(delegatesTo(mockX509HardwareAuthentication)), (mock, context) -> argumentsIotHubX509HardwareAuthenticationProvider.add(context.arguments()));
        constructedIotHubSasTokenHardwareAuthenticationProvider = mockConstruction(IotHubSasTokenHardwareAuthenticationProvider.class, withSettings().defaultAnswer(delegatesTo(mockSasTokenHardwareAuthentication)), (mock, context) -> argumentsIotHubSasTokenHardwareAuthenticationProvider.add(context.arguments()));
        constructedProductInfo = mockConstruction(ProductInfo.class, withSettings().defaultAnswer(delegatesTo(mockedProductInfo)), (mock, context) -> argumentsProductInfo.add(context.arguments()));
        when(mockSecurityProviderSymKey.getSymmetricKey()).thenReturn("key".getBytes(StandardCharsets.UTF_8));
    }

    @After
    public void tearDownMockito()
    {
        constructedProductInfo.closeOnDemand();
        constructedIotHubSasTokenHardwareAuthenticationProvider.closeOnDemand();
        constructedIotHubX509HardwareAuthenticationProvider.closeOnDemand();
        constructedIotHubX509SoftwareAuthenticationProvider.closeOnDemand();
        constructedIotHubSasTokenSoftwareAuthenticationProvider.closeOnDemand();
    }

    IotHubAuthenticationProvider mockedIotHubAuthenticationProvider = mock(IotHubAuthenticationProvider.class);
    IotHubSasTokenAuthenticationProvider mockSasTokenAuthentication = mock(IotHubSasTokenAuthenticationProvider.class);
    IotHubSasTokenSoftwareAuthenticationProvider mockSasTokenSoftwareAuthentication = mock(IotHubSasTokenSoftwareAuthenticationProvider.class);
    IotHubSasTokenHardwareAuthenticationProvider mockSasTokenHardwareAuthentication = mock(IotHubSasTokenHardwareAuthenticationProvider.class);
    IotHubAuthenticationProvider mockAuthentication = mock(IotHubAuthenticationProvider.class);
    IotHubX509HardwareAuthenticationProvider mockX509HardwareAuthentication = mock(IotHubX509HardwareAuthenticationProvider.class);
    IotHubX509SoftwareAuthenticationProvider mockX509SoftwareAuthentication = mock(IotHubX509SoftwareAuthenticationProvider.class);
    IotHubConnectionString mockIotHubConnectionString = mock(IotHubConnectionString.class);
    SecurityProvider mockSecurityProvider = mock(SecurityProvider.class);
    SecurityProviderX509 mockSecurityProviderX509 = mock(SecurityProviderX509.class);
    SecurityProviderTpm mockSecurityProviderTpm = mock(SecurityProviderTpm.class);
    SecurityProviderSymmetricKey mockSecurityProviderSymKey = mock(SecurityProviderSymmetricKey.class);
    SSLContext mockSSLContext = mock(SSLContext.class);
    RetryPolicy mockRetryPolicy = mock(RetryPolicy.class);
    ProductInfo mockedProductInfo = mock(ProductInfo.class);
    MessageCallback mockedMessageCallback = mock(MessageCallback.class);

    private static final String expectedDeviceId = "deviceId";
    private static final String expectedModuleId = "moduleId";
    private static final String expectedHostname = "hostname";

    // Tests_SRS_DEVICECLIENTCONFIG_11_002: [The function shall return the IoT Hub hostname given in the constructor.]
    @Test
    public void getIotHubHostnameReturnsIotHubHostname()
    {
        final String iotHubHostname = "test.iothubhostname";
        when(mockSasTokenSoftwareAuthentication.getHostname()).thenReturn(iotHubHostname);

        ClientConfiguration config = new ClientConfiguration(mockSasTokenSoftwareAuthentication, IotHubClientProtocol.AMQPS, null);

        String testIotHubHostname = config.getIotHubHostname();

        assertThat(testIotHubHostname, is(iotHubHostname));
    }

    // Tests_SRS_DEVICECLIENTCONFIG_34_057: [The function shall return the gateway hostname, or null if this connection string does not contain a gateway hostname.]
    @Test
    public void getGatewayHostnameReturnsGatewayHostname()
    {
        final String iotHubHostname = "test.iothubhostname";
        when(mockSasTokenSoftwareAuthentication.getGatewayHostname()).thenReturn(iotHubHostname);

        ClientConfiguration config = new ClientConfiguration(mockSasTokenSoftwareAuthentication, IotHubClientProtocol.AMQPS, null);

        //act
        String testIotHubHostname = config.getGatewayHostname();

        //assert
        assertThat(testIotHubHostname, is(iotHubHostname));
    }

    // Tests_SRS_DEVICECLIENTCONFIG_11_007: [The function shall return the IoT Hub name given in the constructor,
    // where the IoT Hub name is embedded in the IoT Hub hostname as follows: [IoT Hub name].[valid HTML chars]+.]
    @Test
    public void getIotHubNameReturnsIotHubName()
    {
        final String expectedIotHubName = "test";
        when(mockSasTokenSoftwareAuthentication.getHostname()).thenReturn("test.iothubhostname");

        ClientConfiguration config = new ClientConfiguration(mockSasTokenSoftwareAuthentication, IotHubClientProtocol.AMQPS, null);

        final String testIotHubName = config.getIotHubName();

        assertThat(testIotHubName, is(expectedIotHubName));
    }

    // Tests_SRS_DEVICECLIENTCONFIG_11_003: [The function shall return the device ID given in the constructor.]
    @Test
    public void getDeviceIdReturnsDeviceId()
    {
        final String iotHubHostname = "test.iothubhostname";
        final String deviceId = "test-deviceid";
        final String deviceKey = "test-devicekey";
        final String sharedAccessToken = null;
        when(mockSasTokenSoftwareAuthentication.getDeviceId()).thenReturn(deviceId);

        ClientConfiguration config = new ClientConfiguration(mockIotHubConnectionString, IotHubClientProtocol.AMQPS);

        String testDeviceId = config.getDeviceId();

        assertThat(testDeviceId, is(deviceId));

        assertEquals(1, argumentsIotHubSasTokenSoftwareAuthenticationProvider.size());
    }

    // Tests_SRS_DEVICECLIENTCONFIG_34_047: [This function shall return the saved protocol.]
    @Test
    public void getProtocolReturnsProtocol()
    {
        //arrange
        ClientConfiguration config = new ClientConfiguration(mockIotHubConnectionString, IotHubClientProtocol.AMQPS);

        //act
        IotHubClientProtocol actualProtocol = config.getProtocol();

        //assert
        assertThat(actualProtocol, is(IotHubClientProtocol.AMQPS));
    }

    // Tests_SRS_DEVICECLIENTCONFIG_34_049: [This function return the saved authentication provider.]
    @Test
    public void getAuthenticationProviderGetsAuthenticationProvider()
    {
        //arrange
        ClientConfiguration config = new ClientConfiguration(mockIotHubConnectionString, IotHubClientProtocol.AMQPS);
        TestReflection.setField(config, "authenticationProvider", mockedIotHubAuthenticationProvider);

        //act
        IotHubAuthenticationProvider iotHubAuthenticationProvider = config.getAuthenticationProvider();

        //assert
        assertEquals(mockedIotHubAuthenticationProvider, iotHubAuthenticationProvider);
    }

    // Tests_SRS_DEVICECLIENTCONFIG_34_050: [This function return the saved moduleId.]
    @Test
    public void getModuleIdGetsModuleId()
    {
        //arrange
        ClientConfiguration config = new ClientConfiguration(mockIotHubConnectionString, IotHubClientProtocol.AMQPS);
        TestReflection.setField(config, "authenticationProvider", mockedIotHubAuthenticationProvider);
        when(mockedIotHubAuthenticationProvider.getModuleId()).thenReturn(expectedModuleId);

        //act
        String actualModuleId = config.getModuleId();

        //assert
        assertEquals(expectedModuleId, actualModuleId);
    }

    // Tests_SRS_DEVICECLIENTCONFIG_34_051: [If the saved authentication provider uses sas tokens, this function return AuthType.SAS_TOKEN.]
    @Test
    public void getAuthTypeReturnsSasTokenAuth()
    {
        //arrange
        ClientConfiguration config = new ClientConfiguration(mockIotHubConnectionString, IotHubClientProtocol.AMQPS);
        TestReflection.setField(config, "authenticationProvider", mockSasTokenSoftwareAuthentication);

        //act
        ClientConfiguration.AuthType actualAuthType = config.getAuthenticationType();

        //assert
        assertEquals(ClientConfiguration.AuthType.SAS_TOKEN, actualAuthType);
    }

    // Tests_SRS_DEVICECLIENTCONFIG_34_052: [If the saved authentication provider uses x509, this function return AuthType.X509_CERTIFICATE.]
    @Test
    public void getAuthTypeReturnsX509Auth()
    {
        //arrange
        ClientConfiguration config = new ClientConfiguration(mockIotHubConnectionString, IotHubClientProtocol.AMQPS);
        TestReflection.setField(config, "authenticationProvider", mockAuthentication);

        //act
        ClientConfiguration.AuthType actualAuthType = config.getAuthenticationType();

        //assert
        assertEquals(ClientConfiguration.AuthType.X509_CERTIFICATE, actualAuthType);
    }

    // Tests_SRS_DEVICECLIENTCONFIG_34_055: [If the saved authentication provider uses sas tokens, this function return the saved authentication provider.]
    @Test
    public void getSasAuthProviderReturnsSasAuth()
    {
        //arrange
        ClientConfiguration config = new ClientConfiguration(mockIotHubConnectionString, IotHubClientProtocol.AMQPS);
        TestReflection.setField(config, "authenticationProvider", mockSasTokenSoftwareAuthentication);

        //act
        IotHubAuthenticationProvider actualAuthProvider = config.getSasTokenAuthentication();

        //assert
        assertEquals(mockSasTokenSoftwareAuthentication, actualAuthProvider);
    }

    // Tests_SRS_DEVICECLIENTCONFIG_34_056: [If the saved authentication provider doesn't use sas tokens, this function return null.]
    @Test
    public void getSasAuthProviderReturnsNull()
    {
        //arrange
        ClientConfiguration config = new ClientConfiguration(mockIotHubConnectionString, IotHubClientProtocol.AMQPS);
        TestReflection.setField(config, "authenticationProvider", mockAuthentication);

        //act
        IotHubAuthenticationProvider actualAuthProvider = config.getSasTokenAuthentication();

        //assert
        assertNull(actualAuthProvider);
    }

    // Tests_SRS_DEVICECLIENTCONFIG_11_006: [The function shall set the message callback, with its associated context.]
    // Tests_SRS_DEVICECLIENTCONFIG_11_010: [If the inputName is null, or the message callbacks map does not contain the provided inputName, this function shall return the default message callback.]
    @Test
    public void getAndSetMessageCallbackMatch()
            throws URISyntaxException, IOException
    {
        MessageCallback mockCallback = mock(MessageCallback.class);
        final String iotHubHostname = "test.iothubhostname";
        final String deviceId = "test-deviceid";
        final String deviceKey = "test-devicekey";
        final String sharedAccessToken = null;
        final IotHubConnectionString iotHubConnectionString =
                TestReflection.newInstance(IotHubConnectionString.class,
                        new Class[] {String.class, String.class, String.class, String.class},
                        iotHubHostname,
                        deviceId,
                        deviceKey,
                        sharedAccessToken);

        ClientConfiguration config = new ClientConfiguration(iotHubConnectionString, IotHubClientProtocol.AMQPS);
        Object context = new Object();
        config.setMessageCallback(mockCallback, context);
        MessageCallback testCallback = config.getDeviceTelemetryMessageCallback(null);

        assertThat(testCallback, is(mockCallback));
    }

    // Tests_SRS_DEVICECLIENTCONFIG_11_006: [The function shall set the message callback, with its associated context.]
    // Tests_SRS_DEVICECLIENTCONFIG_11_011: [If the inputName is null, or the message callbacks map does not contain the provided inputName, this function shall return the default message callback context.]
    @Test
    public void getAndSetMessageCallbackContextsMatch()
            throws URISyntaxException, IOException
    {
        MessageCallback mockCallback = mock(MessageCallback.class);
        final String iotHubHostname = "test.iothubhostname";
        final String deviceId = "test-deviceid";
        final String deviceKey = "test-devicekey";
        final String sharedAccessToken = null;
        final IotHubConnectionString iotHubConnectionString =
                TestReflection.newInstance(IotHubConnectionString.class,
                        new Class[] {String.class, String.class, String.class, String.class},
                        iotHubHostname,
                        deviceId,
                        deviceKey,
                        sharedAccessToken);

        ClientConfiguration config = new ClientConfiguration(iotHubConnectionString, IotHubClientProtocol.AMQPS);
        Object context = new Object();
        config.setMessageCallback(mockCallback, context);
        Object testContext = config.getDeviceTelemetryMessageContext(null);

        assertThat(testContext, is(context));
    }

    // Tests_SRS_DEVICECLIENTCONFIG_34_045: [If the message callbacks map contains the provided inputName, this function
    // shall return the callback associated with that inputName.]
    @Test
    public void getMessageCallbackWithSavedInput()
            throws URISyntaxException, IOException
    {
        MessageCallback mockCallback = mock(MessageCallback.class);
        //arrange
        String inputName = "someValidInputName";
        final String iotHubHostname = "test.iothubhostname";
        final String deviceId = "test-deviceid";
        final String deviceKey = "test-devicekey";
        final String sharedAccessToken = null;
        final IotHubConnectionString iotHubConnectionString =
                TestReflection.newInstance(IotHubConnectionString.class,
                        new Class[] {String.class, String.class, String.class, String.class},
                        iotHubHostname,
                        deviceId,
                        deviceKey,
                        sharedAccessToken);

        ClientConfiguration config = new ClientConfiguration(iotHubConnectionString, IotHubClientProtocol.AMQPS);
        Object context = new Object();
        config.setMessageCallback(inputName, mockedMessageCallback, context);

        //act
        MessageCallback actualMessageCallback = config.getDeviceTelemetryMessageCallback(inputName);

        //assert
        assertEquals(mockedMessageCallback, actualMessageCallback);
    }

    // Tests_SRS_DEVICECLIENTCONFIG_34_046: [If the message callbacks map contains the provided inputName, this function
    // shall return the context associated with that inputName.]
    @Test
    public void getMessageCallbackContextWithSavedInput()
            throws URISyntaxException, IOException
    {
        MessageCallback mockCallback = mock(MessageCallback.class);
        //arrange
        String inputName = "someValidInputName";
        final String iotHubHostname = "test.iothubhostname";
        final String deviceId = "test-deviceid";
        final String deviceKey = "test-devicekey";
        final String sharedAccessToken = null;
        final IotHubConnectionString iotHubConnectionString =
                TestReflection.newInstance(IotHubConnectionString.class,
                        new Class[] {String.class, String.class, String.class, String.class},
                        iotHubHostname,
                        deviceId,
                        deviceKey,
                        sharedAccessToken);

        ClientConfiguration config = new ClientConfiguration(iotHubConnectionString, IotHubClientProtocol.AMQPS);
        Object context = new Object();
        config.setMessageCallback(inputName, mockCallback, context);

        //act
        Object testContext = config.getDeviceTelemetryMessageContext(inputName);

        //assert
        assertThat(testContext, is(context));
    }

    /*
    **Tests_SRS_DEVICECLIENTCONFIG_25_023: [**The function shall set the DEVICE_TWIN message callback.**] **
    **Tests_SRS_DEVICECLIENTCONFIG_25_024: [**The function shall set the DEVICE_TWIN message context.**] **
    **Tests_SRS_DEVICECLIENTCONFIG_25_025: [**The function shall return the current DEVICE_TWIN message callback.**] **
    **Tests_SRS_DEVICECLIENTCONFIG_25_026: [**The function shall return the current DEVICE_TWIN message context.**] **
     */
    @Test
    public void getAndSetDeviceTwinMessageCallbackAndContextsMatch()
            throws URISyntaxException, IOException
    {
        MessageCallback mockCallback = mock(MessageCallback.class);
        final String iotHubHostname = "test.iothubhostname";
        final String deviceId = "test-deviceid";
        final String deviceKey = "test-devicekey";
        final String sharedAccessToken = null;
        final IotHubConnectionString iotHubConnectionString =
                TestReflection.newInstance(IotHubConnectionString.class,
                        new Class[] {String.class, String.class, String.class, String.class},
                        iotHubHostname,
                        deviceId,
                        deviceKey,
                        sharedAccessToken);

        ClientConfiguration config = new ClientConfiguration(iotHubConnectionString, IotHubClientProtocol.AMQPS);
        Object context = new Object();
        config.setDeviceTwinMessageCallback(mockCallback, context);
        Object testContext = config.getDeviceTwinMessageContext();

        assertThat(testContext, is(context));
        assertEquals(config.getDeviceTwinMessageCallback(), mockCallback);
    }

    /*
    **Tests_SRS_DEVICECLIENTCONFIG_25_022: [**The function shall return the current DirectMethod message context.**] **
    **Tests_SRS_DEVICECLIENTCONFIG_25_023: [**The function shall set the DeviceTwin message callback.**] **
    **Tests_SRS_DEVICECLIENTCONFIG_25_021: [**The function shall return the current DirectMethod message callback.**] **
    **Tests_SRS_DEVICECLIENTCONFIG_25_022: [**The function shall return the current DirectMethod message context.**] **
     */
    @Test
    public void getAndSetDeviceMethodMessageCallbackAndContextsMatch()
            throws URISyntaxException, IOException
    {
        MessageCallback mockCallback = mock(MessageCallback.class);
        final String iotHubHostname = "test.iothubhostname";
        final String deviceId = "test-deviceid";
        final String deviceKey = "test-devicekey";
        final String sharedAccessToken = null;
        final IotHubConnectionString iotHubConnectionString =
                TestReflection.newInstance(IotHubConnectionString.class,
                        new Class[] {String.class, String.class, String.class, String.class},
                        iotHubHostname,
                        deviceId,
                        deviceKey,
                        sharedAccessToken);

        ClientConfiguration config = new ClientConfiguration(iotHubConnectionString, IotHubClientProtocol.AMQPS);
        Object context = new Object();
        config.setDirectMethodsMessageCallback(mockCallback, context);
        Object testContext = config.getDirectMethodsMessageContext();

        assertThat(testContext, is(context));
        assertEquals(config.getDirectMethodsMessageCallback(), mockCallback);
    }

    @Test
    public void getAndSetDeviceMethodAndTwinMessageCallbackAndContextsMatch()
            throws URISyntaxException, IOException
    {
        MessageCallback mockCallback = mock(MessageCallback.class);
        final String iotHubHostname = "test.iothubhostname";
        final String deviceId = "test-deviceid";
        final String deviceKey = "test-devicekey";
        final String sharedAccessToken = null;
        final IotHubConnectionString iotHubConnectionString =
                TestReflection.newInstance(IotHubConnectionString.class,
                        new Class[] {String.class, String.class, String.class, String.class},
                        iotHubHostname,
                        deviceId,
                        deviceKey,
                        sharedAccessToken);

        ClientConfiguration config = new ClientConfiguration(iotHubConnectionString, IotHubClientProtocol.AMQPS);
        Object dMContext = new Object();
        config.setDirectMethodsMessageCallback(mockCallback, dMContext);
        Object testContextDM = config.getDirectMethodsMessageContext();

        Object dTcontext = new Object();
        config.setDeviceTwinMessageCallback(mockCallback, dTcontext);
        Object testContextDT = config.getDeviceTwinMessageContext();

        assertThat(testContextDT, is(dTcontext));
        assertEquals(config.getDeviceTwinMessageCallback(), mockCallback);

        assertThat(testContextDM, is(dMContext));
        assertEquals(config.getDirectMethodsMessageCallback(), mockCallback);
    }

    @Test
    public void getReadTimeoutMillis()
    {
        final String iotHubHostname = "test.iothubhostname";
        final String deviceId = "test-deviceid";
        final String deviceKey = "test-devicekey";
        final String sharedAccessToken = null;
        final IotHubConnectionString iotHubConnectionString =
                TestReflection.newInstance(IotHubConnectionString.class,
                        new Class[] {String.class, String.class, String.class, String.class},
                        iotHubHostname,
                        deviceId,
                        deviceKey,
                        sharedAccessToken);

        ClientConfiguration config = new ClientConfiguration(iotHubConnectionString, IotHubClientProtocol.AMQPS);
        int testReadTimeoutMillis = config.getHttpsReadTimeout();

        final int expectedDefaultReadTimeoutMillis = 240000;
        assertThat(testReadTimeoutMillis, is(expectedDefaultReadTimeoutMillis));

        int newValue = 444;
        config.setHttpsReadTimeout(newValue);

        assertThat(config.getHttpsReadTimeout(), is(newValue));
    }

    @Test
    public void getConnectTimeoutMillis()
    {
        final String iotHubHostname = "test.iothubhostname";
        final String deviceId = "test-deviceid";
        final String deviceKey = "test-devicekey";
        final String sharedAccessToken = null;
        final IotHubConnectionString iotHubConnectionString =
                TestReflection.newInstance(IotHubConnectionString.class,
                        new Class[] {String.class, String.class, String.class, String.class},
                        iotHubHostname,
                        deviceId,
                        deviceKey,
                        sharedAccessToken);

        ClientConfiguration config = new ClientConfiguration(iotHubConnectionString, IotHubClientProtocol.AMQPS);
        int testConnectTimeoutMillis = config.getHttpsConnectTimeout();

        final int expectedDefaultConnectTimeoutMillis = 0;
        assertThat(testConnectTimeoutMillis, is(expectedDefaultConnectTimeoutMillis));

        int newValue = 444;
        config.setHttpsConnectTimeout(newValue);

        assertThat(config.getHttpsConnectTimeout(), is(newValue));
    }

    //Tests_SRS_DEVICECLIENTCONFIG_25_038: [The function shall save useWebsocket.]
    @Test
    public void setWebsocketEnabledSets() throws URISyntaxException, IOException
    {
        final String iotHubHostname = "test.iothubhostname";
        final String deviceId = "test-deviceid";
        final String deviceKey = "test-devicekey";
        final String sharedAccessToken = null;
        final IotHubConnectionString iotHubConnectionString =
                TestReflection.newInstance(IotHubConnectionString.class,
                        new Class[] {String.class, String.class, String.class, String.class},
                        iotHubHostname,
                        deviceId,
                        deviceKey,
                        sharedAccessToken);

        ClientConfiguration config = new ClientConfiguration(iotHubConnectionString, IotHubClientProtocol.AMQPS);
        config.setUseWebsocket(true);
        assertTrue(config.isUsingWebsocket());
    }

    //Tests_SRS_DEVICECLIENTCONFIG_25_037: [The function shall return the true if websocket is enabled, false otherwise.]
    @Test
    public void getWebsocketEnabledGets() throws URISyntaxException, IOException
    {
        final String iotHubHostname = "test.iothubhostname";
        final String deviceId = "test-deviceid";
        final String deviceKey = "test-devicekey";
        final String sharedAccessToken = null;
        final IotHubConnectionString iotHubConnectionString =
                TestReflection.newInstance(IotHubConnectionString.class,
                        new Class[] {String.class, String.class, String.class, String.class},
                        iotHubHostname,
                        deviceId,
                        deviceKey,
                        sharedAccessToken);

        ClientConfiguration config = new ClientConfiguration(iotHubConnectionString, IotHubClientProtocol.AMQPS);
        config.setUseWebsocket(true);
        assertTrue(config.isUsingWebsocket());
    }

    // Tests_SRS_DEVICECLIENTCONFIG_11_013: [The function shall return 180s.]
    @Test
    public void getMessageLockTimeoutSecsReturnsConstant()
            throws URISyntaxException, IOException
    {
        final String iotHubHostname = "test.iothubhostname";
        final String deviceId = "test-deviceid";
        final String deviceKey = "test-devicekey";
        final String sharedAccessToken = null;
        final IotHubConnectionString iotHubConnectionString =
                TestReflection.newInstance(IotHubConnectionString.class,
                        new Class[] {String.class, String.class, String.class, String.class},
                        iotHubHostname,
                        deviceId,
                        deviceKey,
                        sharedAccessToken);

        ClientConfiguration config = new ClientConfiguration(iotHubConnectionString, IotHubClientProtocol.AMQPS);
        int testMessageLockTimeoutSecs = config.getMessageLockTimeoutSecs();

        final int expectedMessageLockTimeoutSecs = 180;
        assertThat(testMessageLockTimeoutSecs,
                is(expectedMessageLockTimeoutSecs));
    }

    // Tests_SRS_DEVICECLIENTCONFIG_21_034: [If the provided `iotHubConnectionString` is null,
    // the constructor shall throw IllegalArgumentException.]
    @Test(expected = IllegalArgumentException.class)
    public void constructorFailsNullConnectionString()
    {
        ClientConfiguration config = new ClientConfiguration((IotHubConnectionString) null, IotHubClientProtocol.AMQPS);
    }

    //Tests_SRS_DEVICECLIENTCONFIG_34_039: [This function shall return the type of authentication that the config is set up to use.]
    @Test
    public void getAuthenticationTypeWorks() throws IOException
    {
        //arrange
        ClientConfiguration config = new ClientConfiguration(mockSasTokenSoftwareAuthentication, IotHubClientProtocol.AMQPS, null);

        ClientConfiguration.AuthType expectedAuthType = ClientConfiguration.AuthType.SAS_TOKEN;

        //act
        ClientConfiguration.AuthType actualAuthType = config.getAuthenticationType();

        //assert
        assertEquals(expectedAuthType, actualAuthType);
    }

    @Test
    public void constructorWithSSLContextBuildsX509SoftwareAuthenticationProvider()
    {
        SSLContext mockSSLContext = mock(SSLContext.class);
        final String hostname = "hostname";
        final String gatewayhostname = "gatewayhostname";
        final String deviceId = "deviceId";
        final String moduleId = "moduleId";
        when(mockIotHubConnectionString.isUsingX509()).thenReturn(true);
        when(mockIotHubConnectionString.getHostName()).thenReturn(hostname);
        when(mockIotHubConnectionString.getGatewayHostName()).thenReturn(gatewayhostname);
        when(mockIotHubConnectionString.getDeviceId()).thenReturn(deviceId);
        when(mockIotHubConnectionString.getModuleId()).thenReturn(moduleId);

        new ClientConfiguration(mockIotHubConnectionString, IotHubClientProtocol.AMQPS, mockSSLContext);

        assertEquals(1, argumentsIotHubX509SoftwareAuthenticationProvider.size());
        assertEquals(hostname, argumentsIotHubX509SoftwareAuthenticationProvider.get(0).get(0));
        assertEquals(gatewayhostname, argumentsIotHubX509SoftwareAuthenticationProvider.get(0).get(1));
        assertEquals(deviceId, argumentsIotHubX509SoftwareAuthenticationProvider.get(0).get(2));
        assertEquals(moduleId, argumentsIotHubX509SoftwareAuthenticationProvider.get(0).get(3));
        assertEquals(mockSSLContext, argumentsIotHubX509SoftwareAuthenticationProvider.get(0).get(4));

        verify(mockIotHubConnectionString, atLeastOnce()).isUsingX509();
        verify(mockIotHubConnectionString, atLeastOnce()).getHostName();
        verify(mockIotHubConnectionString, atLeastOnce()).getGatewayHostName();
        verify(mockIotHubConnectionString, atLeastOnce()).getDeviceId();
        verify(mockIotHubConnectionString, atLeastOnce()).getModuleId();
    }

    @Test
    public void constructorWithSSLContextBuildsSasSoftwareAuthenticationProvider()
    {
        SSLContext mockSSLContext = mock(SSLContext.class);
        final String hostname = "hostname";
        final String gatewayhostname = "gatewayhostname";
        final String deviceId = "deviceId";
        final String moduleId = "moduleId";
        final String sharedAccessKey = "sharedAccessKey";
        final String sharedAccessToken = "sharedAccessToken";
        when(mockIotHubConnectionString.isUsingX509()).thenReturn(false);
        when(mockIotHubConnectionString.getHostName()).thenReturn(hostname);
        when(mockIotHubConnectionString.getGatewayHostName()).thenReturn(gatewayhostname);
        when(mockIotHubConnectionString.getDeviceId()).thenReturn(deviceId);
        when(mockIotHubConnectionString.getModuleId()).thenReturn(moduleId);
        when(mockIotHubConnectionString.getSharedAccessKey()).thenReturn(sharedAccessKey);
        when(mockIotHubConnectionString.getSharedAccessToken()).thenReturn(sharedAccessToken);

        new ClientConfiguration(mockIotHubConnectionString, IotHubClientProtocol.AMQPS, mockSSLContext);

        assertEquals(1, argumentsIotHubSasTokenSoftwareAuthenticationProvider.size());
        assertEquals(hostname, argumentsIotHubSasTokenSoftwareAuthenticationProvider.get(0).get(0));
        assertEquals(gatewayhostname, argumentsIotHubSasTokenSoftwareAuthenticationProvider.get(0).get(1));
        assertEquals(deviceId, argumentsIotHubSasTokenSoftwareAuthenticationProvider.get(0).get(2));
        assertEquals(moduleId, argumentsIotHubSasTokenSoftwareAuthenticationProvider.get(0).get(3));
        assertEquals(sharedAccessKey, argumentsIotHubSasTokenSoftwareAuthenticationProvider.get(0).get(4));
        assertEquals(sharedAccessToken, argumentsIotHubSasTokenSoftwareAuthenticationProvider.get(0).get(5));
        assertEquals(mockSSLContext, argumentsIotHubSasTokenSoftwareAuthenticationProvider.get(0).get(6));

        verify(mockIotHubConnectionString, atLeastOnce()).isUsingX509();
        verify(mockIotHubConnectionString, atLeastOnce()).getHostName();
        verify(mockIotHubConnectionString, atLeastOnce()).getGatewayHostName();
        verify(mockIotHubConnectionString, atLeastOnce()).getDeviceId();
        verify(mockIotHubConnectionString, atLeastOnce()).getModuleId();
        verify(mockIotHubConnectionString, atLeastOnce()).getSharedAccessKey();
        verify(mockIotHubConnectionString, atLeastOnce()).getSharedAccessToken();
    }

    // Tests_SRS_DEVICECLIENTCONFIG_12_002: [If the authentication type is X509 the constructor shall throw an IllegalArgumentException.]
    @Test (expected = IllegalArgumentException.class)
    public void constructorWithX509AuthThrows() throws IOException
    {
        IotHubConnectionString mockIotHubConnectionString = mock(IotHubConnectionString.class);
        //act
        new ClientConfiguration((IotHubConnectionString) null, IotHubClientProtocol.AMQPS);
    }

    //Tests_SRS_DEVICECLIENTCONFIG_34_076: [If the provided `iotHubConnectionString` uses x509 authentication, the constructor shall throw an IllegalArgumentException.]
    @Test
    public void constructorForSasTokenRejectsX509ConnectionStrings()
    {
        //arrange
        when(mockIotHubConnectionString.isUsingX509()).thenReturn(true);

        //act
        assertThrows(IllegalArgumentException.class,
            () -> new ClientConfiguration(mockIotHubConnectionString, IotHubClientProtocol.AMQPS));
        org.mockito.InOrder order = inOrder(mockIotHubConnectionString);
        order.verify(mockIotHubConnectionString, times(1)).isUsingX509();
    }

    // Tests_SRS_DEVICECLIENTCONFIG_34_078: [This function shall return the saved IotHubSasTokenAuthenticationProvider object.]
    @Test
    public void getIotHubSasTokenAuthenticationWorks()
    {
        //arrange

        when(mockIotHubConnectionString.isUsingX509()).thenReturn(false);
        ClientConfiguration config = new ClientConfiguration(mockIotHubConnectionString, IotHubClientProtocol.AMQPS);
        TestReflection.setField(config, "authenticationProvider", mockSasTokenAuthentication);

        //act
        IotHubSasTokenAuthenticationProvider auth = config.getSasTokenAuthentication();

        //assert
        assertEquals(mockSasTokenAuthentication, auth);
    }

    //Tests_SRS_DEVICECLIENTCONFIG_34_080: [If the provided connectionString or security provider is null, an IllegalArgumentException shall be thrown.]
    @Test (expected = IllegalArgumentException.class)
    public void securityProviderConstructorThrowsForNullConnectionString() throws IOException
    {
        //act
        new ClientConfiguration(null, mockSecurityProvider, IotHubClientProtocol.AMQPS);
    }

    //Tests_SRS_DEVICECLIENTCONFIG_34_080: [If the provided connectionString or security provider is null, an IllegalArgumentException shall be thrown.]
    @Test (expected = IllegalArgumentException.class)
    public void securityProviderConstructorThrowsForNullSecurityProvider() throws IOException
    {
        //act
        new ClientConfiguration(mockIotHubConnectionString, null, IotHubClientProtocol.AMQPS);
    }

    //Tests_SRS_DEVICECLIENTCONFIG_34_082: [If the provided security provider is a SecurityProviderX509 instance, this function shall set its auth type to X509 and create its IotHubX509AuthenticationProvider instance using the security provider's ssl context.]
    @Test
    public void securityProviderConstructorWithX509Success() throws SecurityProviderException, IOException
    {
        //arrange
        when(mockSecurityProviderX509.getSSLContext()).thenReturn(mockSSLContext);
        when(mockIotHubConnectionString.getHostName()).thenReturn("hostname");
        when(mockIotHubConnectionString.getGatewayHostName()).thenReturn("gatewayHostname");
        when(mockIotHubConnectionString.getDeviceId()).thenReturn("deviceId");
        when(mockIotHubConnectionString.getModuleId()).thenReturn("moduleId");

        //act
        ClientConfiguration config = new ClientConfiguration(mockIotHubConnectionString, mockSecurityProviderX509, IotHubClientProtocol.AMQPS);

        //assert
        assertEquals(1, constructedIotHubX509HardwareAuthenticationProvider.constructed().size());

        assertEquals(1, argumentsIotHubX509HardwareAuthenticationProvider.size());
        assertEquals("hostname", argumentsIotHubX509HardwareAuthenticationProvider.get(0).get(0));
        assertEquals("gatewayHostname", argumentsIotHubX509HardwareAuthenticationProvider.get(0).get(1));
        assertEquals("deviceId", argumentsIotHubX509HardwareAuthenticationProvider.get(0).get(2));
        assertEquals("moduleId", argumentsIotHubX509HardwareAuthenticationProvider.get(0).get(3));
        assertEquals(mockSecurityProviderX509, argumentsIotHubX509HardwareAuthenticationProvider.get(0).get(4));
    }

    //Tests_SRS_DEVICECLIENTCONFIG_34_083: [If the provided security provider is a SecurityProviderTpm instance, this function shall set its auth type to SAS and create its IotHubSasTokenAuthenticationProvider instance using the security provider.]
    @Test
    public void securityClientConstructorWithTPMSuccess() throws SecurityProviderException, IOException
    {
        //arrange
        when(mockIotHubConnectionString.getHostName()).thenReturn(expectedHostname);
        when(mockIotHubConnectionString.getDeviceId()).thenReturn(expectedDeviceId);
        when(mockIotHubConnectionString.getModuleId()).thenReturn(expectedModuleId);

        //act
        ClientConfiguration config = new ClientConfiguration(mockIotHubConnectionString, mockSecurityProviderTpm, IotHubClientProtocol.AMQPS);

        //assert
        assertEquals(1, constructedIotHubSasTokenHardwareAuthenticationProvider.constructed().size());

        assertEquals(1, argumentsIotHubSasTokenHardwareAuthenticationProvider.size());
        assertEquals(expectedHostname, argumentsIotHubSasTokenHardwareAuthenticationProvider.get(0).get(0));
        assertEquals(null, argumentsIotHubSasTokenHardwareAuthenticationProvider.get(0).get(1));
        assertEquals(expectedDeviceId, argumentsIotHubSasTokenHardwareAuthenticationProvider.get(0).get(2));
        assertEquals(expectedModuleId, argumentsIotHubSasTokenHardwareAuthenticationProvider.get(0).get(3));
        assertEquals(mockSecurityProviderTpm, argumentsIotHubSasTokenHardwareAuthenticationProvider.get(0).get(4));

        verify(mockIotHubConnectionString, atLeastOnce()).getHostName();
        verify(mockIotHubConnectionString, atLeastOnce()).getDeviceId();
        verify(mockIotHubConnectionString, atLeastOnce()).getModuleId();
    }

    @Test
    public void securityClientConstructorWithSASSuccess() throws SecurityProviderException, IOException
    {
        //arrange
        when(mockIotHubConnectionString.getHostName()).thenReturn(expectedHostname);
        when(mockIotHubConnectionString.getDeviceId()).thenReturn(expectedDeviceId);
        when(mockIotHubConnectionString.getModuleId()).thenReturn(expectedModuleId);

        //act
        ClientConfiguration config = new ClientConfiguration(mockIotHubConnectionString, mockSecurityProviderSymKey, IotHubClientProtocol.AMQPS);

        //assert
        assertEquals(1, constructedIotHubSasTokenSoftwareAuthenticationProvider.constructed().size());

        assertEquals(1, argumentsIotHubSasTokenSoftwareAuthenticationProvider.size());
        assertEquals(expectedHostname, argumentsIotHubSasTokenSoftwareAuthenticationProvider.get(0).get(0));
        assertEquals(null, argumentsIotHubSasTokenSoftwareAuthenticationProvider.get(0).get(1));
        assertEquals(expectedDeviceId, argumentsIotHubSasTokenSoftwareAuthenticationProvider.get(0).get(2));
        assertEquals(expectedModuleId, argumentsIotHubSasTokenSoftwareAuthenticationProvider.get(0).get(3));
        assertEquals(new String(mockSecurityProviderSymKey.getSymmetricKey(), StandardCharsets.UTF_8), argumentsIotHubSasTokenSoftwareAuthenticationProvider.get(0).get(4));
        assertEquals(null, argumentsIotHubSasTokenSoftwareAuthenticationProvider.get(0).get(5));

        verify(mockIotHubConnectionString, atLeastOnce()).getHostName();
        verify(mockIotHubConnectionString, atLeastOnce()).getDeviceId();
        verify(mockIotHubConnectionString, atLeastOnce()).getModuleId();
    }

    //Tests_SRS_DEVICECLIENTCONFIG_34_084: [If the provided security provider is neither a SecurityProviderX509 instance nor a SecurityProviderTpm instance, this function shall throw an UnsupportedOperationException.]
    @Test (expected = UnsupportedOperationException.class)
    public void securityProviderConstructorThrowsForUnknownSecurityProviderImplementation() throws SecurityProviderException, IOException
    {
        //arrange
        when(mockIotHubConnectionString.getHostName()).thenReturn(expectedHostname);
        when(mockIotHubConnectionString.getDeviceId()).thenReturn(expectedDeviceId);

        //act
        ClientConfiguration config = new ClientConfiguration(mockIotHubConnectionString, mockSecurityProvider, IotHubClientProtocol.AMQPS);
    }

    //Tests_SRS_DEVICECLIENTCONFIG_28_001: [The class shall have ExponentialBackOff as the default retryPolicy.]
    @Test
    public void constructorWithExponentialBackOffAsDefaultPolicy()
    {
        //act
        ClientConfiguration config = new ClientConfiguration(mockIotHubConnectionString, IotHubClientProtocol.AMQPS);

        //assert
        assertEquals(TestReflection.getField(config, "retryPolicy").getClass(), ExponentialBackoffWithJitter.class);
    }

    //Tests_SRS_DEVICECLIENTCONFIG_28_002: [This function shall throw IllegalArgumentException retryPolicy is null.]
    @Test (expected = NullPointerException.class)
    public void setRetryPolicyThrowsIfNull()
    {
        //arrange
        ClientConfiguration config = new ClientConfiguration(mockIotHubConnectionString, IotHubClientProtocol.AMQPS);

        //act
        config.setRetryPolicy(null);
    }

    //Tests_SRS_DEVICECLIENTCONFIG_28_003: [This function shall set retryPolicy.]
    @Test
    public void setRetryPolicySetPolicy()
    {
        //arrange
        ClientConfiguration config = new ClientConfiguration(mockIotHubConnectionString, IotHubClientProtocol.AMQPS);

        //act
        config.setRetryPolicy(mockRetryPolicy);

        //assert
        assertEquals(TestReflection.getField(config, "retryPolicy"), mockRetryPolicy);
    }

    //Tests_SRS_DEVICECLIENTCONFIG_28_004: [This function shall return the saved RetryPolicy object.]
    @Test
    public void getRetryPolicyReturnsSavedPolicy()
    {
        //arrange
        ClientConfiguration config = new ClientConfiguration(mockIotHubConnectionString, IotHubClientProtocol.AMQPS);
        TestReflection.setField(config, "retryPolicy", mockRetryPolicy);

        //act
        RetryPolicy actual = config.getRetryPolicy();

        //assert
        assertEquals(mockRetryPolicy, actual);
    }

    //Tests_SRS_DEVICECLIENTCONFIG_34_030: [If the provided timeout is 0 or negative, this function shall throw an IllegalArgumentException.]
    @Test (expected = IllegalArgumentException.class)
    public void setOperationTimeoutThrowsForNegativeTimeout()
    {
        //arrange
        ClientConfiguration config = new ClientConfiguration(mockIotHubConnectionString, IotHubClientProtocol.AMQPS);

        //act
        TestReflection.invoke(config, "setOperationTimeout", new Class[] {long.class}, -1);
    }

    //Tests_SRS_DEVICECLIENTCONFIG_34_030: [If the provided timeout is 0 or negative, this function shall throw an IllegalArgumentException.]
    @Test (expected = IllegalArgumentException.class)
    public void setOperationTimeoutThrowsForZeroTimeout()
    {
        //arrange
        ClientConfiguration config = new ClientConfiguration(mockIotHubConnectionString, IotHubClientProtocol.AMQPS);

        //act
        TestReflection.invoke(config, "setOperationTimeout", new Class[] {long.class}, 0);
    }

    //Tests_SRS_DEVICECLIENTCONFIG_34_031: [This function shall save the provided operation timeout.]
    @Test
    public void setOperationTimeoutSavesTimeout()
    {
        //arrange
        final long expectedOperationTimeout = 1234;
        ClientConfiguration config = new ClientConfiguration(mockIotHubConnectionString, IotHubClientProtocol.AMQPS);

        //act
        TestReflection.invoke(config, "setOperationTimeout", new Class[] {long.class}, expectedOperationTimeout);

        //assert
        long actualTimeout = TestReflection.getField(config, "operationTimeout");
        assertEquals(expectedOperationTimeout, actualTimeout);
    }

    //Tests_SRS_DEVICECLIENTCONFIG_34_032: [This function shall return the saved operation timeout.]
    @Test
    public void getDeviceOperationTimeoutReturnsTimeout()
    {
        //arrange
        final long expectedOperationTimeout = 1234;
        ClientConfiguration config = new ClientConfiguration(mockIotHubConnectionString, IotHubClientProtocol.AMQPS);
        TestReflection.setField(config, "operationTimeout", expectedOperationTimeout);

        //act
        long actual = config.getOperationTimeout();

        //assert
        assertEquals(expectedOperationTimeout, actual);
    }

    //Tests_SRS_DEVICECLIENTCONFIG_34_040: [This function shall return the saved product info.]
    @Test
    public void getProductInfoReturnsSavedProductInfo()
    {
        //arrange
        ClientConfiguration config = new ClientConfiguration(mockIotHubConnectionString, IotHubClientProtocol.AMQPS);
        TestReflection.setField(config, "productInfo", mockedProductInfo);

        //act
        ProductInfo actualProductInfo = config.getProductInfo();

        //assert
        assertEquals(mockedProductInfo, actualProductInfo);
    }

    //Tests_SRS_DEVICECLIENTCONFIG_34_041: [This function shall save a new default product info.]
    @Test
    public void ConstructorSavesNewProductInfo()
    {
        //act
        ClientConfiguration config = new ClientConfiguration(mockIotHubConnectionString, IotHubClientProtocol.AMQPS);

        //assert
        assertNotNull(TestReflection.getField(config, "productInfo"));
        assertEquals(1, constructedProductInfo.constructed().size());

        assertEquals(1, argumentsProductInfo.size());
    }

    //Tests_SRS_DEVICECLIENTCONFIG_34_043: [This function shall save a new default product info.]
    @Test
    public void ConstructorSecurityProviderSavesNewProductInfo() throws IOException
    {
        //act
        ClientConfiguration config = new ClientConfiguration(mockIotHubConnectionString, mockSecurityProviderTpm, IotHubClientProtocol.AMQPS);

        //assert
        assertNotNull(TestReflection.getField(config, "productInfo"));
        assertEquals(1, constructedProductInfo.constructed().size());

        assertEquals(1, argumentsProductInfo.size());
    }

    //Tests_SRS_DEVICECLIENTCONFIG_34_044: [The function shall map the provided inputName to the callback and context in the saved inputChannelMessageCallbacks map.]
    @Test
    public void setMessageCallbackWithInput()
    {
        //arrange
        final String inputName = "someInputName";
        final Object context = new Object();
        ClientConfiguration config = new ClientConfiguration(mockIotHubConnectionString, IotHubClientProtocol.AMQPS);

        //act
        config.setMessageCallback(inputName, mockedMessageCallback, context);

        //assert
        Map<String, Pair<MessageCallback, Object>> actualMap = TestReflection.getField(config, "inputChannelMessageCallbacks");
        assertNotNull(actualMap);
        assertTrue(actualMap.containsKey(inputName));
        assertEquals(actualMap.get(inputName).getKey(), mockedMessageCallback);
        assertEquals(actualMap.get(inputName).getValue(), context);
    }

    // Tests_SRS_DEVICECLIENTCONFIG_34_058: [If the provided inputName is already saved in the message callbacks map, and the provided callback is null, this function
    // shall remove the inputName from the message callbacks map.]
    @Test
    public void setMessageCallbackWithInputCanRemoveInput()
    {
        //arrange
        final String inputName = "someInputName";
        final Object context = new Object();
        ClientConfiguration config = new ClientConfiguration(mockIotHubConnectionString, IotHubClientProtocol.AMQPS);
        config.setMessageCallback(inputName, mockedMessageCallback, context);

        //act
        config.setMessageCallback(inputName, null, null);

        //assert
        Map<String, Pair<MessageCallback, Object>> actualMap = TestReflection.getField(config, "inputChannelMessageCallbacks");
        assertNotNull(actualMap);
        assertFalse(actualMap.containsKey(inputName));
    }

    @Test
    public void setProxySettingsSets()
    {
        ProxySettings mockedProxySettings = mock(ProxySettings.class);
        //arrange
        ClientConfiguration config = new ClientConfiguration(mockIotHubConnectionString, IotHubClientProtocol.AMQPS);

        //act
        config.setProxySettings(mockedProxySettings);

        //assert
        ProxySettings savedProxySettings = TestReflection.getField(config, "proxySettings");
        assertEquals(mockedProxySettings, savedProxySettings);
    }

    @Test
    public void getProxyHostnameGets()
    {
        ProxySettings mockedProxySettings = mock(ProxySettings.class);
        //arrange
        ClientConfiguration config = new ClientConfiguration(mockIotHubConnectionString, IotHubClientProtocol.AMQPS);
        TestReflection.setField(config, "proxySettings", mockedProxySettings);

        //act
        ProxySettings actualProxySettings = config.getProxySettings();

        //assert
        assertEquals(mockedProxySettings, actualProxySettings);
    }
}
