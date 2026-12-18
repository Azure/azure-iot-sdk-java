/*
 *  Copyright (c) Microsoft. All rights reserved.
 *  Licensed under the MIT license. See LICENSE file in the project root for full license information.
 */

package com.microsoft.azure.sdk.iot.device;

import com.microsoft.azure.sdk.iot.device.exceptions.IotHubClientException;
import com.microsoft.azure.sdk.iot.device.twin.*;
import com.microsoft.azure.sdk.iot.device.auth.IotHubAuthenticationProvider;
import com.microsoft.azure.sdk.iot.device.auth.IotHubSasTokenAuthenticationProvider;
import com.microsoft.azure.sdk.iot.device.transport.ExponentialBackoffWithJitter;
import com.microsoft.azure.sdk.iot.device.transport.RetryPolicy;
import com.microsoft.azure.sdk.iot.provisioning.security.SecurityProvider;
import com.microsoft.azure.sdk.iot.provisioning.security.exceptions.SecurityProviderException;
import org.junit.Test;
import java.util.Collections;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.After;
import org.mockito.MockedConstruction;
import org.mockito.exceptions.base.MockitoException;
import static org.mockito.Mockito.*;
import static org.mockito.AdditionalAnswers.delegatesTo;
import com.microsoft.azure.sdk.iot.test.TestReflection;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Unit tests for InternalClient.java
 * Methods: 89%
 * Lines: 93%
 */
public class InternalClientTest
{
    private final DirectMethod mockedMethod = mock(DirectMethod.class);
    private MockedConstruction<IotHubConnectionString> constructedIotHubConnectionString;
    private final List<List<?>> argumentsIotHubConnectionString = new ArrayList<>();
    private MockedConstruction<ClientConfiguration> constructedClientConfiguration;
    private final List<List<?>> argumentsClientConfiguration = new ArrayList<>();
    private MockedConstruction<DeviceIO> constructedDeviceIO;
    private final List<List<?>> argumentsDeviceIO = new ArrayList<>();
    private MockedConstruction<DirectMethod> constructedDirectMethod;
    private final List<List<?>> argumentsDirectMethod = new ArrayList<>();

    @Before
    public void setUpMockito() throws Exception
    {
        constructedIotHubConnectionString = mockConstruction(IotHubConnectionString.class, withSettings().defaultAnswer(delegatesTo(mockIotHubConnectionString)), (mock, context) -> argumentsIotHubConnectionString.add(context.arguments()));
        constructedClientConfiguration = mockConstruction(ClientConfiguration.class, withSettings().defaultAnswer(delegatesTo(mockConfig)), (mock, context) -> argumentsClientConfiguration.add(context.arguments()));
        constructedDeviceIO = mockConstruction(DeviceIO.class, withSettings().defaultAnswer(delegatesTo(mockDeviceIO)), (mock, context) -> argumentsDeviceIO.add(context.arguments()));
        constructedDirectMethod = mockConstruction(DirectMethod.class, withSettings().defaultAnswer(delegatesTo(mockedMethod)), (mock, context) -> argumentsDirectMethod.add(context.arguments()));
    }

    @After
    public void tearDownMockito()
    {
        constructedDirectMethod.closeOnDemand();
        constructedDeviceIO.closeOnDemand();
        constructedClientConfiguration.closeOnDemand();
        constructedIotHubConnectionString.closeOnDemand();
    }

    private static final Object NULL_OBJECT = null;

    MessageSentCallback mockedMessageSentCallback = mock(MessageSentCallback.class);

    ClientConfiguration mockConfig = mock(ClientConfiguration.class);

    IotHubConnectionString mockIotHubConnectionString = mock(IotHubConnectionString.class);

    DeviceIO mockDeviceIO = mock(DeviceIO.class);

    FileUpload mockFileUpload = mock(FileUpload.class);

    IotHubSasTokenAuthenticationProvider mockIotHubSasTokenAuthenticationProvider = mock(IotHubSasTokenAuthenticationProvider.class);

    IotHubAuthenticationProvider mockIotHubAuthenticationProvider = mock(IotHubAuthenticationProvider.class);

    SecurityProvider mockSecurityProvider = mock(SecurityProvider.class);

    IotHubConnectionStatusChangeCallback mockedIotHubConnectionStatusChangeCallback = mock(IotHubConnectionStatusChangeCallback.class);

