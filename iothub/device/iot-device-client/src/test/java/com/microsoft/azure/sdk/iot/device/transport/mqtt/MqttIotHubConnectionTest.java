// Copyright (c) Microsoft. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

package com.microsoft.azure.sdk.iot.device.transport.mqtt;

import com.microsoft.azure.sdk.iot.device.*;
import com.microsoft.azure.sdk.iot.device.auth.IotHubSasTokenAuthenticationProvider;
import com.microsoft.azure.sdk.iot.device.transport.IotHubServiceException;
import com.microsoft.azure.sdk.iot.device.transport.ProtocolException;
import com.microsoft.azure.sdk.iot.device.transport.TransportException;
import com.microsoft.azure.sdk.iot.device.transport.https.IotHubUri;
import com.microsoft.azure.sdk.iot.device.transport.IotHubConnectionStatus;
import com.microsoft.azure.sdk.iot.device.transport.IotHubListener;
import com.microsoft.azure.sdk.iot.device.transport.IotHubTransportMessage;
import com.microsoft.azure.sdk.iot.device.transport.TransportUtils;
import org.eclipse.paho.client.mqttv3.MqttAsyncClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.junit.Test;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import static org.mockito.Mockito.*;

import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/*
 * Unit tests for MqttIotHubConnection
 * Code coverage: 100% methods, 95% lines
 */
