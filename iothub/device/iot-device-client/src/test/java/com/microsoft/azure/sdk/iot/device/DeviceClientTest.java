// Copyright (c) Microsoft. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

package com.microsoft.azure.sdk.iot.device;

import com.microsoft.azure.sdk.iot.device.auth.IotHubAuthenticationProvider;
import com.microsoft.azure.sdk.iot.device.auth.IotHubSasTokenAuthenticationProvider;
import com.microsoft.azure.sdk.iot.device.exceptions.IotHubClientException;
import com.microsoft.azure.sdk.iot.provisioning.security.SecurityProvider;
import org.junit.Test;
import java.util.Collections;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.After;
import org.mockito.MockedConstruction;
import org.mockito.exceptions.base.MockitoException;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.AdditionalAnswers.delegatesTo;
import com.microsoft.azure.sdk.iot.test.TestReflection;

import java.io.IOException;
import java.net.URISyntaxException;

import static com.microsoft.azure.sdk.iot.device.DeviceClientType.SINGLE_CLIENT;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/**
 * Unit tests for DeviceClient.
 * Methods: 100%
 * Lines: 98%
 */
public class DeviceClientTest
{
    private MockedConstruction<IotHubConnectionString> constructedIotHubConnectionString;
    private final List<List<?>> argumentsIotHubConnectionString = new ArrayList<>();
    private MockedConstruction<ClientConfiguration> constructedClientConfiguration;
    private final List<List<?>> argumentsClientConfiguration = new ArrayList<>();
    private MockedConstruction<DeviceIO> constructedDeviceIO;
    private final List<List<?>> argumentsDeviceIO = new ArrayList<>();

    @Before
    public void setUpMockito() throws Exception
    {
        constructedIotHubConnectionString = mockConstruction(IotHubConnectionString.class, withSettings().defaultAnswer(delegatesTo(mockIotHubConnectionString)), (mock, context) -> argumentsIotHubConnectionString.add(context.arguments()));
        constructedClientConfiguration = mockConstruction(ClientConfiguration.class, withSettings().defaultAnswer(delegatesTo(mockConfig)), (mock, context) -> argumentsClientConfiguration.add(context.arguments()));
        constructedDeviceIO = mockConstruction(DeviceIO.class, withSettings().defaultAnswer(delegatesTo(mockDeviceIO)), (mock, context) -> argumentsDeviceIO.add(context.arguments()));
    }

    @After
    public void tearDownMockito()
    {
        constructedDeviceIO.closeOnDemand();
        constructedClientConfiguration.closeOnDemand();
        constructedIotHubConnectionString.closeOnDemand();
    }

    ClientConfiguration mockConfig = mock(ClientConfiguration.class);

    IotHubConnectionString mockIotHubConnectionString = mock(IotHubConnectionString.class);

    DeviceIO mockDeviceIO = mock(DeviceIO.class);

    FileUpload mockFileUpload = mock(FileUpload.class);

    IotHubAuthenticationProvider mockIotHubAuthenticationProvider = mock(IotHubAuthenticationProvider.class);

    IotHubSasTokenAuthenticationProvider mockIotHubSasTokenAuthenticationProvider = mock(IotHubSasTokenAuthenticationProvider.class);

    SecurityProvider mockSecurityProvider = mock(SecurityProvider.class);

    IotHubConnectionStatusChangeCallback mockedIotHubConnectionStatusChangeCallback = mock(IotHubConnectionStatusChangeCallback.class);

    ProductInfo mockedProductInfo = mock(ProductInfo.class);

    private static final long SEND_PERIOD_MILLIS = 10L;
    private static final long RECEIVE_PERIOD_MILLIS_AMQPS = 10L;