    ProductInfo mockedProductInfo = mock(ProductInfo.class);

    ProxySettings mockProxySettings = mock(ProxySettings.class);

    /* Tests_SRS_INTERNALCLIENT_21_004: [If the connection string is null or empty, the function shall throw an IllegalArgumentException.] */
    @Test (expected = IllegalArgumentException.class)
    public void constructorNullConnectionStringThrows() throws URISyntaxException, IOException
    {
        //arrange
        final IotHubConnectionString mockIotHubConnectionString = null;
        final IotHubClientProtocol protocol = IotHubClientProtocol.AMQPS;

        // act
        new InternalClient(mockIotHubConnectionString, protocol, null);
    }

    //Tests_SRS_INTERNALCLIENT_34_065: [The provided uri and device id will be used to create an iotHubConnectionString that will be saved in config.]
    //Tests_SRS_INTERNALCLIENT_34_066: [The provided security provider will be saved in config.]
    //Tests_SRS_INTERNALCLIENT_34_067: [The constructor shall initialize the IoT Hub transport for the protocol specified, creating a instance of the deviceIO.]
    @Test
    public void createFromSecurityProviderUsesUriAndDeviceIdAndSavesSecurityProviderAndCreatesDeviceIO() throws URISyntaxException, SecurityProviderException, IOException
    {
        //arrange
        final String expectedUri = "some uri";
        final String expectedDeviceId = "some device id";
        final IotHubClientProtocol expectedProtocol = IotHubClientProtocol.HTTPS;

        //act
        new DeviceClient(expectedUri, expectedDeviceId, mockSecurityProvider, expectedProtocol);

        //assert
        assertEquals(1, constructedClientConfiguration.constructed().size());
        assertEquals(1, constructedDeviceIO.constructed().size());

        assertEquals(1, argumentsDeviceIO.size());
        assertEquals(1, argumentsClientConfiguration.size());
        assertEquals(1, argumentsIotHubConnectionString.size());
        assertEquals(expectedUri, argumentsIotHubConnectionString.get(0).get(0));
        assertEquals(expectedDeviceId, argumentsIotHubConnectionString.get(0).get(1));
        assertEquals(null, argumentsIotHubConnectionString.get(0).get(2));
        assertEquals(null, argumentsIotHubConnectionString.get(0).get(3));
        assertEquals(constructedIotHubConnectionString.constructed().get(0), argumentsClientConfiguration.get(0).get(0));
        assertEquals(mockSecurityProvider, argumentsClientConfiguration.get(0).get(1));
        assertEquals(null, argumentsClientConfiguration.get(0).get(3));
    }

    //Tests_SRS_INTERNALCLIENT_34_065: [The provided uri and device id will be used to create an iotHubConnectionString that will be saved in config.]
    //Tests_SRS_INTERNALCLIENT_34_066: [The provided security provider will be saved in config.]
    //Tests_SRS_INTERNALCLIENT_34_067: [The constructor shall initialize the IoT Hub transport for the protocol specified, creating a instance of the deviceIO.]
    @Test
    public void createFromSecurityProviderWithClientOptionsUsesUriAndDeviceIdAndSavesSecurityProviderAndCreatesDeviceIO() throws URISyntaxException, SecurityProviderException, IOException
    {
        //arrange
        final String expectedUri = "some uri";
        final String expectedDeviceId = "some device id";
        final IotHubClientProtocol expectedProtocol = IotHubClientProtocol.HTTPS;

        final ClientOptions clientOptions = ClientOptions.builder().build();
        //act
        final DeviceClient dc = new DeviceClient(expectedUri, expectedDeviceId, mockSecurityProvider, expectedProtocol, clientOptions);

        assertEquals(1, constructedClientConfiguration.constructed().size());

        assertEquals(1, argumentsClientConfiguration.size());
        assertEquals(1, argumentsIotHubConnectionString.size());
        assertEquals(expectedUri, argumentsIotHubConnectionString.get(0).get(0));
        assertEquals(expectedDeviceId, argumentsIotHubConnectionString.get(0).get(1));
        assertEquals(null, argumentsIotHubConnectionString.get(0).get(2));
        assertEquals(null, argumentsIotHubConnectionString.get(0).get(3));
        assertEquals(constructedIotHubConnectionString.constructed().get(0), argumentsClientConfiguration.get(0).get(0));
        assertEquals(mockSecurityProvider, argumentsClientConfiguration.get(0).get(1));
        assertEquals(clientOptions, argumentsClientConfiguration.get(0).get(3));
    }