public class MqttIotHubConnectionTest
{
    private org.mockito.MockedConstruction<MqttAsyncClient> constructedMqttAsyncClient;
    private final java.util.List<java.util.List<?>> constructedMqttAsyncClientArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<MqttMessaging> constructedMqttMessaging;
    private final java.util.List<java.util.List<?>> constructedMqttMessagingArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<MqttTwin> constructedMqttTwin;
    private final java.util.List<java.util.List<?>> constructedMqttTwinArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<MqttDirectMethod> constructedMqttDirectMethod;
    private final java.util.List<java.util.List<?>> constructedMqttDirectMethodArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<IotHubUri> constructedIotHubUri;
    private final java.util.List<java.util.List<?>> constructedIotHubUriArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<Message> constructedMessage;
    private final java.util.List<java.util.List<?>> constructedMessageArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<IotHubTransportMessage> constructedIotHubTransportMessage;
    private final java.util.List<java.util.List<?>> constructedIotHubTransportMessageArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<MqttConnectOptions> constructedMqttConnectOptions;
    private final java.util.List<java.util.List<?>> constructedMqttConnectOptionsArguments = new java.util.ArrayList<>();
    @org.junit.Before
    public void initializeMockitoScopes()
    {
        constructedMqttAsyncClient = mockConstruction(MqttAsyncClient.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedMqttConnection)), (mock, context) -> constructedMqttAsyncClientArguments.add(context.arguments()));
        constructedMqttMessaging = mockConstruction(MqttMessaging.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockDeviceMessaging)), (mock, context) -> constructedMqttMessagingArguments.add(context.arguments()));
        constructedMqttTwin = mockConstruction(MqttTwin.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockDeviceTwin)), (mock, context) -> constructedMqttTwinArguments.add(context.arguments()));
        constructedMqttDirectMethod = mockConstruction(MqttDirectMethod.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockDeviceMethod)), (mock, context) -> constructedMqttDirectMethodArguments.add(context.arguments()));
        constructedIotHubUri = mockConstruction(IotHubUri.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockIotHubUri)), (mock, context) -> constructedIotHubUriArguments.add(context.arguments()));
        constructedMessage = mockConstruction(Message.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedMessage)), (mock, context) -> constructedMessageArguments.add(context.arguments()));
        constructedIotHubTransportMessage = mockConstruction(IotHubTransportMessage.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedTransportMessage)), (mock, context) -> constructedIotHubTransportMessageArguments.add(context.arguments()));
        constructedMqttConnectOptions = mockConstruction(MqttConnectOptions.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedConnectOptions)), (mock, context) -> constructedMqttConnectOptionsArguments.add(context.arguments()));
    }

    @org.junit.After
    public void closeMockitoScopes()
    {
        if (constructedMqttAsyncClient != null) constructedMqttAsyncClient.close();
        if (constructedMqttMessaging != null) constructedMqttMessaging.close();
        if (constructedMqttTwin != null) constructedMqttTwin.close();
        if (constructedMqttDirectMethod != null) constructedMqttDirectMethod.close();
        if (constructedIotHubUri != null) constructedIotHubUri.close();
        if (constructedMessage != null) constructedMessage.close();
        if (constructedIotHubTransportMessage != null) constructedIotHubTransportMessage.close();
        if (constructedMqttConnectOptions != null) constructedMqttConnectOptions.close();
    }

    private static final String SSL_PREFIX = "ssl://";
    private static final String SSL_PORT_SUFFIX = ":8883";
    final String iotHubHostName = "test.host.name";
    final String hubName = "test.iothub";
    final String deviceId = "test-deviceId";
    final String modelId = "dtmi:my:company:namespace;1";
    final String apiVersionPrefix = "?api-version=";
    final String API_VERSION = apiVersionPrefix + TransportUtils.IOTHUB_API_VERSION;
    final char[] expectedToken = "someToken".toCharArray();
    final byte[] expectedMessageBody = { 0x61, 0x62, 0x63 };
    final String userAgentString = "some user agent string";

    private ProductInfo mockedProductInfo = mock(ProductInfo.class);

    private ClientConfiguration mockConfig = mock(ClientConfiguration.class, RETURNS_DEEP_STUBS);

    private MqttTwin mockDeviceTwin = mock(MqttTwin.class);

    private MqttMessaging mockDeviceMessaging = mock(MqttMessaging.class);

    private MqttDirectMethod mockDeviceMethod = mock(MqttDirectMethod.class);

    private IotHubUri mockIotHubUri = mock(IotHubUri.class);

    private SSLContext mockSslContext = mock(SSLContext.class);

    private MqttAsyncClient mockedMqttConnection = mock(MqttAsyncClient.class);

    private Message mockedMessage = mock(Message.class, RETURNS_DEEP_STUBS);

    private IotHubSasTokenAuthenticationProvider mockedSasTokenAuthenticationProvider = mock(IotHubSasTokenAuthenticationProvider.class);

    private Queue<ClientConfiguration> mockedQueue = mock(Queue.class);

    private IotHubListener mockedIotHubListener = mock(IotHubListener.class);

    private TransportException mockedTransportException = mock(TransportException.class);

    private ProtocolException mockedProtocolConnectionStatusException = mock(ProtocolException.class);

    private IotHubServiceException mockedIotHubConnectionStatusException = mock(IotHubServiceException.class);

    private IotHubTransportMessage mockedTransportMessage = mock(IotHubTransportMessage.class, RETURNS_DEEP_STUBS);

    private MessageCallback mockedMessageCallback = mock(MessageCallback.class);

    private ScheduledExecutorService mockedScheduledExecutorService = mock(ScheduledExecutorService.class);

    MqttConnectOptions mockedConnectOptions = mock(MqttConnectOptions.class);

    ProxySettings mockProxySettings = mock(ProxySettings.class);

    // Tests_SRS_MQTTIOTHUBCONNECTION_15_001: [The constructor shall save the configuration.]
    @Test
    public void constructorSavesCorrectConfigAndListener() throws IOException, TransportException
    {
        baseExpectations();

        MqttIotHubConnection connection = new MqttIotHubConnection(mockConfig);

        ClientConfiguration actualClientConfig = TestReflection.getField(connection, "config");
        ClientConfiguration expectedClientConfig = mockConfig;
        assertEquals(expectedClientConfig, actualClientConfig);
    }

    // The connect timeout has to be set explicitly rather than left to whatever default Paho happens to ship, and it
    // has to stay below the timeout that Mqtt applies to the whole CONNECT round trip. If Paho were allowed as much
    // time as the outer wait, a connection that cannot be established at all would surface as the outer wait expiring,
    // which reports only "Timed out waiting for a response from the server" and says nothing about what went wrong.
    @Test
    public void constructorSetsConnectTimeoutShorterThanTheOverallConnectTimeout() throws TransportException
    {
        baseExpectations();

        final int expectedTimeoutSeconds = (Mqtt.CONNECTION_TIMEOUT / 2) / 1000;

        new MqttIotHubConnection(mockConfig);

        verify(mockedConnectOptions, times(1)).setConnectionTimeout(expectedTimeoutSeconds);

        assertTrue(
            "The timeout given to Paho must be shorter than the timeout applied to the whole CONNECT round trip",
            expectedTimeoutSeconds * 1000 < Mqtt.CONNECTION_TIMEOUT);
    }

    // Tests_SRS_MQTTIOTHUBCONNECTION_15_003: [The constructor shall throw a new IllegalArgumentException
    // if any of the parameters of the configuration is null or empty.]
    @Test(expected = IllegalArgumentException.class)
    public void constructorThrowsIllegalArgumentExceptionIfHostNameIsEmpty() throws TransportException
    {
        when(mockConfig.getIotHubHostname()).thenReturn("");
        when(mockConfig.getIotHubName()).thenReturn(hubName);
        when(mockConfig.getDeviceId()).thenReturn(deviceId);

        new MqttIotHubConnection(mockConfig);
    }

    // Tests_SRS_MQTTIOTHUBCONNECTION_15_003: [The constructor shall throw a new IllegalArgumentException
    // if any of the parameters of the configuration is null or empty.]
    @Test(expected = IllegalArgumentException.class)
    public void constructorThrowsIllegalArgumentExceptionIfConfigIsNull() throws TransportException
    {
        when(mockConfig.getIotHubHostname()).thenReturn("");
        when(mockConfig.getIotHubName()).thenReturn(hubName);
        when(mockConfig.getDeviceId()).thenReturn(deviceId);

        new MqttIotHubConnection(null);
    }

    // Tests_SRS_MQTTIOTHUBCONNECTION_15_003: [The constructor shall throw a new IllegalArgumentException
    // if any of the parameters of the configuration is null or empty.]
    @Test(expected = IllegalArgumentException.class)
    public void constructorThrowsIllegalArgumentExceptionIfHostNameIsNull() throws TransportException
    {
        doReturn(null).when(mockConfig).getIotHubHostname();
        when(mockConfig.getIotHubName()).thenReturn(hubName);
        when(mockConfig.getDeviceId()).thenReturn(deviceId);

        new MqttIotHubConnection(mockConfig);
    }

    // Tests_SRS_MQTTIOTHUBCONNECTION_15_003: [The constructor shall throw a new IllegalArgumentException
    // if any of the parameters of the configuration is null or empty.]
    @Test(expected = IllegalArgumentException.class)
    public void constructorThrowsIllegalArgumentExceptionIfDeviceIDIsEmpty() throws TransportException
    {
        when(mockConfig.getIotHubHostname()).thenReturn(iotHubHostName);
        when(mockConfig.getIotHubName()).thenReturn(hubName);
        when(mockConfig.getDeviceId()).thenReturn("");

        new MqttIotHubConnection(mockConfig);
    }

    // Tests_SRS_MQTTIOTHUBCONNECTION_15_003: [The constructor shall throw a new IllegalArgumentException
    // if any of the parameters of the configuration is null or empty.]
    @Test(expected = IllegalArgumentException.class)
    public void constructorThrowsIllegalArgumentExceptionIfDeviceIDIsNull() throws TransportException
    {
        when(mockConfig.getIotHubHostname()).thenReturn(iotHubHostName);
        when(mockConfig.getIotHubName()).thenReturn(hubName);
        doReturn(null).when(mockConfig).getDeviceId();

        new MqttIotHubConnection(mockConfig);
    }

    // Tests_SRS_MQTTIOTHUBCONNECTION_15_004: [The function shall establish an MQTT connection with an IoT Hub
    // using the provided host name, user name, device ID, and sas token.]
    // Tests_SRS_MQTTIOTHUBCONNECTION_25_019: [The function shall establish an MQTT connection with a server uri as ssl://<hostName>:8883 if websocket was not enabled.]
    @Test
    public void openEstablishesConnectionUsingCorrectConfig() throws IOException, TransportException, MqttException
    {
        final char[] expectedSasToken = "someToken".toCharArray();
        final String serverUri = SSL_PREFIX + iotHubHostName + SSL_PORT_SUFFIX;
        baseExpectations();

        when(mockConfig.getAuthenticationType()).thenReturn(ClientConfiguration.AuthType.SAS_TOKEN);
        when(mockConfig.getSasTokenAuthentication().getSasToken()).thenReturn(expectedSasToken);
        when(mockConfig.isUsingWebsocket()).thenReturn(false);

        MqttIotHubConnection connection = new MqttIotHubConnection(mockConfig);
        TestReflection.setField(connection, "listener", mockedIotHubListener);
        connection.open();

        IotHubConnectionStatus expectedState = IotHubConnectionStatus.CONNECTED;
        IotHubConnectionStatus actualState =  TestReflection.getField(connection, "state");
        assertEquals(expectedState, actualState);

        org.junit.Assert.assertEquals(1, constructedMqttAsyncClient.constructed().size());
        org.junit.Assert.assertEquals(serverUri, constructedMqttAsyncClientArguments.get(0).get(0));
        org.junit.Assert.assertEquals(deviceId, constructedMqttAsyncClientArguments.get(0).get(1));
    }

    @Test
    public void openEstablishesConnectionUsingModelId() throws IOException, TransportException, MqttException
    {
        final char[] expectedSasToken = "someToken".toCharArray();
        final String serverUri = SSL_PREFIX + iotHubHostName + SSL_PORT_SUFFIX;
        baseExpectations();

        when(mockConfig.getAuthenticationType()).thenReturn(ClientConfiguration.AuthType.SAS_TOKEN);
        when(mockConfig.getSasTokenAuthentication().getSasToken()).thenReturn(expectedSasToken);
        when(mockConfig.isUsingWebsocket()).thenReturn(false);
        when(mockConfig.getModelId()).thenReturn(modelId);

        MqttIotHubConnection connection = new MqttIotHubConnection(mockConfig);
        TestReflection.setField(connection, "listener", mockedIotHubListener);
        connection.open();

        IotHubConnectionStatus expectedState = IotHubConnectionStatus.CONNECTED;
        IotHubConnectionStatus actualState =  TestReflection.getField(connection, "state");
        assertEquals(expectedState, actualState);

        org.junit.Assert.assertEquals(1, constructedMqttAsyncClient.constructed().size());
        org.junit.Assert.assertEquals(serverUri, constructedMqttAsyncClientArguments.get(0).get(0));
        org.junit.Assert.assertEquals(deviceId, constructedMqttAsyncClientArguments.get(0).get(1));
    }

    //Tests_SRS_MQTTIOTHUBCONNECTION_25_018: [The function shall establish an MQTT WS connection with a server uri as wss://<hostName>/$iothub/websocket?iothub-no-client-cert=true if websocket was enabled.]
    @Test
    public void openEstablishesWSConnectionUsingCorrectConfig() throws IOException, TransportException, MqttException
    {
        final String WS_RAW_PATH = "/$iothub/websocket";
        final String WS_QUERY = "?iothub-no-client-cert=true";
        final String WS_SSLPrefix = "wss://";
        final String serverUri = WS_SSLPrefix + iotHubHostName + WS_RAW_PATH + WS_QUERY;

        baseExpectations();
        openExpectations(mockProxySettings);

        when(mockConfig.getAuthenticationType()).thenReturn(ClientConfiguration.AuthType.SAS_TOKEN);
        when(mockConfig.getSasTokenAuthentication().getSasToken()).thenReturn(expectedToken);
        when(mockConfig.isUsingWebsocket()).thenReturn(true);
        doReturn(null).when(mockConfig).getProxySettings();

        MqttIotHubConnection connection = new MqttIotHubConnection(mockConfig);
        TestReflection.setField(connection, "listener", mockedIotHubListener);
        connection.open();

        IotHubConnectionStatus expectedState = IotHubConnectionStatus.CONNECTED;
        IotHubConnectionStatus actualState =  TestReflection.getField(connection, "state");
        assertEquals(expectedState, actualState);

        org.junit.Assert.assertEquals(1, constructedMqttAsyncClient.constructed().size());
        org.junit.Assert.assertEquals(serverUri, constructedMqttAsyncClientArguments.get(0).get(0));
        org.junit.Assert.assertEquals(deviceId, constructedMqttAsyncClientArguments.get(0).get(1));
    }

    @Test
    public void websocketOpenHasNoQueryStringIfX509Auth() throws IOException, TransportException, MqttException
    {
        final String WS_RAW_PATH = "/$iothub/websocket";
        final String WS_SSLPrefix = "wss://";
        final String serverUri = WS_SSLPrefix + iotHubHostName + WS_RAW_PATH;

        baseExpectations();

        when(mockConfig.getAuthenticationType()).thenReturn(ClientConfiguration.AuthType.X509_CERTIFICATE);
        when(mockConfig.isUsingWebsocket()).thenReturn(true);
        doReturn(null).when(mockConfig).getProxySettings();

        MqttIotHubConnection connection = new MqttIotHubConnection(mockConfig);
        TestReflection.setField(connection, "listener", mockedIotHubListener);
        connection.open();

        IotHubConnectionStatus expectedState = IotHubConnectionStatus.CONNECTED;
        IotHubConnectionStatus actualState =  TestReflection.getField(connection, "state");
        assertEquals(expectedState, actualState);
    }

    // Tests_SRS_MQTTIOTHUBCONNECTION_15_007: [If the MQTT connection is already open, the function shall do nothing.]
    @Test
    public void openDoesNothingIfAlreadyOpened() throws IOException, TransportException, MqttException
    {
        baseExpectations();
        openExpectations(null);

        MqttIotHubConnection connection = new MqttIotHubConnection(mockConfig);
        TestReflection.setField(connection, "listener", mockedIotHubListener);
        connection.open();
        connection.open();

        org.junit.Assert.assertFalse(constructedMqttAsyncClient.constructed().isEmpty());
        org.junit.Assert.assertEquals(deviceId, constructedMqttAsyncClientArguments.get(0).get(1));
    }

    // Tests_SRS_MQTTIOTHUBCONNECTION_15_007: [If the MQTT connection is closed, the function shall do nothing.]
    @Test
    public void closeDoesNothingIfConnectionNotYetOpened() throws IOException, TransportException
    {
        baseExpectations();

        MqttIotHubConnection connection = new MqttIotHubConnection(mockConfig);
        connection.close();

        IotHubConnectionStatus expectedState = IotHubConnectionStatus.DISCONNECTED;
        IotHubConnectionStatus actualState =  TestReflection.getField(connection, "state");
        assertEquals(expectedState, actualState);

        verify(mockDeviceMessaging, times(0)).stop();
        verify(mockDeviceMethod, times(0)).stop();
        verify(mockDeviceTwin, times(0)).stop();
    }

    // Tests_SRS_MQTTIOTHUBCONNECTION_15_007: [If the MQTT connection is closed, the function shall do nothing.]
    @Test
    public void closeDoesNothingIfConnectionAlreadyClosed() throws IOException, TransportException, MqttException
    {
        baseExpectations();
        openExpectations(null);

        MqttIotHubConnection connection = new MqttIotHubConnection(mockConfig);
        TestReflection.setField(connection, "listener", mockedIotHubListener);
        connection.open();
        connection.close();
        connection.close();

        verify(mockDeviceMessaging, atMost(1)).stop();
        verify(mockDeviceMethod, atMost(1)).stop();
        verify(mockDeviceTwin, atMost(1)).stop();
    }

    // Tests_SRS_MQTTIOTHUBCONNECTION_15_008: [The function shall send an event message to the IoT Hub
    // given in the configuration.]
    // Tests_SRS_MQTTIOTHUBCONNECTION_15_009: [The function shall send the message payload.]
    // Tests_SRS_MQTTIOTHUBCONNECTION_15_011: [If the message was successfully received by the service,
    // the function shall return status code OK.]
    @Test
    public void sendEventSendsMessageCorrectlyToIotHub() throws IOException, TransportException, MqttException
    {
        baseExpectations();
        openExpectations(null);

        final byte[] msgBody = { 0x61, 0x62, 0x63 };
        when(mockedMessage.getBytes()).thenReturn(msgBody);

        MqttIotHubConnection connection = new MqttIotHubConnection(mockConfig);
        TestReflection.setField(connection, "listener", mockedIotHubListener);
        connection.open();
        IotHubStatusCode result = connection.sendMessage(mockedMessage);

        assertEquals(IotHubStatusCode.OK, result);

        verify(mockDeviceMessaging, times(1)).send(mockedMessage);
    }

    // Tests_SRS_MQTTIOTHUBCONNECTION_15_010: [If the message is null or empty,
    // the function shall return status code BAD_FORMAT.]
    @Test
    public void sendEventReturnsBadFormatIfMessageIsNull() throws IOException, TransportException, MqttException
    {
        baseExpectations();
        openExpectations(null);

        MqttIotHubConnection connection = new MqttIotHubConnection(mockConfig);
        TestReflection.setField(connection, "listener", mockedIotHubListener);
        connection.open();
        IotHubStatusCode result = connection.sendMessage(null);

        assertEquals(IotHubStatusCode.BAD_FORMAT, result);
    }

    // Tests_SRS_MQTTIOTHUBCONNECTION_15_010: [If the message is null or empty,
    // the function shall return status code BAD_FORMAT.]
    @Test
    public void sendEventReturnsBadFormatIfMessageHasNullBody() throws IOException, TransportException, MqttException
    {
        baseExpectations();
        openExpectations(null);

        final byte[] msgBody = null;
        when(mockedMessage.getBytes()).thenReturn(msgBody);

        MqttIotHubConnection connection = new MqttIotHubConnection(mockConfig);
        TestReflection.setField(connection, "listener", mockedIotHubListener);

        connection.open();
        IotHubStatusCode result = connection.sendMessage(null);

        assertEquals(IotHubStatusCode.BAD_FORMAT, result);
    }

    // Tests_SRS_MQTTIOTHUBCONNECTION_15_010: [If the message is null or empty,
    // the function shall return status code BAD_FORMAT.]
    @Test
    public void sendEventReturnsBadFormatIfMessageHasEmptyBody() throws IOException, TransportException
    {
        baseExpectations();

        when(mockedMessage.getBytes()).thenReturn(new byte[0]);

        MqttIotHubConnection connection = new MqttIotHubConnection(mockConfig);
        TestReflection.setField(connection, "listener", mockedIotHubListener);
        connection.open();
        IotHubStatusCode result = connection.sendMessage(mockedMessage);

        assertEquals(IotHubStatusCode.BAD_FORMAT, result);
    }

    // Tests_SRS_MQTTIOTHUBCONNECTION_15_013: [If the MQTT connection is closed, the function shall throw an IllegalStateException.]
    @Test(expected = IllegalStateException.class)
    public void sendEventFailsIfConnectionNotYetOpened() throws TransportException
    {
        baseExpectations();

        final byte[] msgBody = { 0x61, 0x62, 0x63 };
        when(mockedMessage.getBytes()).thenReturn(msgBody);

        MqttIotHubConnection connection = new MqttIotHubConnection(mockConfig);
        connection.sendMessage(mockedMessage);
    }

    // Tests_SRS_MQTTIOTHUBCONNECTION_15_013: [If the MQTT connection is closed, the function shall throw a IllegalStateException.]
    @Test(expected = IllegalStateException.class)
    public void sendEventFailsIfConnectionClosed() throws TransportException
    {
        baseExpectations();

        final byte[] msgBody = { 0x61, 0x62, 0x63 };
        when(mockedMessage.getBytes()).thenReturn(msgBody);

        MqttIotHubConnection connection = new MqttIotHubConnection(mockConfig);
        TestReflection.setField(connection, "listener", mockedIotHubListener);

        connection.open();
        connection.close();
        connection.sendMessage(mockedMessage);
    }

    @Test
    public void sendEventSendsDeviceTwinMessage() throws IOException, TransportException, MqttException
    {
        baseExpectations();
        openExpectations(null);

        final byte[] msgBody = { 0x61, 0x62, 0x63 };
        when(mockedTransportMessage.getBytes()).thenReturn(msgBody);
        when(mockedTransportMessage.getMessageType()).thenReturn(MessageType.DEVICE_TWIN);

        MqttIotHubConnection connection = new MqttIotHubConnection(mockConfig);
        TestReflection.setField(connection, "listener", mockedIotHubListener);
        connection.open();
        IotHubStatusCode result = connection.sendMessage(mockedTransportMessage);

        assertEquals(IotHubStatusCode.OK, result);

        verify(mockDeviceMethod, times(0)).send(nullable(IotHubTransportMessage.class));
        verify(mockDeviceMessaging, times(0)).send(mockedTransportMessage);
        verify(mockDeviceTwin, times(1)).start();
        verify(mockDeviceTwin, times(1)).send(mockedTransportMessage);
    }

    @Test
    public void sendEventSendsDeviceMethodMessage() throws IOException, TransportException, MqttException
    {
        baseExpectations();
        openExpectations(null);

        final byte[] msgBody = { 0x61, 0x62, 0x63 };
        when(mockedTransportMessage.getBytes()).thenReturn(msgBody);
        when(mockedTransportMessage.getMessageType()).thenReturn(MessageType.DEVICE_METHODS);

        MqttIotHubConnection connection = new MqttIotHubConnection(mockConfig);
        TestReflection.setField(connection, "listener", mockedIotHubListener);
        connection.open();
        IotHubStatusCode result = connection.sendMessage(mockedTransportMessage);

        assertEquals(IotHubStatusCode.OK, result);

        verify(mockDeviceMethod, times(1)).start();
        verify(mockDeviceMethod, times(1)).send(mockedTransportMessage);
        verify(mockDeviceMessaging, times(0)).send(mockedTransportMessage);
        verify(mockDeviceTwin, times(0)).send(mockedTransportMessage);
    }

    //Tests_SRS_MQTTIOTHUBCONNECTION_34_030: [This function shall instantiate this object's MqttMessaging object with this object as the listeners.]
    @Test
    public void openSavesListenerToMessagingClient() throws IOException, TransportException
    {
        //arrange
        final char[] expectedSasToken = "someToken".toCharArray();
        baseExpectations();

        when(mockConfig.getAuthenticationType()).thenReturn(ClientConfiguration.AuthType.SAS_TOKEN);
        when(mockConfig.getSasTokenAuthentication().getSasToken()).thenReturn(expectedSasToken);
        when(mockConfig.isUsingWebsocket()).thenReturn(false);

        final MqttIotHubConnection connection = new MqttIotHubConnection(mockConfig);
        TestReflection.setField(connection, "listener", mockedIotHubListener);

        //act
        connection.open();

        //assert
        org.junit.Assert.assertEquals(1, constructedMqttMessaging.constructed().size());
        org.junit.Assert.assertSame(connection, constructedMqttMessagingArguments.get(0).get(1));
    }

    //Tests_SRS_MQTTIOTHUBCONNECTION_34_065: [If the connection opens successfully, this function shall notify the listener that connection was established.]
    @Test
    public void openNotifiesListenerIfConnectionOpenedSuccessfully() throws IOException, TransportException
    {
        //arrange
        final char[] expectedSasToken = "someToken".toCharArray();
        baseExpectations();

        when(mockConfig.getAuthenticationType()).thenReturn(ClientConfiguration.AuthType.SAS_TOKEN);
        when(mockConfig.getSasTokenAuthentication().getSasToken()).thenReturn(expectedSasToken);
        when(mockConfig.isUsingWebsocket()).thenReturn(false);

        final MqttIotHubConnection connection = new MqttIotHubConnection(mockConfig);
        TestReflection.setField(connection, "listener", mockedIotHubListener);

        //act
        connection.open();

        //assert
        verify(mockedIotHubListener, times(1)).onConnectionEstablished(nullable(String.class));
    }


    //Tests_SRS_MQTTIOTHUBCONNECTION_34_049: [If the provided listener object is null, this function shall throw an IllegalArgumentException.]
    @Test (expected = IllegalArgumentException.class)
    public void setListenerThrowsForNullListener() throws TransportException
    {
        //arrange
        baseExpectations();
        MqttIotHubConnection connection = new MqttIotHubConnection(mockConfig);

        //act
        connection.setListener(null);
    }

    //Tests_SRS_MQTTIOTHUBCONNECTION_34_050: [This function shall save the provided listener object.]
    @Test
    public void setListenerSavesListener() throws TransportException
    {
        //arrange
        baseExpectations();
        MqttIotHubConnection connection = new MqttIotHubConnection(mockConfig);

        //act
        connection.setListener(mockedIotHubListener);

        //assert
        IotHubListener actualListener = TestReflection.getField(connection, "listener");
        assertEquals(mockedIotHubListener, actualListener);
    }


    //Tests_SRS_MQTTIOTHUBCONNECTION_34_051: [If this object has not received the provided message from the service, this function shall throw a TransportException.]
    @Test (expected = TransportException.class)
    public void sendMessageResultThrowsWhenMessageNotReceivedFirst() throws TransportException, IOException, MqttException
    {
        //arrange
        baseExpectations();
        openExpectations(null);

        when(mockedTransportMessage.getQualityOfService()).thenReturn(1);

        final IotHubMessageResult expectedResult = IotHubMessageResult.COMPLETE;
        MqttIotHubConnection connection = new MqttIotHubConnection(mockConfig);
        TestReflection.setField(connection, "listener", mockedIotHubListener);
        connection.open();
        Map<IotHubTransportMessage, Integer> receivedMessagesToAcknowledge = new ConcurrentHashMap<>();
        TestReflection.setField(connection, "receivedMessagesToAcknowledge", receivedMessagesToAcknowledge);

        //act
        connection.sendMessageResult(mockedTransportMessage, expectedResult);
    }

    //Tests_SRS_MQTTIOTHUBCONNECTION_34_057: [If the provided message or result is null, this function shall throw a TransportException.]
    @Test (expected = TransportException.class)
    public void sendMessageResultThrowsForNullMessage() throws TransportException, IOException, MqttException
    {
        //arrange
        baseExpectations();
        openExpectations(null);
        final IotHubMessageResult expectedResult = IotHubMessageResult.COMPLETE;
        MqttIotHubConnection connection = new MqttIotHubConnection(mockConfig);
        TestReflection.setField(connection, "listener", mockedIotHubListener);
        connection.open();

        //act
        connection.sendMessageResult(null, expectedResult);
    }

    //Tests_SRS_MQTTIOTHUBCONNECTION_34_057: [If the provided message or result is null, this function shall throw a TransportException.]
    @Test (expected = TransportException.class)
    public void sendMessageResultThrowsForNullResult() throws TransportException, IOException, MqttException
    {
        //arrange
        baseExpectations();
        openExpectations(null);
        final IotHubMessageResult expectedResult = IotHubMessageResult.COMPLETE;
        MqttIotHubConnection connection = new MqttIotHubConnection(mockConfig);
        TestReflection.setField(connection, "listener", mockedIotHubListener);
        connection.open();

        //act
        connection.sendMessageResult(mockedTransportMessage, null);
    }

    @Test
    public void sendMessageResultForMethods() throws TransportException, IOException, MqttException
    {
        //arrange
        baseExpectations();
        openExpectations(null);
        final IotHubMessageResult expectedResult = IotHubMessageResult.COMPLETE;
        MqttIotHubConnection connection = new MqttIotHubConnection(mockConfig);
        TestReflection.setField(connection, "listener", mockedIotHubListener);
        connection.open();
        Map<IotHubTransportMessage, Integer> receivedMessagesToAcknowledge = new ConcurrentHashMap<>();
        TestReflection.setField(connection, "receivedMessagesToAcknowledge", receivedMessagesToAcknowledge);
        when(mockedTransportMessage.getQualityOfService()).thenReturn(0);


        //act
        boolean sendMessageResult = connection.sendMessageResult(mockedTransportMessage, expectedResult);

        //assert
        receivedMessagesToAcknowledge = TestReflection.getField(connection, "receivedMessagesToAcknowledge");
        assertTrue(receivedMessagesToAcknowledge.isEmpty());
        assertTrue(sendMessageResult);
    }

    //Tests_SRS_MQTTIOTHUBCONNECTION_34_054: [If the provided message has message type DEVICE_TWIN, this function shall invoke the twin client to send the ack and return the result.]
    @Test
    public void sendMessageResultForTwin() throws TransportException, IOException, MqttException
    {
        //arrange
        baseExpectations();
        openExpectations(null);
        final IotHubMessageResult expectedResult = IotHubMessageResult.COMPLETE;
        MqttIotHubConnection connection = new MqttIotHubConnection(mockConfig);
        TestReflection.setField(connection, "listener", mockedIotHubListener);
        connection.open();
        final int expectedMessageId = 12;
        Map<IotHubTransportMessage, Integer> receivedMessagesToAcknowledge = new ConcurrentHashMap<>();
        receivedMessagesToAcknowledge.put(mockedTransportMessage, expectedMessageId);
        TestReflection.setField(connection, "receivedMessagesToAcknowledge", receivedMessagesToAcknowledge);
        when(mockedTransportMessage.getQualityOfService()).thenReturn(0);


        //act
        boolean sendMessageResult = connection.sendMessageResult(mockedTransportMessage, expectedResult);

        //assert
        assertTrue(sendMessageResult);
    }

    //Tests_SRS_MQTTIOTHUBCONNECTION_34_055: [If the provided message has message type other than DEVICE_METHODS and DEVICE_TWIN, this function shall invoke the telemetry client to send the ack and return the result.]
    @Test
    public void sendMessageResultForTelemetry() throws TransportException, IOException, MqttException
    {
        //arrange
        baseExpectations();
        openExpectations(null);
        final IotHubMessageResult expectedResult = IotHubMessageResult.COMPLETE;
        MqttIotHubConnection connection = new MqttIotHubConnection(mockConfig);
        TestReflection.setField(connection, "listener", mockedIotHubListener);
        connection.open();
        final int expectedMessageId = 12;
        Map<IotHubTransportMessage, Integer> receivedMessagesToAcknowledge = new ConcurrentHashMap<>();
        receivedMessagesToAcknowledge.put(mockedTransportMessage, expectedMessageId);
        TestReflection.setField(connection, "receivedMessagesToAcknowledge", receivedMessagesToAcknowledge);
        when(mockedTransportMessage.getMessageType()).thenReturn(MessageType.DEVICE_TELEMETRY);
        when(mockedTransportMessage.getQualityOfService()).thenReturn(1);


        //act
        boolean sendMessageResult = connection.sendMessageResult(mockedTransportMessage, expectedResult);

        //assert
        assertTrue(sendMessageResult);
        TestReflection.invoke(verify(mockDeviceMethod, times(0)), "sendMessageAcknowledgement", expectedMessageId);
        TestReflection.invoke(verify(mockDeviceTwin, times(0)), "sendMessageAcknowledgement", expectedMessageId);
        TestReflection.invoke(verify(mockDeviceMessaging, times(1)), "sendMessageAcknowledgement", expectedMessageId);
    }

    //Tests_SRS_MQTTIOTHUBCONNECTION_34_058: [This function shall attempt to receive a message.]
    //Tests_SRS_MQTTIOTHUBCONNECTION_34_060: [If a transport message is successfully received, and the message has a type of DEVICE_TWIN, this function shall set the callback and callback context of this object from the saved values in config for methods.]
    //Tests_SRS_MQTTIOTHUBCONNECTION_34_063: [If a transport message is successfully received, this function shall notify its listener that a message was received and provide the received message.]
    @Test
    public void onMessageArrivedReceivesMessageForTwin() throws TransportException, IOException, MqttException
    {
        //arrange
        final int expectedMessageId = 2000;
        final Object callbackContext = new Object();
        baseExpectations();
        openExpectations(null);
        MqttIotHubConnection connection = new MqttIotHubConnection(mockConfig);
        connection.setListener(mockedIotHubListener);
        connection.open();
        doReturn(null).when(mockDeviceMethod).receive();
        when(mockDeviceTwin.receive()).thenReturn(mockedTransportMessage);
        when(mockedTransportMessage.getMessageType()).thenReturn(MessageType.DEVICE_TWIN);
        when(mockConfig.getDeviceTwinMessageCallback()).thenReturn(mockedMessageCallback);
        when(mockConfig.getDeviceTwinMessageContext()).thenReturn(callbackContext);

        //act
        connection.onMessageArrived(expectedMessageId);

        //assert
        Map<IotHubTransportMessage, Integer> receivedMessagesToAcknowledge = TestReflection.getField(connection, "receivedMessagesToAcknowledge");
        assertEquals(0, receivedMessagesToAcknowledge.size());
        verify(mockedTransportMessage).setMessageCallback(mockedMessageCallback);
        verify(mockedTransportMessage).setMessageCallbackContext(callbackContext);
        verify(mockedIotHubListener).onMessageReceived(mockedTransportMessage, null);
    }


    //Tests_SRS_MQTTIOTHUBCONNECTION_34_061: [If a transport message is successfully received, and the message has a type of DEVICE_METHODS, this function shall set the callback and callback context of this object from the saved values in config for twin.]
    @Test
    public void onMessageArrivedReceivesMessageForMethods() throws TransportException, IOException, MqttException
    {
        //arrange
        final int expectedMessageId = 2000;
        final Object callbackContext = new Object();
        baseExpectations();
        openExpectations(null);
        MqttIotHubConnection connection = new MqttIotHubConnection(mockConfig);
        connection.setListener(mockedIotHubListener);
        connection.open();
        when(mockDeviceMethod.receive()).thenReturn(mockedTransportMessage);
        when(mockedTransportMessage.getMessageType()).thenReturn(MessageType.DEVICE_METHODS);
        when(mockConfig.getDirectMethodsMessageCallback()).thenReturn(mockedMessageCallback);
        when(mockConfig.getDirectMethodsMessageContext()).thenReturn(callbackContext);

        //act
        connection.onMessageArrived(expectedMessageId);
        verify(mockedTransportMessage).setMessageCallback(mockedMessageCallback);
        verify(mockedTransportMessage).setMessageCallbackContext(callbackContext);
        verify(mockedIotHubListener).onMessageReceived(mockedTransportMessage, null);
    }

    //Tests_SRS_MQTTIOTHUBCONNECTION_34_062: [If a transport message is successfully received, and the message has a type of DEVICE_TELEMETRY, this function shall set the callback and callback context of this object from the saved values in config for telemetry.]
    @Test
    public void onMessageArrivedReceivesMessageForTelemetry() throws TransportException, IOException, MqttException
    {
        //arrange
        final int expectedMessageId = 2000;
        final Object callbackContext = new Object();
        baseExpectations();
        openExpectations(null);
        MqttIotHubConnection connection = new MqttIotHubConnection(mockConfig);
        connection.setListener(mockedIotHubListener);
        connection.open();
        doReturn(null).when(mockDeviceMethod).receive();
        doReturn(null).when(mockDeviceTwin).receive();
        when(mockDeviceMessaging.receive()).thenReturn(mockedTransportMessage);
        when(mockedTransportMessage.getMessageType()).thenReturn(MessageType.DEVICE_TELEMETRY);
        when(mockedTransportMessage.getInputName()).thenReturn("inputName");
        when(mockConfig.getDeviceTelemetryMessageCallback("inputName")).thenReturn(mockedMessageCallback);
        when(mockedTransportMessage.getInputName()).thenReturn("inputName");
        when(mockConfig.getDeviceTelemetryMessageContext("inputName")).thenReturn(callbackContext);

        //act
        connection.onMessageArrived(expectedMessageId);
        verify(mockedTransportMessage).setMessageCallback(mockedMessageCallback);
        verify(mockedTransportMessage).setMessageCallbackContext(callbackContext);
        verify(mockedIotHubListener).onMessageReceived(mockedTransportMessage, null);
    }

    //Tests_SRS_MQTTIOTHUBCONNECTION_34_064: [This function shall return the saved connectionId.]
    @Test
    public void getConnectionIdReturnsSavedConnectionId() throws TransportException
    {
        //arrange
        String expectedConnectionId = "1234";
        baseExpectations();
        MqttIotHubConnection connection = new MqttIotHubConnection(mockConfig);
        TestReflection.setField(connection, "connectionId", expectedConnectionId);

        //act
        String actualConnectionId = connection.getConnectionId();

        //assert
        assertEquals(expectedConnectionId, actualConnectionId);
    }

    private void baseExpectations()
    {
        when(mockConfig.getIotHubHostname()).thenReturn(iotHubHostName);
        when(mockConfig.getIotHubName()).thenReturn(hubName);
        when(mockConfig.getDeviceId()).thenReturn(deviceId);
        when(mockConfig.getProductInfo()).thenReturn(mockedProductInfo);
        when(mockedProductInfo.getUserAgentString()).thenReturn("someUserAgentString");
        when(mockedMessage.getBytes()).thenReturn(expectedMessageBody);
        when(mockedMessage.getMessageType()).thenReturn(MessageType.UNKNOWN);
        doReturn(null).when(mockConfig).getProxySettings();
    }

    private void openExpectations(final ProxySettings proxySettings) throws TransportException, MqttException
    {
        doNothing().when(mockDeviceMessaging).start();
    }
}