    @Test
    public void constructorWithClientOptionsSuccess() throws URISyntaxException
    {
        // arrange
        final String connString =
                "HostName=iothub.device.com;deviceId=testdevice;x509=true";
        final IotHubClientProtocol protocol = IotHubClientProtocol.AMQPS_WS;

        ClientOptions options = ClientOptions.builder().build();

        // act
        final DeviceClient client = new DeviceClient(connString, protocol, options);

        // assert
        DeviceClientType deviceClientType = TestReflection.getField(client, "deviceClientType");
        assertEquals(SINGLE_CLIENT, deviceClientType);
        assertEquals(1, constructedClientConfiguration.constructed().size());

        assertEquals(1, argumentsClientConfiguration.size());
        assertEquals(1, argumentsIotHubConnectionString.size());
        assertEquals(connString, argumentsIotHubConnectionString.get(0).get(0));
        assertEquals(constructedIotHubConnectionString.constructed().get(0), argumentsClientConfiguration.get(0).get(0));
        assertEquals(protocol, argumentsClientConfiguration.get(0).get(1));
        assertEquals(options, argumentsClientConfiguration.get(0).get(2));
    }

    //Tests_SRS_DEVICECLIENT_34_065: [The provided uri and device id will be used to create an iotHubConnectionString that will be saved in config.]
    //Tests_SRS_DEVICECLIENT_34_066: [The provided security provider will be saved in config.]
    //Tests_SRS_DEVICECLIENT_34_067: [The constructor shall initialize the IoT Hub transport for the protocol specified, creating a instance of the deviceIO.]
    @Test
    public void createFromSecurityProviderUsesUriAndDeviceIdAndSavesSecurityProviderAndCreatesDeviceIO() throws URISyntaxException, IOException
    {
        //arrange
        final String expectedUri = "some uri";
        final String expectedDeviceId = "some device id";
        final IotHubClientProtocol expectedProtocol = IotHubClientProtocol.HTTPS;

        //act
        new DeviceClient(expectedUri, expectedDeviceId, mockSecurityProvider, expectedProtocol, null);

        //assert
        assertEquals(Arrays.asList(expectedUri, expectedDeviceId, null, null),
            argumentsIotHubConnectionString.get(0));
        assertEquals(Arrays.asList(constructedIotHubConnectionString.constructed().get(0),
            mockSecurityProvider, expectedProtocol, null), argumentsClientConfiguration.get(0));
        assertEquals(Collections.singletonList(constructedClientConfiguration.constructed().get(0)),
            argumentsDeviceIO.get(0));

    }

    /* Tests_SRS_DEVICECLIENT_21_001: [The constructor shall interpret the connection string as a set of key-value pairs delimited by ';', using the object IotHubConnectionString.] */
    @Test
    public void constructorBadConnectionStringThrows() throws URISyntaxException, IOException
    {
        final String connString = "HostName=iothub.device.com;CredentialType=SharedAccessKey;CredentialScope=Device;deviceId=testdevice;SharedAccessKey=adjkl234j52=;";
        constructedIotHubConnectionString.close();
        try (MockedConstruction<IotHubConnectionString> failingConnectionString = mockConstruction(
            IotHubConnectionString.class, (mock, context) -> {
                assertEquals(Collections.singletonList(connString), context.arguments());
                throw new IllegalArgumentException();
            }))
        {
            MockitoException failure = assertThrows(MockitoException.class,
                () -> new DeviceClient(connString, IotHubClientProtocol.AMQPS));
            assertTrue(failure.getCause() instanceof IllegalArgumentException);
            assertEquals(0, constructedClientConfiguration.constructed().size());
            assertEquals(0, constructedDeviceIO.constructed().size());
        }
    }

    /* Tests_SRS_DEVICECLIENT_21_002: [The constructor shall initialize the IoT Hub transport for the protocol specified, creating a instance of the deviceIO.] */
    @Test
    public void constructorBadDeviceIOThrows() throws URISyntaxException, IOException
    {
        final String connString = "HostName=iothub.device.com;CredentialType=SharedAccessKey;CredentialScope=Device;deviceId=testdevice;SharedAccessKey=adjkl234j52=;";
        constructedDeviceIO.close();
        try (MockedConstruction<DeviceIO> failingDeviceIO = mockConstruction(
            DeviceIO.class, (mock, context) -> {
                assertEquals(Collections.singletonList(constructedClientConfiguration.constructed().get(0)), context.arguments());
                throw new IllegalArgumentException();
            }))
        {
            MockitoException failure = assertThrows(MockitoException.class,
                () -> new DeviceClient(connString, IotHubClientProtocol.AMQPS));
            assertTrue(failure.getCause() instanceof IllegalArgumentException);
            assertEquals(1, constructedIotHubConnectionString.constructed().size());
            assertEquals(1, constructedClientConfiguration.constructed().size());
        }
    }