    //Tests_SRS_INTERNALCLIENT_34_073: [If the provided securityProvider is null, this function shall throw an IllegalArgumentException.]
    @Test (expected = IllegalArgumentException.class)
    public void createFromSecurityProviderThrowForNullSecurityProvider() throws URISyntaxException, SecurityProviderException, IOException
    {
        //arrange
        final String expectedUri = "some uri";
        final String expectedDeviceId = "some device id";
        final IotHubClientProtocol expectedProtocol = IotHubClientProtocol.HTTPS;

        //act
        TestReflection.newInstance(InternalClient.class, new Class[] {String.class, String.class, SecurityProvider.class, IotHubClientProtocol.class, ClientOptions.class}, expectedUri, expectedDeviceId, null, expectedProtocol, null);
    }

    //Tests_SRS_INTERNALCLIENT_34_074: [If the provided uri is null, this function shall throw an IllegalArgumentException.]
    @Test (expected = IllegalArgumentException.class)
    public void createFromSecurityProviderThrowForNullUri() throws URISyntaxException, SecurityProviderException, IOException
    {
        //arrange
        final String expectedUri = "some uri";
        final String expectedDeviceId = "some device id";
        final IotHubClientProtocol expectedProtocol = IotHubClientProtocol.HTTPS;

        //act
        TestReflection.newInstance(InternalClient.class, new Class[] {String.class, String.class, SecurityProvider.class, IotHubClientProtocol.class, ClientOptions.class}, null, expectedDeviceId, mockSecurityProvider, expectedProtocol, null);
    }

    //Tests_SRS_INTERNALCLIENT_34_075: [If the provided deviceId is null, this function shall throw an IllegalArgumentException.]
    @Test (expected = IllegalArgumentException.class)
    public void createFromSecurityProviderThrowForNullDeviceId() throws URISyntaxException, SecurityProviderException, IOException
    {
        //arrange
        final String expectedUri = "some uri";
        final String expectedDeviceId = "some device id";
        final IotHubClientProtocol expectedProtocol = IotHubClientProtocol.HTTPS;

        //act
        TestReflection.newInstance(InternalClient.class, new Class[] {String.class, String.class, SecurityProvider.class, IotHubClientProtocol.class, ClientOptions.class}, expectedUri, null, mockSecurityProvider, expectedProtocol, null);
    }

    //Tests_SRS_INTERNALCLIENT_34_072: [If the provided protocol is null, this function shall throw an IllegalArgumentException.]
    @Test (expected = IllegalArgumentException.class)
    public void createFromSecurityProviderThrowForNullProtocol() throws URISyntaxException, SecurityProviderException, IOException
    {
        //arrange
        final String expectedUri = "some uri";
        final String expectedDeviceId = "some device id";

        //act
        TestReflection.newInstance(InternalClient.class, new Class[] {String.class, String.class, SecurityProvider.class, IotHubClientProtocol.class, ClientOptions.class}, expectedUri, expectedDeviceId, mockSecurityProvider, null, null);
    }

    /* Tests_SRS_INTERNALCLIENT_21_005: [If protocol is null, the function shall throw an IllegalArgumentException.] */
    @Test (expected = IllegalArgumentException.class)
    public void constructorNullProtocolThrows() throws URISyntaxException, IOException
    {
        //arrange
        final IotHubClientProtocol protocol = null;

        // act
        new InternalClient(mockIotHubConnectionString, protocol, null);
    }

    /* Tests_SRS_INTERNALCLIENT_21_002: [The constructor shall initialize the IoT Hub transport for the protocol specified, creating a instance of the deviceIO.] */
    @Test
    public void constructorBadDeviceIOThrows() throws URISyntaxException, IOException
    {
        constructedDeviceIO.close();
        try (MockedConstruction<DeviceIO> failingDeviceIO = mockConstruction(
            DeviceIO.class, (mock, context) -> {
                assertEquals(Collections.singletonList(constructedClientConfiguration.constructed().get(0)), context.arguments());
                throw new IllegalArgumentException();
            }))
        {
            MockitoException failure = assertThrows(MockitoException.class,
                () -> new InternalClient(mockIotHubConnectionString, IotHubClientProtocol.AMQPS, null));
            assertTrue(failure.getCause() instanceof IllegalArgumentException);
            assertEquals(1, constructedClientConfiguration.constructed().size());
            assertEquals(Arrays.asList(mockIotHubConnectionString, IotHubClientProtocol.AMQPS, null), argumentsClientConfiguration.get(0));
        }
    }

    /* Tests_SRS_INTERNALCLIENT_21_003: [The constructor shall save the connection configuration using the object ClientConfiguration.] */
    @Test
    public void constructorBadDeviceClientConfigThrows() throws URISyntaxException, IOException
    {
        constructedClientConfiguration.close();
        try (MockedConstruction<ClientConfiguration> failingConfig = mockConstruction(
            ClientConfiguration.class, (mock, context) -> {
                assertEquals(Arrays.asList(mockIotHubConnectionString, IotHubClientProtocol.AMQPS, null), context.arguments());
                throw new IllegalArgumentException();
            }))
        {
            MockitoException failure = assertThrows(MockitoException.class,
                () -> new InternalClient(mockIotHubConnectionString, IotHubClientProtocol.AMQPS, null));
            assertTrue(failure.getCause() instanceof IllegalArgumentException);
            assertEquals(0, constructedDeviceIO.constructed().size());
        }
    }

    /* Tests_SRS_INTERNALCLIENT_21_006: [The open shall open the deviceIO connection.] */
    @Test
    public void openOpensDeviceIOSuccess() throws IOException, URISyntaxException, IotHubClientException
    {
        //arrange
        final IotHubClientProtocol protocol = IotHubClientProtocol.AMQPS;
        InternalClient client = TestReflection.newInstance(InternalClient.class, new Class[] {IotHubConnectionString.class, IotHubClientProtocol.class, ClientOptions.class}, mockIotHubConnectionString, protocol, null);

        // act
        TestReflection.invoke(client, "open", false);

        // assert
        assertEquals(1, constructedDeviceIO.constructed().size());
        verify(mockDeviceIO).open(false);

        assertEquals(1, argumentsDeviceIO.size());
    }

    /* Tests_SRS_INTERNALCLIENT_21_008: [The close shall close the deviceIO connection.] */
    @Test
    public void closeClosesTransportSuccess() throws IOException, URISyntaxException, IotHubClientException
    {
        //arrange
        final IotHubClientProtocol protocol = IotHubClientProtocol.AMQPS;
        InternalClient client = TestReflection.newInstance(InternalClient.class, new Class[] {IotHubConnectionString.class, IotHubClientProtocol.class, ClientOptions.class}, mockIotHubConnectionString, protocol, null);
        client.open(false);

        // act
        TestReflection.invoke(client, "close");

        // assert
        verify(mockDeviceIO).close();
    }

    /* Tests_SRS_INTERNALCLIENT_21_009: [If the closing a connection via deviceIO is not successful, the close shall throw IOException.] */
    @Test
    public void closeBadCloseTransportThrows() throws IOException, URISyntaxException, IotHubClientException
    {
        //arrange
        final IotHubClientProtocol protocol = IotHubClientProtocol.AMQPS;
        doAnswer(invocation -> { throw new IOException(); }).when(mockDeviceIO).close();
        InternalClient client = TestReflection.newInstance(InternalClient.class, new Class[] {IotHubConnectionString.class, IotHubClientProtocol.class, ClientOptions.class}, mockIotHubConnectionString, protocol, null);
        client.open(false);

        // act
        try
        {
            TestReflection.invoke(client, "close");
        }
        catch (Exception expected)
        {
            // Don't do anything, throw expected.
        }

        // assert
        verify(mockDeviceIO).close();
    }

    /* Tests_SRS_INTERNALCLIENT_21_010: [The sendEventAsync shall asynchronously send the message using the deviceIO connection.] */
    @Test
    public void sendEventAsyncSendsSuccess()
            throws IOException, URISyntaxException, IotHubClientException
    {
        Message mockMessage = mock(Message.class);
        MessageSentCallback mockCallback = mock(MessageSentCallback.class);
        //arrange
        final IotHubClientProtocol protocol = IotHubClientProtocol.AMQPS;
        final Map<String, Object> context = new HashMap<>();
        InternalClient client = TestReflection.newInstance(InternalClient.class, new Class[] {IotHubConnectionString.class, IotHubClientProtocol.class, ClientOptions.class}, mockIotHubConnectionString, protocol, null);
        TestReflection.setField(client, "config", mockConfig);
        client.open(false);

        // act
        TestReflection.invoke(client, "sendEventAsync", mockMessage, mockCallback, context);

        // assert
        verify(mockDeviceIO).sendEventAsync(mockMessage, mockCallback, context, mockConfig.getDeviceId());
    }