    /* Tests_SRS_DEVICECLIENT_21_003: [The constructor shall save the connection configuration using the object ClientConfiguration.] */
    @Test
    public void constructorBadDeviceClientConfigThrows() throws URISyntaxException, IOException
    {
        final String connString = "HostName=iothub.device.com;CredentialType=SharedAccessKey;CredentialScope=Device;deviceId=testdevice;SharedAccessKey=adjkl234j52=;";
        constructedClientConfiguration.close();
        try (MockedConstruction<ClientConfiguration> failingConfig = mockConstruction(
            ClientConfiguration.class, (mock, context) -> {
                assertEquals(Arrays.asList(constructedIotHubConnectionString.constructed().get(0), IotHubClientProtocol.AMQPS, null), context.arguments());
                throw new IllegalArgumentException();
            }))
        {
            MockitoException failure = assertThrows(MockitoException.class,
                () -> new DeviceClient(connString, IotHubClientProtocol.AMQPS));
            assertTrue(failure.getCause() instanceof IllegalArgumentException);
            assertEquals(1, constructedIotHubConnectionString.constructed().size());
            assertEquals(0, constructedDeviceIO.constructed().size());
        }
    }

    // Tests_SRS_DEVICECLIENT_21_006: [The open shall invoke super.open().]
    @Test
    public void openOpensDeviceIOSuccess() throws IOException, URISyntaxException, IotHubClientException
    {

        // arrange
        final String connString = "HostName=iothub.device.com;CredentialType=SharedAccessKey;deviceId=testdevice;"
                + "SharedAccessKey=adjkl234j52=";
        final IotHubClientProtocol protocol = IotHubClientProtocol.AMQPS;
        DeviceClient client = new DeviceClient(connString, protocol);

        // act
        client.open(false);

        // assert
        verify(mockDeviceIO).open(false);
    }

    //Tests_SRS_DEVICECLIENT_34_040: [If this object is not using a transport client, it shall invoke super.close().]
    @Test
    public void closeClosesTransportSuccess() throws IOException, URISyntaxException
    {

        // arrange
        final String connString = "HostName=iothub.device.com;CredentialType=SharedAccessKey;deviceId=testdevice;"
                + "SharedAccessKey=adjkl234j52=";
        final IotHubClientProtocol protocol = IotHubClientProtocol.AMQPS;
        DeviceClient client = new DeviceClient(connString, protocol);

        // act
        client.close();

        // assert
        verify(mockDeviceIO).close();
    }

    // Tests_SRS_DEVICECLIENT_34_075: [If the provided connection string contains a module id field, this function shall throw an UnsupportedOperationException.]
    @Test (expected = UnsupportedOperationException.class)
    public void ConstructorThrowsIfConnStringContainsModuleIdField() throws URISyntaxException
    {
        // arrange
        final String connString = "HostName=iothub.device.com;CredentialType=SharedAccessKey;deviceId=testdevice;"
                + "SharedAccessKey=adjkl234j52=";
        final IotHubClientProtocol protocol = IotHubClientProtocol.HTTPS;
        when(mockDeviceIO.isOpen()).thenReturn(true);
        when(mockDeviceIO.getProtocol()).thenReturn(IotHubClientProtocol.HTTPS);
        when(mockConfig.getAuthenticationType()).thenReturn(ClientConfiguration.AuthType.X509_CERTIFICATE);
        when(mockConfig.getModuleId()).thenReturn("any module id");

        //act
        new DeviceClient(connString, protocol);
    }

    // Tests_SRS_DEVICECLIENT_12_028: [The constructor shall shall set the config, deviceIO and tranportClient to null.]
    @Test
    public void unusedConstructor()
    {
        // act
        DeviceClient client = TestReflection.newInstance(DeviceClient.class);

        // assert
        assertNull(TestReflection.getField(client, "config"));
        assertNull(TestReflection.getField(client, "deviceIO"));
    }
}