    //Tests_SRS_INTERNALCLIENT_34_045: [This function shall set the provided message's connection device id to the config's saved device id.]
    @Test
    public void sendEventAsyncSetsConnectionDeviceId()
            throws IOException, URISyntaxException, IotHubClientException
    {
        Message mockMessage = mock(Message.class);
        MessageSentCallback mockCallback = mock(MessageSentCallback.class);
        //arrange
        final IotHubClientProtocol protocol = IotHubClientProtocol.AMQPS;
        final Map<String, Object> context = new HashMap<>();
        InternalClient client = TestReflection.newInstance(InternalClient.class, new Class[] {IotHubConnectionString.class, IotHubClientProtocol.class, ClientOptions.class}, mockIotHubConnectionString, protocol, null);
        TestReflection.setField(client, "config", mockConfig);
        client.open(false);
        final String expectedDeviceId = "some device";
        when(mockConfig.getDeviceId()).thenReturn(expectedDeviceId);

        // act
        TestReflection.invoke(client, "sendEventAsync", mockMessage, mockCallback, context);

        // assert
        verify(mockMessage).setConnectionDeviceId(expectedDeviceId);
    }

    /* Tests_SRS_INTERNALCLIENT_21_011: [If starting to send via deviceIO is not successful, the sendEventAsync shall bypass the threw exception.] */
    // Tests_SRS_INTERNALCLIENT_12_001: [The function shall call deviceIO.sendEventAsync with the client's config parameter to enable multiplexing.]
    @Test
    public void sendEventAsyncBadSendThrows()
            throws IOException, URISyntaxException, IotHubClientException
    {
        Message mockMessage = mock(Message.class);
        MessageSentCallback mockCallback = mock(MessageSentCallback.class);
        //arrange
        final IotHubClientProtocol protocol = IotHubClientProtocol.AMQPS;
        final Map<String, Object> context = new HashMap<>();
        doThrow(new IllegalStateException()).when(mockDeviceIO).sendEventAsync(mockMessage, mockCallback, context, null);
        InternalClient client = TestReflection.newInstance(InternalClient.class, new Class[] {IotHubConnectionString.class, IotHubClientProtocol.class, ClientOptions.class}, mockIotHubConnectionString, protocol, null);
        TestReflection.setField(client, "config", mockConfig);
        client.open(false);

        // act
        try
        {
            TestReflection.invoke(client, "sendEventAsync", mockMessage, mockCallback, context);
        }
        catch (IllegalStateException expected)
        {
            // Don't do anything, throw expected.
        }

        // assert
        verify(mockDeviceIO).sendEventAsync(mockMessage, mockCallback, context, mockConfig.getDeviceId());
    }

    // Tests_SRS_INTERNALCLIENT_11_013: [The function shall set the message callback, with its associated context.]
    // Tests_SRS_INTERNALCLIENT_12_001: [The function shall call deviceIO.sendEventAsync with the client's config parameter to enable multiplexing.]
    @Test
    public void setMessageCallbackSetsMessageCallback()
            throws IOException, URISyntaxException
    {
        MessageCallback mockCallback = mock(MessageCallback.class);
        //arrange
        final IotHubClientProtocol protocol = IotHubClientProtocol.AMQPS;
        final Map<String, Object> context = new HashMap<>();
        InternalClient client = TestReflection.newInstance(InternalClient.class, new Class[] {IotHubConnectionString.class, IotHubClientProtocol.class, ClientOptions.class}, mockIotHubConnectionString, protocol, null);

        // act
        TestReflection.invoke(client, "setMessageCallbackInternal", mockCallback, context);

        // assert
        verify(mockConfig).setMessageCallback(mockCallback, context);
    }

    // Tests_SRS_INTERNALCLIENT_11_014: [If the callback is null but the context is non-null, the function shall throw an IllegalArgumentException.]
    @Test (expected = IllegalArgumentException.class)
    public void setMessageCallbackRejectsNullCallbackAndNonnullContext()
            throws IOException, URISyntaxException
    {
        InternalClient client = new InternalClient(mockIotHubConnectionString, IotHubClientProtocol.AMQPS, null);
        client.setMessageCallbackInternal(null, new HashMap<String, Object>());
    }

    /*
    Tests_SRS_INTERNALCLIENT_25_038: [**This method shall subscribe to device methods by calling subscribeToMethodsAsync on DirectMethod object which it created.**]**
     */
    @Test
    public void subscribeToDeviceMethodSucceeds() throws IOException, URISyntaxException, IotHubClientException
    {
        SubscriptionAcknowledgedCallback mockedStatusCB = mock(SubscriptionAcknowledgedCallback.class);
        MethodCallback mockedDeviceMethodCB = mock(MethodCallback.class);
        //arrange

        final IotHubClientProtocol protocol = IotHubClientProtocol.MQTT;
        when(mockDeviceIO.isOpen()).thenReturn(true);
        final InternalClient client = TestReflection.newInstance(InternalClient.class, new Class[] {IotHubConnectionString.class, IotHubClientProtocol.class, ClientOptions.class}, mockIotHubConnectionString, protocol, null);
        client.open(false);

        //act
        client.subscribeToMethodsAsync(mockedDeviceMethodCB, NULL_OBJECT, mockedStatusCB, NULL_OBJECT);

        //assert
        verify(mockedMethod).subscribeToDirectMethods(eq(mockedDeviceMethodCB), any());

    }

    /*
    Tests_SRS_INTERNALCLIENT_25_036: [**If the client has not been open, the function shall throw an IOException.**]**
     */
    @Test (expected = IllegalStateException.class)
    public void subscribeToDeviceMethodThrowsIfClientNotOpen()
            throws IOException, URISyntaxException
    {
        SubscriptionAcknowledgedCallback mockedStatusCB = mock(SubscriptionAcknowledgedCallback.class);
        MethodCallback mockedDeviceMethodCB = mock(MethodCallback.class);
        //arrange

        final IotHubClientProtocol protocol = IotHubClientProtocol.MQTT;
        when(mockDeviceIO.isOpen()).thenReturn(false);
        final InternalClient client = TestReflection.newInstance(InternalClient.class, new Class[] {IotHubConnectionString.class, IotHubClientProtocol.class, ClientOptions.class}, mockIotHubConnectionString, protocol, null);

        //act
        client.subscribeToMethodsAsync(mockedDeviceMethodCB, NULL_OBJECT, mockedStatusCB, NULL_OBJECT);
    }

    /*
    Tests_SRS_INTERNALCLIENT_25_037: [**If deviceMethodCallback or deviceMethodStatusCallback is null, the function shall throw an IllegalArgumentException.**]**
     */
    @Test (expected = IllegalArgumentException.class)
    public void subscribeToDeviceMethodThrowsIfDeviceMethodCallbackNull()
            throws IOException, URISyntaxException, IotHubClientException
    {
        when(mockDeviceIO.isOpen()).thenReturn(true);
        InternalClient client = new InternalClient(mockIotHubConnectionString, IotHubClientProtocol.MQTT, null);
        client.subscribeToMethodsAsync(null, null, mock(SubscriptionAcknowledgedCallback.class), null);
    }

    @Test (expected = IllegalArgumentException.class)
    public void subscribeToDeviceMethodThrowsIfDeviceMethodStatusCallbackNull()
            throws IOException, URISyntaxException, IotHubClientException
    {
        MethodCallback mockedDeviceMethodCB = mock(MethodCallback.class);
        //arrange

        final IotHubClientProtocol protocol = IotHubClientProtocol.MQTT;
        when(mockDeviceIO.isOpen()).thenReturn(true);
        final InternalClient client = new InternalClient(mockIotHubConnectionString, protocol, null);
        client.open(false);

        //act
        TestReflection.invoke(client, "subscribeToMethodsAsync", mockedDeviceMethodCB, null, null, null);
    }

    /*
    Tests_SRS_INTERNALCLIENT_25_039: [**This method shall update the deviceMethodCallback if called again, but it shall not subscribe twice.**]**
     */
    @Test
    public void subscribeToDeviceMethodWorksEvenWhenCalledTwice() throws IOException, URISyntaxException, IotHubClientException
    {
        SubscriptionAcknowledgedCallback mockedStatusCB = mock(SubscriptionAcknowledgedCallback.class);
        MethodCallback mockedDeviceMethodCB = mock(MethodCallback.class);
        //arrange
        final IotHubClientProtocol protocol = IotHubClientProtocol.MQTT;
        when(mockDeviceIO.isOpen()).thenReturn(true);
        final InternalClient client = TestReflection.newInstance(InternalClient.class, new Class[] {IotHubConnectionString.class, IotHubClientProtocol.class, ClientOptions.class}, mockIotHubConnectionString, protocol, null);
        client.open(false);
        client.subscribeToMethodsAsync(mockedDeviceMethodCB, NULL_OBJECT, mockedStatusCB, NULL_OBJECT);

        // act
        client.subscribeToMethodsAsync(mockedDeviceMethodCB, NULL_OBJECT, mockedStatusCB, NULL_OBJECT);

        // assert
        verify(mockedMethod, times(2)).subscribeToDirectMethods(eq(mockedDeviceMethodCB), any());
    }

    //Tests_SRS_INTERNALCLIENT_99_003: [If the callback is null the method shall throw an IllegalArgument exception.]
    @Test (expected = IllegalArgumentException.class)
    public void registerConnectionStateCallbackNullCallback()
            throws IllegalArgumentException, URISyntaxException, IOException
    {
        InternalClient client = new InternalClient(mockIotHubConnectionString, IotHubClientProtocol.AMQPS, null);
        TestReflection.invoke(client, "registerConnectionStateCallback", new Class<?>[] {IotHubConnectionStatusChangeCallback.class, Object.class}, null, null);
    }

    // Tests_SRS_INTERNALCLIENT_12_028: [The constructor shall shall set the config, deviceIO and tranportClient to null.]
    @Test
    public void unusedConstructor()
    {
        // act
        InternalClient client = TestReflection.newInstance(InternalClient.class);

        // assert
        assertNull(TestReflection.getField(client, "config"));
        assertNull(TestReflection.getField(client, "deviceIO"));
    }

    //Tests_SRS_INTERNALCLIENT_28_001: [The function shall set the device config's RetryPolicy .]
    @Test
    public void setRetryPolicySetPolicy() throws URISyntaxException
    {
        //arrange

        final IotHubClientProtocol protocol = IotHubClientProtocol.AMQPS;
        InternalClient client = TestReflection.newInstance(InternalClient.class, new Class[] {IotHubConnectionString.class, IotHubClientProtocol.class, ClientOptions.class}, mockIotHubConnectionString, protocol, null);
        TestReflection.setField(client, "config", mockConfig);

        //act
        TestReflection.invoke(client, "setRetryPolicy", new ExponentialBackoffWithJitter());

        //assert
        verify(mockConfig).setRetryPolicy((RetryPolicy) any());
    }

    // Tests_SRS_INTERNALCLIENT_34_070: [The function shall set the device config's operation timeout .]
    @Test
    public void setDeviceOperationTimeoutSetsConfig() throws URISyntaxException
    {
        //arrange

        final IotHubClientProtocol protocol = IotHubClientProtocol.AMQPS;
        InternalClient client = TestReflection.newInstance(InternalClient.class, new Class[] {IotHubConnectionString.class, IotHubClientProtocol.class, ClientOptions.class}, mockIotHubConnectionString, protocol, null);
        final long expectedTimeout = 1034;
        TestReflection.setField(client, "config", mockConfig);

        //act
        TestReflection.invoke(client, "setOperationTimeout", expectedTimeout);

        //assert
        verify(mockConfig).setOperationTimeout(expectedTimeout);
    }

    // Tests_SRS_INTERNALCLIENT_34_071: [This function shall return the product info saved in config.]
    @Test
    public void getProductInfoFetchesFromConfig() throws URISyntaxException
    {
        //arrange

        final IotHubClientProtocol protocol = IotHubClientProtocol.AMQPS;
        InternalClient client = TestReflection.newInstance(InternalClient.class, new Class[] {IotHubConnectionString.class, IotHubClientProtocol.class, ClientOptions.class}, mockIotHubConnectionString, protocol, null);

        when(mockConfig.getProductInfo()).thenReturn(mockedProductInfo);

        //act
        ProductInfo productInfo = TestReflection.invoke(client, "getProductInfo");

        //assert
        assertEquals(mockedProductInfo, productInfo);

        verify(mockConfig).getProductInfo();
    }
}
