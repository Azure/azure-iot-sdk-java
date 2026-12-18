// Copyright (c) Microsoft. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

package com.microsoft.azure.sdk.iot.device.transport;

import com.microsoft.azure.sdk.iot.device.*;
import com.microsoft.azure.sdk.iot.device.exceptions.IotHubClientException;
import com.microsoft.azure.sdk.iot.device.transport.amqps.AmqpsIotHubConnection;
import com.microsoft.azure.sdk.iot.device.transport.amqps.exceptions.AmqpUnauthorizedAccessException;
import com.microsoft.azure.sdk.iot.device.transport.https.HttpsIotHubConnection;
import com.microsoft.azure.sdk.iot.device.transport.https.exceptions.UnauthorizedException;
import com.microsoft.azure.sdk.iot.device.transport.mqtt.MqttIotHubConnection;
import com.microsoft.azure.sdk.iot.device.transport.mqtt.exceptions.MqttUnauthorizedException;
import org.junit.Test;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import static org.mockito.Mockito.*;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.*;

import static com.microsoft.azure.sdk.iot.device.IotHubConnectionStatusChangeReason.*;
import static com.microsoft.azure.sdk.iot.device.transport.IotHubConnectionStatus.*;
import static junit.framework.TestCase.*;

/**
 * Unit tests for IotHubTransport.
 */
@SuppressWarnings("ThrowableNotThrown")
public class IotHubTransportTest
{
    private MockedConstruction<AmqpsIotHubConnection> constructedAmqpsIotHubConnection;
    private final List<List<?>> constructedAmqpsIotHubConnectionArguments = new ArrayList<>();
    private MockedConstruction<MqttIotHubConnection> constructedMqttIotHubConnection;
    private final List<List<?>> constructedMqttIotHubConnectionArguments = new ArrayList<>();
    private MockedConstruction<HttpsIotHubConnection> constructedHttpsIotHubConnection;
    private final List<List<?>> constructedHttpsIotHubConnectionArguments = new ArrayList<>();
    private MockedConstruction<Thread> cleanupThreads;
    private MockedStatic<Executors> executors;
    @org.junit.Before
    public void initializeMockitoScopes()
    {
        // Avoid background cleanup workers while exercising the real transport logic.
        cleanupThreads = mockConstruction(Thread.class);
        executors = mockStatic(Executors.class);
        executors.when(() -> Executors.newScheduledThreadPool(1)).thenReturn(mockedScheduledExecutorService);
        constructedAmqpsIotHubConnection = mockConstruction(AmqpsIotHubConnection.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedAmqpsIotHubConnection)), (mock, context) -> constructedAmqpsIotHubConnectionArguments.add(context.arguments()));
        constructedMqttIotHubConnection = mockConstruction(MqttIotHubConnection.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedMqttIotHubConnection)), (mock, context) -> constructedMqttIotHubConnectionArguments.add(context.arguments()));
        constructedHttpsIotHubConnection = mockConstruction(HttpsIotHubConnection.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedHttpsIotHubConnection)), (mock, context) -> constructedHttpsIotHubConnectionArguments.add(context.arguments()));
        when(mockedPacket.getMessage()).thenReturn(mockedMessage);
        when(mockedPacket.getCallback()).thenReturn(mockedEventCallback);
        when(mockedPacket.getDeviceId()).thenReturn("someDeviceId");
        when(mockedMessage.getMessageId()).thenReturn("messageId");
        when(mockedTransportMessage.getMessageId()).thenReturn("messageId");
        when(mockedTransportException.toIotHubClientException()).thenReturn(
                new IotHubClientException(IotHubStatusCode.ERROR));
        when(mockedIothubServiceException.toIotHubClientException()).thenAnswer(
                invocation -> new IotHubClientException(mockedIothubServiceException.getStatusCode()));
    }

    @org.junit.After
    public void closeMockitoScopes()
    {
        if (executors != null) executors.close();
        if (cleanupThreads != null) cleanupThreads.close();
        if (constructedAmqpsIotHubConnection != null) constructedAmqpsIotHubConnection.close();
        if (constructedMqttIotHubConnection != null) constructedMqttIotHubConnection.close();
        if (constructedHttpsIotHubConnection != null) constructedHttpsIotHubConnection.close();
    }

    private void verifyStatusChange(IotHubConnectionStatus status,
            IotHubConnectionStatusChangeReason reason, Throwable cause)
    {
        ArgumentCaptor<ConnectionStatusChangeContext> context =
                ArgumentCaptor.forClass(ConnectionStatusChangeContext.class);
        verify(mockedIotHubConnectionStatusChangeCallback).onStatusChanged(context.capture());
        assertEquals(status, context.getValue().getNewStatus());
        assertEquals(reason, context.getValue().getNewStatusReason());
        assertSame(cause, context.getValue().getCause());
    }

    private IotHubStatusCode mockedStatus = IotHubStatusCode.ERROR;
    private UnauthorizedException mockedUnauthorizedException = mock(UnauthorizedException.class);
    private MqttUnauthorizedException mockedUnauthorizedExceptionMqttUnauthorizedException = mock(MqttUnauthorizedException.class);
    private AmqpUnauthorizedAccessException mockedUnauthorizedExceptionAmqpUnauthorizedAccessException = mock(AmqpUnauthorizedAccessException.class);

    ClientConfiguration mockedConfig = mock(ClientConfiguration.class, RETURNS_DEEP_STUBS);

    Message mockedMessage = mock(Message.class, RETURNS_DEEP_STUBS);

    IotHubTransportMessage mockedTransportMessage = mock(IotHubTransportMessage.class, RETURNS_DEEP_STUBS);

    TransportException mockedTransportException = mock(TransportException.class);

    IotHubTransportPacket mockedPacket = mock(IotHubTransportPacket.class);

    MessageSentCallback mockedEventCallback = mock(MessageSentCallback.class);

    ScheduledExecutorService mockedScheduledExecutorService = mock(ScheduledExecutorService.class);

    IotHubTransportConnection mockedIotHubTransportConnection = mock(IotHubTransportConnection.class);

    HttpsIotHubConnection mockedHttpsIotHubConnection = mock(HttpsIotHubConnection.class);

    AmqpsIotHubConnection mockedAmqpsIotHubConnection = mock(AmqpsIotHubConnection.class);

    MqttIotHubConnection mockedMqttIotHubConnection = mock(MqttIotHubConnection.class);

    IotHubConnectionStatusChangeCallback mockedIotHubConnectionStatusChangeCallback = mock(IotHubConnectionStatusChangeCallback.class);

    RetryPolicy mockedRetryPolicy = mock(RetryPolicy.class);

    RetryDecision mockedRetryDecision = mock(RetryDecision.class);

    MessageCallback mockedMessageCallback = mock(MessageCallback.class);

    ScheduledExecutorService mockedTaskScheduler = mock(ScheduledExecutorService.class);

    IotHubServiceException mockedIothubServiceException = mock(IotHubServiceException.class);

    //Tests_SRS_IOTHUBTRANSPORT_34_001: [The constructor shall save the default config.]
    //Tests_SRS_IOTHUBTRANSPORT_34_003: [The constructor shall set the connection status as DISCONNECTED and the current retry attempt to 0.]
    @Test
    public void constructorSucceeds()
    {
        //act
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);

        //assert
        assertEquals(DISCONNECTED, TestReflection.getField(transport, "connectionStatus"));
        Map<String, ClientConfiguration> configs = TestReflection.getField(transport, "deviceClientConfigs");
        assertEquals(1, configs.size());
        assertEquals(configs.values().iterator().next(), mockedConfig);
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_002: [If the provided config is null, this function shall throw an IllegalArgumentException.]
    @Test (expected = IllegalArgumentException.class)
    public void constructorThrowsForNullConfig()
    {
        //act
        IotHubTransport transport = new IotHubTransport(null, mockedIotHubConnectionStatusChangeCallback, false);
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_004: [This function shall retrieve a packet from the inProgressPackets queue with the message id from the provided message if there is one.]
    //Tests_SRS_IOTHUBTRANSPORT_34_006: [If there was a packet in the inProgressPackets queue tied to the provided message, and the provided throwable is a TransportException, this function shall call "handleMessageException" with the provided packet and transport exception.]
    @Test
    public void onMessageSentRetrievesFromInProgressAndCallsHandleMessageExceptionForTransportException()
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        final String messageId = "1234";
        final Map<String, IotHubTransportPacket> inProgressPackets = new ConcurrentHashMap<>();
        inProgressPackets.put(messageId, mockedPacket);
        TestReflection.setField(transport, "connectionStatus", CONNECTED);
        TestReflection.setField(transport, "inProgressPackets", inProgressPackets);
        when(mockedMessage.getMessageId()).thenReturn(messageId);

        //act
        transport.onMessageSent(mockedMessage, null, mockedTransportException);

        //assert
        assertTrue(inProgressPackets.isEmpty());
        verify(mockedPacket).incrementRetryAttempt();
        verify(mockedPacket).setStatus(IotHubStatusCode.ERROR);
        assertTrue(transport.hasCallbacksToExecute());
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_005: [If there was a packet in the inProgressPackets queue tied to the provided message, and the provided throwable is null, this function shall set the status of that packet to OK and add it to the callbacks queue.]
    @Test
    public void onMessageSentRetrievesFromInProgressAndAddsToCallbackForNoException()
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        final String messageId = "1234";
        final Map<String, IotHubTransportPacket> inProgressPackets = new ConcurrentHashMap<>();
        inProgressPackets.put(messageId, mockedPacket);
        TestReflection.setField(transport, "connectionStatus", CONNECTED);
        TestReflection.setField(transport, "inProgressPackets", inProgressPackets);
        when(mockedMessage.getMessageId()).thenReturn(messageId);

        //act
        transport.onMessageSent(mockedMessage, null, null);

        //assert
        Queue<IotHubTransportPacket> callbackPacketsQueue = TestReflection.getField(transport, "callbackPacketsQueue");
        assertEquals(1, callbackPacketsQueue.size());
        assertTrue(callbackPacketsQueue.contains(mockedPacket));
        verify(mockedPacket, times(1)).setStatus(IotHubStatusCode.OK);
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_009: [If this function is called with a non-null message and a null exception, this function shall add that message to the receivedMessagesQueue.]
    @Test
    public void onMessageReceivedWithMessageAndNoExceptionAddsToQueue()
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);

        //act
        transport.onMessageReceived(mockedTransportMessage, null);

        //assert
        Queue<IotHubTransportPacket> receivedMessagesQueue = TestReflection.getField(transport, "receivedMessagesQueue");
        assertEquals(1, receivedMessagesQueue.size());
        assertEquals(mockedTransportMessage, receivedMessagesQueue.poll());
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_014: [If the provided connectionId is associated with the current connection, This function shall invoke updateStatus with status CONNECTED, change reason CONNECTION_OK and a null throwable.]
    @Test
    public void onConnectionEstablishedCallsUpdateStatus()
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        final String expectedConnectionId = "1234";
        TestReflection.setField(transport, "iotHubTransportConnection", mockedIotHubTransportConnection);

        when(mockedIotHubTransportConnection.getConnectionId()).thenReturn(expectedConnectionId);

        //act
        transport.onConnectionEstablished(expectedConnectionId);

        //assert
        assertEquals(CONNECTED, TestReflection.getField(transport, "connectionStatus"));
        verifyStatusChange(CONNECTED, CONNECTION_OK, null);
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_016: [If the connection status of this object is DISCONNECTED_RETRYING, this function shall throw a TransportException.]
    @Test (expected = TransportException.class)
    public void openThrowsIfConnectionStatusIsDisconnectedRetrying() throws IotHubClientException, TransportException
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        TestReflection.setField(transport, "connectionStatus", DISCONNECTED_RETRYING);
        Collection<ClientConfiguration> configs = new ArrayList<>();
        configs.add(mockedConfig);

        //act
        transport.open(false);
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_019: [This function shall open the invoke the method openConnection.]
    @Test
    public void openCallsOpenConnection() throws IotHubClientException, TransportException
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");

        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        TestReflection.setField(transport, "connectionStatus", DISCONNECTED);
        Collection<ClientConfiguration> configs = new ArrayList<>();
        configs.add(mockedConfig);

        TestReflection.setField(transport, "iotHubTransportConnection", mockedIotHubTransportConnection);

        //act
        transport.open(false);

        //assert
        verify(mockedIotHubTransportConnection).setListener(transport);
        verify(mockedIotHubTransportConnection).open();
        assertEquals(CONNECTED, TestReflection.getField(transport, "connectionStatus"));
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_017: [If the connection status of this object is CONNECTED, this function shall do nothing.]
    @Test
    public void openDoesNothingIfConnectionStatusIsConnected() throws IotHubClientException, TransportException
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");

        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        TestReflection.setField(transport, "connectionStatus", CONNECTED);
        Collection<ClientConfiguration> configs = new ArrayList<>();
        configs.add(mockedConfig);

        //act
        transport.open(false);
        assertTrue(constructedHttpsIotHubConnection.constructed().isEmpty());
        assertTrue(constructedMqttIotHubConnection.constructed().isEmpty());
        assertTrue(constructedAmqpsIotHubConnection.constructed().isEmpty());
        verifyNoInteractions(mockedIotHubTransportConnection);
    }


    //Tests_SRS_IOTHUBTRANSPORT_34_026: [If the supplied reason is null, this function shall throw an IllegalArgumentException.]
    @Test (expected = IllegalArgumentException.class)
    public void closeThrowsForNullReason() throws IotHubClientException, TransportException
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);

        //act
        transport.close(null, mockedTransportException);
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_021: [This function shall move all waiting messages to the callback queue with status MESSAGE_CANCELLED_ONCLOSE.]
    //Tests_SRS_IOTHUBTRANSPORT_34_022: [This function shall move all in progress messages to the callback queue with status MESSAGE_CANCELLED_ONCLOSE.]
    //Tests_SRS_IOTHUBTRANSPORT_34_023: [This function shall invoke all callbacks.]
    //Tests_SRS_IOTHUBTRANSPORT_34_024: [This function shall close the connection.]
    //Tests_SRS_IOTHUBTRANSPORT_34_025: [This function shall invoke updateStatus with status DISCONNECTED and the supplied reason and cause.]
    @Test
    public void closeMovesAllWaitingAndInProgressMessagesToCallbackQueueWithStatusMessageCancelledOnClose() throws IotHubClientException, TransportException
    {
        //arrange
        when(mockedPacket.getStatus()).thenReturn(IotHubStatusCode.MESSAGE_CANCELLED_ONCLOSE);
        final Queue<IotHubTransportPacket> waitingPacketsQueue = new ConcurrentLinkedQueue<>();
        final Map<String, IotHubTransportPacket> inProgressPackets = new ConcurrentHashMap<>();
        final Queue<IotHubTransportPacket> callbackPacketsQueue = new ConcurrentLinkedQueue<>();
        waitingPacketsQueue.add(mockedPacket);
        waitingPacketsQueue.add(mockedPacket);
        inProgressPackets.put("1", mockedPacket);
        inProgressPackets.put("2", mockedPacket);

        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        TestReflection.setField(transport, "connectionStatus", CONNECTED);
        TestReflection.setField(transport, "waitingPacketsQueue", waitingPacketsQueue);
        TestReflection.setField(transport, "inProgressPackets", inProgressPackets);
        TestReflection.setField(transport, "callbackPacketsQueue", callbackPacketsQueue);
        TestReflection.setField(transport, "taskScheduler", mockedScheduledExecutorService);
        TestReflection.setField(transport, "iotHubTransportConnection", mockedIotHubTransportConnection);



        //act
        transport.close(RETRY_EXPIRED, mockedTransportException);

        //assert
        assertTrue(waitingPacketsQueue.isEmpty());
        assertTrue(inProgressPackets.isEmpty());
        assertTrue(callbackPacketsQueue.isEmpty());
        verify(mockedPacket, times(4)).setStatus(IotHubStatusCode.MESSAGE_CANCELLED_ONCLOSE);
        verify(mockedEventCallback, times(4)).onMessageSent(
                eq(mockedMessage), any(IotHubClientException.class), isNull());
        verify(mockedIotHubTransportConnection, times(1)).close();
        assertEquals(DISCONNECTED, TestReflection.getField(transport, "connectionStatus"));
        verifyStatusChange(DISCONNECTED, RETRY_EXPIRED, mockedTransportException);
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_032: [If the provided exception is not a TransportException, this function shall return COMMUNICATION_ERROR.]
    @Test
    public void exceptionToStatusChangeReasonWithNonTransportException()
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);

        //act
        IotHubConnectionStatusChangeReason reason = TestReflection.invoke(transport, "exceptionToStatusChangeReason", new Class[] {Throwable.class}, new IOException());

        //assert
        assertEquals(COMMUNICATION_ERROR, reason);
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_033: [If the provided exception is a retryable TransportException, this function shall return NO_NETWORK.]
    @Test
    public void exceptionToStatusChangeReasonWithRetryableTransportException()
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);

        when(mockedTransportException.isRetryable()).thenReturn(true);

        //act
        IotHubConnectionStatusChangeReason reason = TestReflection.invoke(transport, "exceptionToStatusChangeReason", new Class[] {Throwable.class}, mockedTransportException);

        //assert
        assertEquals(NO_NETWORK, reason);
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_034: [If the provided exception is a TransportException that isn't retryable and the saved sas token has expired, this function shall return EXPIRED_SAS_TOKEN.]
    @Test
    public void exceptionToStatusChangeReasonSasTokenExpired()
    {
        //arrange
        when(mockedConfig.getAuthenticationType()).thenReturn(ClientConfiguration.AuthType.SAS_TOKEN);
        when(mockedConfig.getSasTokenAuthentication().isSasTokenExpired()).thenReturn(true);

        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);

        //act
        IotHubConnectionStatusChangeReason reason = TestReflection.invoke(transport, "exceptionToStatusChangeReason", new Class[] {Throwable.class}, mockedTransportException);

        //assert
        assertEquals(EXPIRED_SAS_TOKEN, reason);
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_035: [If the provided exception is a TransportException that isn't retryable and the saved sas token has not expired, but the exception is an unauthorized exception, this function shall return BAD_CREDENTIAL]
    @Test
    public void exceptionToStatusChangeReasonBadCredentialForAmqpUnauthorizedException()
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);

        when(mockedTransportException.isRetryable()).thenReturn(false);
        when(mockedConfig.getAuthenticationType()).thenReturn(ClientConfiguration.AuthType.X509_CERTIFICATE);

        //act
        IotHubConnectionStatusChangeReason reason = TestReflection.invoke(transport, "exceptionToStatusChangeReason", new Class[] {Throwable.class}, mockedUnauthorizedExceptionAmqpUnauthorizedAccessException);

        //assert
        assertEquals(BAD_CREDENTIAL, reason);
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_035: [If the provided exception is a TransportException that isn't retryable and the saved sas token has not expired, but the exception is an unauthorized exception, this function shall return BAD_CREDENTIAL]
    @Test
    public void exceptionToStatusChangeReasonBadCredentialForMqttUnauthorizedException()
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);

        when(mockedTransportException.isRetryable()).thenReturn(false);
        when(mockedConfig.getAuthenticationType()).thenReturn(ClientConfiguration.AuthType.X509_CERTIFICATE);

        //act
        IotHubConnectionStatusChangeReason reason = TestReflection.invoke(transport, "exceptionToStatusChangeReason", new Class[] {Throwable.class}, mockedUnauthorizedExceptionMqttUnauthorizedException);

        //assert
        assertEquals(BAD_CREDENTIAL, reason);
    }


    //Tests_SRS_IOTHUBTRANSPORT_34_035: [If the provided exception is a TransportException that isn't retryable and the saved sas token has not expired, but the exception is an unauthorized exception, this function shall return BAD_CREDENTIAL]
    @Test
    public void exceptionToStatusChangeReasonBadCredentialForGenericUnauthorizedException()
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);

        when(mockedTransportException.isRetryable()).thenReturn(false);
        when(mockedConfig.getAuthenticationType()).thenReturn(ClientConfiguration.AuthType.X509_CERTIFICATE);

        //act
        IotHubConnectionStatusChangeReason reason = TestReflection.invoke(transport, "exceptionToStatusChangeReason", new Class[] {Throwable.class}, mockedUnauthorizedException);

        //assert
        assertEquals(BAD_CREDENTIAL, reason);
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_035: [If the default config's protocol is HTTPS, this function shall set this object's iotHubTransportConnection to a new HttpsIotHubConnection object.]
    //Tests_SRS_IOTHUBTRANSPORT_34_038: [This function shall set this object as the listener of the iotHubTransportConnection object.]
    //Tests_SRS_IOTHUBTRANSPORT_34_039: [This function shall open the iotHubTransportConnection object with the saved list of configs.]
    //Tests_SRS_IOTHUBTRANSPORT_34_040: [This function shall invoke the method updateStatus with status CONNECTED, reason CONNECTION_OK, and a null throwable.]
    @Test
    public void openConnectionWithHttp()
    {
        //arrange

        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");

        when(mockedConfig.getProtocol()).thenReturn(IotHubClientProtocol.HTTPS);

        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        ((Map<String, ClientConfiguration>) TestReflection.getField(transport, "deviceClientConfigs")).put("someDeviceId", mockedConfig);
        TestReflection.setField(transport, "iotHubTransportConnection", null);

        //act
        TestReflection.invoke(transport, "openConnection");

        //assert
        verify(mockedHttpsIotHubConnection, times(1)).setListener(transport);
        verify(mockedHttpsIotHubConnection, times(1)).open();
        assertSame(mockedConfig, constructedHttpsIotHubConnectionArguments.get(0).get(0));
        assertEquals(CONNECTED, TestReflection.getField(transport, "connectionStatus"));
        verifyStatusChange(CONNECTED, CONNECTION_OK, null);
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_036: [If the default config's protocol is MQTT or MQTT_WS, this function shall set this object's iotHubTransportConnection to a new MqttIotHubConnection object.]
    @Test
    public void openConnectionWithMqtt() throws TransportException
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");

        when(mockedConfig.getProtocol()).thenReturn(IotHubClientProtocol.MQTT);

        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        ((Map<String, ClientConfiguration>) TestReflection.getField(transport, "deviceClientConfigs")).put("someDeviceId", mockedConfig);

        //act
        TestReflection.invoke(transport, "openConnection");

        //assert
        verify(mockedMqttIotHubConnection, times(1)).setListener(transport);
        verify(mockedMqttIotHubConnection, times(1)).open();
        assertSame(mockedConfig, constructedMqttIotHubConnectionArguments.get(0).get(0));
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_036: [If the default config's protocol is MQTT or MQTT_WS, this function shall set this object's iotHubTransportConnection to a new MqttIotHubConnection object.]
    @Test
    public void openConnectionWithMqttWS() throws TransportException
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");

        when(mockedConfig.getProtocol()).thenReturn(IotHubClientProtocol.MQTT_WS);

        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        ((Map<String, ClientConfiguration>) TestReflection.getField(transport, "deviceClientConfigs")).put("someDeviceId", mockedConfig);

        //act
        TestReflection.invoke(transport, "openConnection");

        //assert
        verify(mockedMqttIotHubConnection, times(1)).setListener(transport);
        verify(mockedMqttIotHubConnection, times(1)).open();
        assertSame(mockedConfig, constructedMqttIotHubConnectionArguments.get(0).get(0));
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_037: [If the default config's protocol is AMQPS or AMQPS_WS, this function shall set this object's iotHubTransportConnection to a new AmqpsIotHubConnection object.]
    @Test
    public void openConnectionWithAmqps() throws TransportException
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");

        when(mockedConfig.getProtocol()).thenReturn(IotHubClientProtocol.AMQPS);

        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        ((Map<String, ClientConfiguration>) TestReflection.getField(transport, "deviceClientConfigs")).put("someDeviceId", mockedConfig);

        //act
        TestReflection.invoke(transport, "openConnection");

        //assert
        verify(mockedAmqpsIotHubConnection, times(1)).setListener(transport);
        verify(mockedAmqpsIotHubConnection, times(1)).open();
        assertSame(mockedConfig, constructedAmqpsIotHubConnectionArguments.get(0).get(0));
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_037: [If the default config's protocol is AMQPS or AMQPS_WS, this function shall set this object's iotHubTransportConnection to a new AmqpsIotHubConnection object.]
    @Test
    public void openConnectionWithAmqpsWS() throws TransportException
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        when(mockedConfig.getProtocol()).thenReturn(IotHubClientProtocol.AMQPS_WS);
        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        ((Map<String, ClientConfiguration>) TestReflection.getField(transport, "deviceClientConfigs")).put("someDeviceId", mockedConfig);

        //act
        TestReflection.invoke(transport, "openConnection");

        //assert
        verify(mockedAmqpsIotHubConnection, times(1)).setListener(transport);
        verify(mockedAmqpsIotHubConnection, times(1)).open();
        assertSame(mockedConfig, constructedAmqpsIotHubConnectionArguments.get(0).get(0));
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_043: [This function return true if and only if there are no packets in the waiting queue, in progress, or in the callbacks queue.]
    @Test
    public void isEmptyReturnsTrueIfAllQueuesEmpty()
    {
        //arrange
        final Queue<IotHubTransportPacket> waitingPacketsQueue = new ConcurrentLinkedQueue<>();
        final Map<String, IotHubTransportPacket> inProgressPackets = new ConcurrentHashMap<>();
        final Queue<IotHubTransportPacket> callbackPacketsQueue = new ConcurrentLinkedQueue<>();

        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");

        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        TestReflection.setField(transport, "waitingPacketsQueue", waitingPacketsQueue);
        TestReflection.setField(transport, "inProgressPackets", inProgressPackets);
        TestReflection.setField(transport, "callbackPacketsQueue", callbackPacketsQueue);

        //act
        boolean isEmpty = transport.isEmpty();

        //assert
        assertTrue(isEmpty);
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_043: [This function return true if and only if there are no packets in the waiting queue, in progress, or in the callbacks queue.]
    @Test
    public void isEmptyReturnsFalseIfWaitingQueueNotEmpty()
    {
        //arrange
        final Queue<IotHubTransportPacket> waitingPacketsQueue = new ConcurrentLinkedQueue<>();
        final Map<String, IotHubTransportPacket> inProgressPackets = new ConcurrentHashMap<>();
        final Queue<IotHubTransportPacket> callbackPacketsQueue = new ConcurrentLinkedQueue<>();
        waitingPacketsQueue.add(mockedPacket);

        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");

        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        TestReflection.setField(transport, "waitingPacketsQueue", waitingPacketsQueue);
        TestReflection.setField(transport, "inProgressPackets", inProgressPackets);
        TestReflection.setField(transport, "callbackPacketsQueue", callbackPacketsQueue);

        //act
        boolean isEmpty = transport.isEmpty();

        //assert
        assertFalse(isEmpty);
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_043: [This function return true if and only if there are no packets in the waiting queue, in progress, or in the callbacks queue.]
    @Test
    public void isEmptyReturnsFalseIfInProgressMapNotEmpty()
    {
        //arrange
        final Queue<IotHubTransportPacket> waitingPacketsQueue = new ConcurrentLinkedQueue<>();
        final Map<String, IotHubTransportPacket> inProgressPackets = new ConcurrentHashMap<>();
        final Queue<IotHubTransportPacket> callbackPacketsQueue = new ConcurrentLinkedQueue<>();
        inProgressPackets.put("asdf", mockedPacket);

        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        TestReflection.setField(transport, "waitingPacketsQueue", waitingPacketsQueue);
        TestReflection.setField(transport, "inProgressPackets", inProgressPackets);
        TestReflection.setField(transport, "callbackPacketsQueue", callbackPacketsQueue);

        //act
        boolean isEmpty = transport.isEmpty();

        //assert
        assertFalse(isEmpty);
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_043: [This function return true if and only if there are no packets in the waiting queue, in progress, or in the callbacks queue.]
    @Test
    public void isEmptyReturnsFalseIfCallbackQueueNotEmpty()
    {
        //arrange
        final Queue<IotHubTransportPacket> waitingPacketsQueue = new ConcurrentLinkedQueue<>();
        final Map<String, IotHubTransportPacket> inProgressPackets = new ConcurrentHashMap<>();
        final Queue<IotHubTransportPacket> callbackPacketsQueue = new ConcurrentLinkedQueue<>();
        callbackPacketsQueue.add(mockedPacket);

        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");

        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        TestReflection.setField(transport, "waitingPacketsQueue", waitingPacketsQueue);
        TestReflection.setField(transport, "inProgressPackets", inProgressPackets);
        TestReflection.setField(transport, "callbackPacketsQueue", callbackPacketsQueue);

        //act
        boolean isEmpty = transport.isEmpty();

        //assert
        assertFalse(isEmpty);
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_044: [This function shall return if the provided start time was long enough ago that it has passed the device operation timeout threshold.]
    @Test
    public void hasOperationTimedOutTrue()
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");

        IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        when(mockedConfig.getOperationTimeout()).thenReturn(0L);

        //act
        boolean hasTimedOut = TestReflection.invoke(transport, "hasOperationTimedOut", 1L);

        //assert
        assertTrue(hasTimedOut);
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_077: [If the provided start time is 0, this function shall return false.]
    @Test
    public void hasOperationTimedOutReturnsFalseIfProvidedTimeIsZero()
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        when(mockedConfig.getOperationTimeout()).thenReturn(0L);

        //act
        boolean hasTimedOut = TestReflection.invoke(transport, "hasOperationTimedOut", 0L);

        //assert
        assertFalse(hasTimedOut);
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_044: [This function shall return if the provided start time was long enough ago that it has passed the device operation timeout threshold.]
    @Test
    public void hasOperationTimedOutFalse()
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        when(mockedConfig.getOperationTimeout()).thenReturn(Long.MAX_VALUE);

        //act
        boolean hasTimedOut = TestReflection.invoke(transport, "hasOperationTimedOut", System.currentTimeMillis());

        //assert
        assertFalse(hasTimedOut);
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_041: [If this object's connection state is DISCONNECTED, this function shall throw an IllegalStateException.]
    @Test (expected = IllegalStateException.class)
    public void addMessageThrowsIfDisconnected()
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");

        IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        TestReflection.setField(transport, "connectionStatus", DISCONNECTED);

        //act
        Object context = new Object();
        transport.addMessage(mockedMessage, mockedEventCallback, context, null);
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_042: [This function shall build a transport packet from the provided message, callback, and context and then add that packet to the waiting queue.]
    @Test
    public void addMessageAddsMessage()
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        TestReflection.setField(transport, "connectionStatus", CONNECTED);
        Queue<IotHubTransportPacket> waitingPacketsQueue = new ConcurrentLinkedQueue<>();
        TestReflection.setField(transport, "waitingPacketsQueue", waitingPacketsQueue);



        //act
        Object context = new Object();
        transport.addMessage(mockedMessage, mockedEventCallback, context, null);

        //assert
        assertEquals(1, waitingPacketsQueue.size());
        IotHubTransportPacket packet = waitingPacketsQueue.peek();
        assertSame(mockedMessage, packet.getMessage());
        assertSame(mockedEventCallback, packet.getCallback());
        assertSame(context, packet.getContext());
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_043: [If the connection status of this object is not CONNECTED, this function shall do nothing]
    @Test
    public void sendMessagesDoesNothingIfNotConnected()
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        TestReflection.setField(transport, "connectionStatus", DISCONNECTED);
        Queue<IotHubTransportPacket> waitingPacketsQueue = new ConcurrentLinkedQueue<>();
        waitingPacketsQueue.add(mockedPacket);
        TestReflection.setField(transport, "waitingPacketsQueue", waitingPacketsQueue);

        //act
        transport.sendMessages();

        //assert
        assertFalse(waitingPacketsQueue.isEmpty());
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_044: [This function continue to dequeue packets saved in the waiting
    // queue and send them until connection status isn't CONNECTED or until 10 messages have been sent]
    @Test
    public void sendMessagesSendsMessages() throws TransportException
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");

        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        final int MAX_MESSAGES_TO_SEND_PER_THREAD = TestReflection.getField(transport, "DEFAULT_MAX_MESSAGES_TO_SEND_PER_THREAD");
        TestReflection.setField(transport, "connectionStatus", CONNECTED);
        Queue<IotHubTransportPacket> waitingPacketsQueue = new ConcurrentLinkedQueue<>();
        for (int i = 0; i < MAX_MESSAGES_TO_SEND_PER_THREAD + 1; i++)
        {
            waitingPacketsQueue.add(mockedPacket);
        }

        TestReflection.setField(transport, "waitingPacketsQueue", waitingPacketsQueue);
        TestReflection.setField(transport, "iotHubTransportConnection", mockedIotHubTransportConnection);
        when(mockedIotHubTransportConnection.sendMessage(mockedMessage)).thenReturn(IotHubStatusCode.OK);

        //act
        transport.sendMessages();

        //assert
        assertEquals(1, waitingPacketsQueue.size());
        verify(mockedIotHubTransportConnection, times(MAX_MESSAGES_TO_SEND_PER_THREAD)).sendMessage(mockedMessage);
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_045: [This function shall dequeue each packet in the callback queue and onStatusChanged
    // their saved callback with their saved status and context]
    @Test
    public void invokeCallbacksInvokesAllCallbacks()
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        Queue<IotHubTransportPacket> callbackPacketsQueue = new ConcurrentLinkedQueue<>();
        callbackPacketsQueue.add(mockedPacket);
        callbackPacketsQueue.add(mockedPacket);
        callbackPacketsQueue.add(mockedPacket);
        TestReflection.setField(transport, "callbackPacketsQueue", callbackPacketsQueue);
        final Object context = new Object();
        when(mockedPacket.getCallback()).thenReturn(mockedEventCallback);
        when(mockedPacket.getContext()).thenReturn(context);
        when(mockedPacket.getStatus()).thenReturn(mockedStatus);

        //act
        transport.invokeCallbacks();

        //assert
        assertTrue(callbackPacketsQueue.isEmpty());
        verify(mockedEventCallback, times(3)).onMessageSent(eq(mockedMessage), nullable(IotHubClientException.class), eq(context));
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_046: [If this object's connection status is not CONNEECTED, this function shall do nothing.]
    @Test
    public void handleMessageDoesNothingIfNotConnected() throws IotHubClientException, TransportException
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        TestReflection.setField(transport, "connectionStatus", DISCONNECTED);
        Queue<IotHubTransportMessage> receivedMessagesQueue = new ConcurrentLinkedQueue<>();
        receivedMessagesQueue.add(mockedTransportMessage);
        receivedMessagesQueue.add(mockedTransportMessage);
        TestReflection.setField(transport, "receivedMessagesQueue", receivedMessagesQueue);

        TestReflection.setField(transport, "iotHubTransportConnection", mockedHttpsIotHubConnection);

        //act
        transport.handleMessage();

        //assert
        assertEquals(2, receivedMessagesQueue.size());
        verifyNoInteractions(mockedHttpsIotHubConnection);
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_047: [If this object's connection status is CONNECTED and is using HTTPS,
    // this function shall invoke addReceivedMessagesOverHttpToReceivedQueue.]
    @Test
    public void handleMessageChecksForHttpMessages() throws IotHubClientException, TransportException
    {
        //arrange
        when(mockedTransportMessage.getMessageCallback()).thenReturn(mockedMessageCallback);
        when(mockedMessageCallback.onCloudToDeviceMessageReceived(eq(mockedTransportMessage), any()))
                .thenReturn(IotHubMessageResult.COMPLETE);
        when(mockedHttpsIotHubConnection.sendMessageResult(mockedTransportMessage, IotHubMessageResult.COMPLETE))
                .thenReturn(true);

        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        TestReflection.setField(transport, "connectionStatus", CONNECTED);
        Queue<IotHubTransportMessage> receivedMessagesQueue = new ConcurrentLinkedQueue<>();
        receivedMessagesQueue.add(mockedTransportMessage);
        receivedMessagesQueue.add(mockedTransportMessage);
        TestReflection.setField(transport, "receivedMessagesQueue", receivedMessagesQueue);

        TestReflection.setField(transport, "iotHubTransportConnection", mockedHttpsIotHubConnection);

        //act
        transport.handleMessage();

        //assert
        assertEquals(1, receivedMessagesQueue.size());
        verify(mockedHttpsIotHubConnection).receiveMessage();
        verify(mockedMessageCallback).onCloudToDeviceMessageReceived(eq(mockedTransportMessage), any());
        verify(mockedHttpsIotHubConnection).sendMessageResult(mockedTransportMessage, IotHubMessageResult.COMPLETE);
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_048: [If this object's connection status is CONNECTED and there is a
    // received message in the queue, this function shall acknowledge the received message
    @Test
    public void handleMessageAcknowledgesAReceivedMessages() throws IotHubClientException, TransportException
    {
        //arrange
        when(mockedTransportMessage.getMessageCallback()).thenReturn(mockedMessageCallback);
        when(mockedMessageCallback.onCloudToDeviceMessageReceived(eq(mockedTransportMessage), any()))
                .thenReturn(IotHubMessageResult.COMPLETE);
        when(mockedIotHubTransportConnection.sendMessageResult(mockedTransportMessage, IotHubMessageResult.COMPLETE))
                .thenReturn(true);
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        TestReflection.setField(transport, "connectionStatus", CONNECTED);
        Queue<IotHubTransportMessage> receivedMessagesQueue = new ConcurrentLinkedQueue<>();
        receivedMessagesQueue.add(mockedTransportMessage);
        receivedMessagesQueue.add(mockedTransportMessage);
        TestReflection.setField(transport, "receivedMessagesQueue", receivedMessagesQueue);
        TestReflection.setField(transport, "iotHubTransportConnection", mockedIotHubTransportConnection);

        //act
        transport.handleMessage();

        //assert
        assertEquals(1, receivedMessagesQueue.size());
        verify(mockedMessageCallback).onCloudToDeviceMessageReceived(eq(mockedTransportMessage), any());
        verify(mockedIotHubTransportConnection).sendMessageResult(mockedTransportMessage, IotHubMessageResult.COMPLETE);
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_051: [If the provided callback is null but the context is not, this function shall throw an IllegalArgumentException.]
    @Test(expected = IllegalArgumentException.class)
    public void setConnectionStatusChangeCallbackThrowsForNullCallback()
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);

        //act
        transport.setConnectionStatusChangeCallback(null, new Object(), "someString");
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_051: [If the provided callback is null but the context is not, this function shall throw an IllegalArgumentException.]
    @Test
    public void setConnectionStatusChangeCallbackDoesNotThrowForNullCallbackIfContextIsAlsoNull()
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");

        IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);

        //act
        transport.setConnectionStatusChangeCallback(null, null, "someDeviceId");
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_053: [This function shall onStatusChanged the callback associate with the provided
    // transport message with the provided message and its saved callback context.]
    //Tests_SRS_IOTHUBTRANSPORT_34_054: [This function shall send the message callback result along the
    // connection as the ack to the service.]
    @Test
    public void acknowledgeReceivedMessageSendsAck() throws TransportException
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        final Object context = new Object();
        TestReflection.setField(transport, "iotHubTransportConnection", mockedIotHubTransportConnection);
        when(mockedTransportMessage.getMessageCallback()).thenReturn(mockedMessageCallback);
        when(mockedTransportMessage.getMessageCallbackContext()).thenReturn(context);
        when(mockedMessageCallback.onCloudToDeviceMessageReceived(mockedTransportMessage, context)).thenReturn(IotHubMessageResult.COMPLETE);

        //act
        TestReflection.invoke(transport, "acknowledgeReceivedMessage", mockedTransportMessage);

        //assert
        verify(mockedIotHubTransportConnection, times(1)).sendMessageResult(mockedTransportMessage, IotHubMessageResult.COMPLETE);
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_055: [If an exception is thrown while acknowledging the received message,
    // this function shall add the received message back into the receivedMessagesQueue and then rethrow the exception.]
    @Test
    public void acknowledgeReceivedMessageReQueuesFailedMessages() throws TransportException
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        final Object context = new Object();
        TestReflection.setField(transport, "iotHubTransportConnection", mockedIotHubTransportConnection);
        when(mockedTransportMessage.getMessageCallback()).thenReturn(mockedMessageCallback);
        when(mockedTransportMessage.getMessageCallbackContext()).thenReturn(context);
        when(mockedMessageCallback.onCloudToDeviceMessageReceived(mockedTransportMessage, context)).thenReturn(IotHubMessageResult.COMPLETE);
        doAnswer(invocation -> { throw mockedTransportException; }).when(mockedIotHubTransportConnection).sendMessageResult(mockedTransportMessage, IotHubMessageResult.COMPLETE);

        boolean exceptionRethrown = false;

        //act
        try
        {
            TestReflection.invoke(transport, "acknowledgeReceivedMessage", mockedTransportMessage);
        }
        catch (Exception e)
        {
            exceptionRethrown = true;
        }

        //assert
        assertTrue(exceptionRethrown);
        Queue<IotHubTransportMessage> receivedMessagesQueue = TestReflection.getField(transport, "receivedMessagesQueue");
        assertEquals(1, receivedMessagesQueue.size());
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_056: [If the saved http transport connection can receive a message, add it to receivedMessagesQueue.]
    @Test
    public void addReceivedMessagesOverHttpToReceivedQueueChecksForHttpMessages() throws TransportException
    {
        //arrange
        when(mockedHttpsIotHubConnection.receiveMessage()).thenReturn(mockedTransportMessage);
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");

        IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        TestReflection.setField(transport, "iotHubTransportConnection", mockedHttpsIotHubConnection);

        //act
        TestReflection.invoke(transport, "addReceivedMessagesOverHttpToReceivedQueue");

        //assert
        Queue<IotHubTransportMessage> receivedMessagesQueue = TestReflection.getField(transport, "receivedMessagesQueue");
        assertEquals(1, receivedMessagesQueue.size());
        assertSame(mockedTransportMessage, receivedMessagesQueue.peek());
        verify(mockedHttpsIotHubConnection, times(1)).receiveMessage();
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_063: [If the provided transportException is retryable, the packet has not
    // timed out, and the retry policy allows, this function shall schedule a task to add the provided
    // packet to the waiting list after the amount of time determined by the retry policy.]
    @Test
    public void handleMessageExceptionSchedulesRetryIfRetryable()
    {
        //arrange
        final String deviceId = "someDeviceId";
        when(mockedPacket.getStartTimeMillis()).thenReturn(System.currentTimeMillis());
        when(mockedConfig.getOperationTimeout()).thenReturn(Long.MAX_VALUE);
        when(mockedConfig.getDeviceId()).thenReturn(deviceId);
        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);

        final long expectedDelay = 1234;
        final long duration = expectedDelay;
        TestReflection.setField(transport, "taskScheduler", mockedTaskScheduler);
        when(mockedTransportException.isRetryable()).thenReturn(true);
        when(mockedConfig.getRetryPolicy()).thenReturn(mockedRetryPolicy);
        when(mockedRetryPolicy.getRetryDecision(anyInt(), eq(mockedTransportException))).thenReturn(mockedRetryDecision);
        when(mockedRetryDecision.shouldRetry()).thenReturn(true);
        when(mockedRetryDecision.getDuration()).thenReturn(duration);
        when(mockedPacket.getDeviceId()).thenReturn(deviceId);

        //act
        TestReflection.invoke(transport, "handleMessageException", mockedPacket, mockedTransportException);

        //assert
        verify(mockedPacket, times(1)).incrementRetryAttempt();
        ArgumentCaptor<IotHubTransport.MessageRetryRunnable> retry =
                ArgumentCaptor.forClass(IotHubTransport.MessageRetryRunnable.class);
        verify(mockedTaskScheduler).schedule(retry.capture(), eq(expectedDelay), eq(TimeUnit.MILLISECONDS));
        assertFalse(transport.hasCallbacksToExecute());
        assertFalse(transport.hasMessagesToSend());
        retry.getValue().run();
        Queue<IotHubTransportPacket> waiting = TestReflection.getField(transport, "waitingPacketsQueue");
        assertSame(mockedPacket, waiting.peek());
        assertEquals(1, transport.getSendThreadSemaphore().availablePermits());
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_064: [If the provided transportException is not retryable, the packet has expired,
    // or if the retry policy says to not retry, this function shall add the provided packet to the callback queue.]
    @Test
    public void handleMessageExceptionDoesNotRetryIfDeviceOperationTimedOut()
    {
        //arrange
        when(mockedPacket.getStartTimeMillis()).thenReturn(1L);
        when(mockedConfig.getOperationTimeout()).thenReturn(0L);
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        final long expectedDelay = 0;
        TestReflection.setField(transport, "taskScheduler", mockedTaskScheduler);
        when(mockedIothubServiceException.isRetryable()).thenReturn(true);
        when(mockedConfig.getRetryPolicy()).thenReturn(mockedRetryPolicy);
        when(mockedRetryPolicy.getRetryDecision(anyInt(), eq(mockedTransportException))).thenReturn(mockedRetryDecision);
        when(mockedRetryDecision.shouldRetry()).thenReturn(true);
        when(mockedIothubServiceException.getStatusCode()).thenReturn(mockedStatus);

        //act
        TestReflection.invoke(transport, "handleMessageException", mockedPacket, mockedIothubServiceException);

        //assert
        Queue<IotHubTransportPacket> callbackQueue = TestReflection.getField(transport, "callbackPacketsQueue");
        assertEquals(1, callbackQueue.size());
        assertEquals(mockedPacket, callbackQueue.poll());
        verify(mockedPacket, times(1)).setStatus(mockedStatus);
        verify(mockedTaskScheduler, times(0)).schedule(nullable(IotHubTransport.MessageRetryRunnable.class), eq(expectedDelay), eq(TimeUnit.MILLISECONDS));
        verifyNoInteractions(mockedTaskScheduler, mockedRetryPolicy);
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_064: [If the provided transportException is not retryable, the packet has expired,
    // or if the retry policy says to not retry, this function shall add the provided packet to the callback queue.]
    @Test
    public void handleMessageExceptionDoesNotRetryIfExceptionIsNotRetryable()
    {
        //arrange
        when(mockedPacket.getStartTimeMillis()).thenReturn(System.currentTimeMillis());
        when(mockedConfig.getOperationTimeout()).thenReturn(Long.MAX_VALUE);
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        final long expectedDelay = 0;
        TestReflection.setField(transport, "taskScheduler", mockedTaskScheduler);
        when(mockedIothubServiceException.isRetryable()).thenReturn(false);
        when(mockedConfig.getRetryPolicy()).thenReturn(mockedRetryPolicy);
        when(mockedRetryPolicy.getRetryDecision(anyInt(), eq(mockedTransportException))).thenReturn(mockedRetryDecision);
        when(mockedRetryDecision.shouldRetry()).thenReturn(true);
        when(mockedIothubServiceException.getStatusCode()).thenReturn(mockedStatus);

        //act
        TestReflection.invoke(transport, "handleMessageException", mockedPacket, mockedIothubServiceException);

        //assert
        Queue<IotHubTransportPacket> callbackQueue = TestReflection.getField(transport, "callbackPacketsQueue");
        assertEquals(1, callbackQueue.size());
        assertEquals(mockedPacket, callbackQueue.poll());
        verify(mockedPacket, times(1)).setStatus(mockedStatus);
        verify(mockedTaskScheduler, times(0)).schedule(nullable(IotHubTransport.MessageRetryRunnable.class), eq(expectedDelay), eq(TimeUnit.MILLISECONDS));
        verifyNoInteractions(mockedTaskScheduler, mockedRetryPolicy);
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_064: [If the provided transportException is not retryable, the packet has expired,
    // or if the retry policy says to not retry, this function shall add the provided packet to the callback queue.]
    @Test
    public void handleMessageExceptionDoesNotRetryIfRetryPolicySaysToNotRetry()
    {
        //arrange
        final String deviceId = "someDeviceId";
        when(mockedPacket.getStartTimeMillis()).thenReturn(System.currentTimeMillis());
        when(mockedConfig.getOperationTimeout()).thenReturn(Long.MAX_VALUE);
        when(mockedConfig.getDeviceId()).thenReturn(deviceId);
        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        final long expectedDelay = 0;
        TestReflection.setField(transport, "taskScheduler", mockedTaskScheduler);
        when(mockedIothubServiceException.isRetryable()).thenReturn(true);
        when(mockedConfig.getRetryPolicy()).thenReturn(mockedRetryPolicy);
        when(mockedRetryPolicy.getRetryDecision(anyInt(), eq(mockedIothubServiceException))).thenReturn(mockedRetryDecision);
        when(mockedRetryDecision.shouldRetry()).thenReturn(false);
        when(mockedIothubServiceException.getStatusCode()).thenReturn(mockedStatus);
        when(mockedPacket.getDeviceId()).thenReturn(deviceId);

        //act
        TestReflection.invoke(transport, "handleMessageException", mockedPacket, mockedIothubServiceException);

        //assert
        Queue<IotHubTransportPacket> callbackQueue = TestReflection.getField(transport, "callbackPacketsQueue");
        assertEquals(1, callbackQueue.size());
        assertEquals(mockedPacket, callbackQueue.poll());
        verify(mockedPacket, times(1)).setStatus(mockedStatus);
        verify(mockedTaskScheduler, times(0)).schedule(nullable(IotHubTransport.MessageRetryRunnable.class), eq(expectedDelay), eq(TimeUnit.MILLISECONDS));
        verify(mockedRetryPolicy).getRetryDecision(anyInt(), same(mockedIothubServiceException));
        verifyNoInteractions(mockedTaskScheduler);
    }

    //Tests_SRS_IOTHUBTRANSPORT_28_008:[This function shall set the packet status to MESSAGE_EXPIRED if packet has expired.]
    //Tests_SRS_IOTHUBTRANSPORT_28_009:[This function shall add the expired packet to the Callback Queue.]
    @Test
    public void isMessageValidWithMessageExpired()
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        when(mockedPacket.getMessage()).thenReturn(mockedMessage);
        when(mockedMessage.isExpired()).thenReturn(true);

        //act
        boolean ret = TestReflection.invoke(transport, "isMessageValid", new Class[] {IotHubTransportPacket.class}, mockedPacket);

        //assert
        assertFalse(ret);
        verify(mockedPacket, times(1)).setStatus(IotHubStatusCode.MESSAGE_EXPIRED);
        Queue<IotHubTransportPacket> callbacks = TestReflection.getField(transport, "callbackPacketsQueue");
        assertEquals(1, callbacks.size());
        assertSame(mockedPacket, callbacks.peek());
    }

    //Tests_SRS_IOTHUBTRANSPORT_28_008:[This function shall set the packet status to MESSAGE_EXPIRED if packet has expired.]
    //Tests_SRS_IOTHUBTRANSPORT_28_009:[This function shall add the expired packet to the Callback Queue.]
    //Tests_SRS_IOTHUBTRANSPORT_28_010:[This function shall set the packet status to UNAUTHORIZED if sas token has expired.]
    //Tests_SRS_IOTHUBTRANSPORT_28_011:[This function shall add the packet which sas token has expired to the Callback Queue.]
    @Test
    public void isMessageValidWithMessageNotExpiredAndValidSasToken()
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");

        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        when(mockedPacket.getMessage()).thenReturn(mockedMessage);
        when(mockedMessage.isExpired()).thenReturn(false);

        //act
        boolean ret = TestReflection.invoke(transport, "isMessageValid", new Class[] {IotHubTransportPacket.class}, mockedPacket);

        //assert
        assertTrue(ret);
        verify(mockedPacket, times(0)).setStatus(IotHubStatusCode.MESSAGE_EXPIRED);
        assertFalse(transport.hasCallbacksToExecute());
    }

    //Tests_SRS_IOTHUBTRANSPORT_28_006:[This function shall invoke all callbacks listening for the state change if the connection status has changed.]
    //Tests_SRS_IOTHUBTRANSPORT_28_007: [This function shall reset currentReconnectionAttempt and reconnectionAttemptStartTimeMillis if connection status is changed to CONNECTED.]
    @Test
    public void updateStatusConnectionStatusChangedToConnected()
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");

        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        TestReflection.setField(transport, "connectionStatus", IotHubConnectionStatus.DISCONNECTED_RETRYING);
        IotHubConnectionStatusChangeCallback userCallback = mock(IotHubConnectionStatusChangeCallback.class);
        transport.setConnectionStatusChangeCallback(userCallback, null, "someDeviceId");

        //act
        TestReflection.invoke(transport, "updateStatus",
                new Class[] {IotHubConnectionStatus.class, IotHubConnectionStatusChangeReason.class, Throwable.class},
                IotHubConnectionStatus.CONNECTED, IotHubConnectionStatusChangeReason.NO_NETWORK, null);

        //assert
        assertEquals(IotHubConnectionStatus.CONNECTED, TestReflection.getField(transport, "connectionStatus"));
        verifyStatusChange(CONNECTED, NO_NETWORK, null);
        verify(userCallback).onStatusChanged(argThat(context ->
                context.getNewStatus() == CONNECTED && context.getNewStatusReason() == NO_NETWORK));
    }

    //Tests_SRS_IOTHUBTRANSPORT_28_005:[This function shall updated the saved connection status if the connection status has changed.]
    //Tests_SRS_IOTHUBTRANSPORT_28_006:[This function shall invoke all callbacks listening for the state change if the connection status has changed.]
    //Tests_SRS_IOTHUBTRANSPORT_28_007: [This function shall reset currentReconnectionAttempt and reconnectionAttemptStartTimeMillis if connection status is changed to CONNECTED.]
    @Test
    public void updateStatusConnectionStatusNotChanged()
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        TestReflection.setField(transport, "connectionStatus", IotHubConnectionStatus.CONNECTED);


        //act
        TestReflection.invoke(transport, "updateStatus",
                new Class[] {IotHubConnectionStatus.class, IotHubConnectionStatusChangeReason.class, Throwable.class},
                IotHubConnectionStatus.CONNECTED, null, null);

        //assert
        assertEquals(IotHubConnectionStatus.CONNECTED, TestReflection.getField(transport, "connectionStatus"));
        verifyNoInteractions(mockedIotHubConnectionStatusChangeCallback);
    }

    //Tests_SRS_IOTHUBTRANSPORT_28_005:[This function shall updated the saved connection status if the connection status has changed.]
    //Tests_SRS_IOTHUBTRANSPORT_28_006:[This function shall invoke all callbacks listening for the state change if the connection status has changed.]
    //Tests_SRS_IOTHUBTRANSPORT_28_007: [This function shall reset currentReconnectionAttempt and reconnectionAttemptStartTimeMillis if connection status is changed to CONNECTED.]
    @Test
    public void updateStatusConnectionStatusChangedToDisconnected()
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        TestReflection.setField(transport, "connectionStatus", IotHubConnectionStatus.DISCONNECTED_RETRYING);
        Map<String, MultiplexedDeviceState> states = TestReflection.getField(transport, "multiplexedDeviceConnectionStates");
        states.get("someDeviceId").setConnectionStatus(DISCONNECTED_RETRYING);
        IotHubConnectionStatusChangeCallback userCallback = mock(IotHubConnectionStatusChangeCallback.class);
        transport.setConnectionStatusChangeCallback(userCallback, null, "someDeviceId");

        //act
        TestReflection.invoke(transport, "updateStatus",
                new Class[] {IotHubConnectionStatus.class, IotHubConnectionStatusChangeReason.class, Throwable.class},
                IotHubConnectionStatus.DISCONNECTED, IotHubConnectionStatusChangeReason.NO_NETWORK, null);

        //assert
        assertEquals(IotHubConnectionStatus.DISCONNECTED, TestReflection.getField(transport, "connectionStatus"));
        verifyStatusChange(DISCONNECTED, NO_NETWORK, null);
        verify(userCallback).onStatusChanged(argThat(context ->
                context.getNewStatus() == DISCONNECTED && context.getNewStatusReason() == NO_NETWORK));
    }

    //Tests_SRS_IOTHUBTRANSPORT_28_004:[This function shall notify the connection status change callback if the callback is not null]
    @Test
    public void invokeConnectionStatusChangeCallbackWithCallback()
    {
        //arrange
        final String deviceId = "someDeviceId";
        when(mockedConfig.getDeviceId()).thenReturn(deviceId);
        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        transport.setConnectionStatusChangeCallback(mockedIotHubConnectionStatusChangeCallback, null, deviceId);

        //act
        TestReflection.invoke(transport, "invokeConnectionStatusChangeCallback",
                new Class[] {IotHubConnectionStatus.class, IotHubConnectionStatusChangeReason.class, Throwable.class},
                IotHubConnectionStatus.CONNECTED, IotHubConnectionStatusChangeReason.CONNECTION_OK, new IOException());

        //assert
        verify(mockedIotHubConnectionStatusChangeCallback, times(1)).onStatusChanged(nullable(ConnectionStatusChangeContext.class));
    }

    //Tests_SRS_IOTHUBTRANSPORT_28_004:[This function shall notify the connection status change callback if the callback is not null]
    @Test
    public void invokeConnectionStatusChangeCallbackWithNullCallback()
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        final String deviceId = "someDevice";
        transport.setConnectionStatusChangeCallback(null, null, deviceId);

        //act
        TestReflection.invoke(transport, "invokeConnectionStatusChangeCallback",
                new Class[] {IotHubConnectionStatus.class, IotHubConnectionStatusChangeReason.class, Throwable.class},
                DISCONNECTED_RETRYING, NO_NETWORK, new IOException());

        //assert

        verify(mockedIotHubConnectionStatusChangeCallback, times(0)).onStatusChanged(nullable(ConnectionStatusChangeContext.class));
    }

    //Tests_SRS_IOTHUBTRANSPORT_28_003: [This function shall indicate if the device's sas token is expired.]
    @Test
    public void isSasTokenExpiredAuthenticationTypeIsSasTokenAndExpired()
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        when(mockedConfig.getAuthenticationType()).thenReturn(ClientConfiguration.AuthType.SAS_TOKEN);
        when(mockedConfig.getSasTokenAuthentication().isSasTokenExpired()).thenReturn(true);

        //act
        boolean ret = TestReflection.invoke(transport, "isSasTokenExpired");

        //assert
        assertTrue(ret);
    }

    //Tests_SRS_IOTHUBTRANSPORT_28_003: [This function shall indicate if the device's sas token is expired.]
    @Test
    public void isSasTokenExpiredAuthenticationTypeIsSasTokenAndNotExpired()
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        when(mockedConfig.getAuthenticationType()).thenReturn(ClientConfiguration.AuthType.SAS_TOKEN);
        when(mockedConfig.getSasTokenAuthentication().isAuthenticationProviderRenewalNecessary()).thenReturn(false);

        //act
        boolean ret = TestReflection.invoke(transport, "isSasTokenExpired");

        //assert
        assertFalse(ret);
    }

    //Tests_SRS_IOTHUBTRANSPORT_28_003: [This function shall indicate if the device's sas token is expired.]
    @Test
    public void isSasTokenExpiredAuthenticationTypeNotSasToken()
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        when(mockedConfig.getAuthenticationType()).thenReturn(ClientConfiguration.AuthType.X509_CERTIFICATE);
        when(mockedConfig.getSasTokenAuthentication().isAuthenticationProviderRenewalNecessary()).thenReturn(true);

        //act
        boolean ret = TestReflection.invoke(transport, "isSasTokenExpired");

        //assert
        assertFalse(ret);
    }

    //Tests_SRS_IOTHUBTRANSPORT_28_002: [This function shall add the packet to the callback queue if it has a callback.]
    @Test
    public void addToCallbackQueuePacketHasCallback()
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        when(mockedPacket.getCallback()).thenReturn(mockedEventCallback);

        //act
        TestReflection.invoke(transport, "addToCallbackQueue", mockedPacket);

        //assert
        Queue<IotHubTransportPacket> callbackPacketsQueue = TestReflection.getField(transport, "callbackPacketsQueue");
        assertEquals(1, callbackPacketsQueue.size());
        assertTrue(callbackPacketsQueue.contains(mockedPacket));
    }

    //Tests_SRS_IOTHUBTRANSPORT_28_002: [This function shall add the packet to the callback queue if it has a callback.]
    @Test
    public void addToCallbackQueuePacketNoCallback()
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        when(mockedPacket.getCallback()).thenReturn(null);

        //act
        TestReflection.invoke(transport, "addToCallbackQueue", mockedPacket);

        //assert
        Queue<IotHubTransportPacket> callbackPacketsQueue = TestReflection.getField(transport, "callbackPacketsQueue");
        assertEquals(0, callbackPacketsQueue.size());
    }

    //Tests_SRS_IOTHUBTRANSPORT_28_001: [This function shall set the MqttUnauthorizedException as retryable if the sas token has not expired.]
    @Test
    public void checkForUnauthorizedExceptionInMqttUnauthroizedException()
    {
        //arrange
        final MqttUnauthorizedException testException = new MqttUnauthorizedException();

        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");

        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);

        //act
        TestReflection.invoke(transport, "checkForUnauthorizedException", testException);

        //assert
        assertTrue(testException.isRetryable());
    }

    //Tests_SRS_IOTHUBTRANSPORT_28_001: [This function shall set the MqttUnauthorizedException, UnauthorizedException or
    //AmqpUnauthorizedAccessException as retryable if the sas token has not expired.]
    @Test
    public void checkForUnauthorizedExceptionInUnauthorizedException()
    {
        //arrange

        final UnauthorizedException testException = new UnauthorizedException();

        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");

        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);

        //act
        TestReflection.invoke(transport, "checkForUnauthorizedException", testException);

        //assert
        assertTrue(testException.isRetryable());
    }

    //Tests_SRS_IOTHUBTRANSPORT_28_001: [This function shall set the MqttUnauthorizedException, UnauthorizedException or
    //AmqpUnauthorizedAccessException as retryable if the sas token has not expired.]
    @Test
    public void checkForUnauthorizedExceptionInAmqpUnauthorizedAccessException()
    {
        //arrange

        final AmqpUnauthorizedAccessException testException = new AmqpUnauthorizedAccessException();

        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");

        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);

        //act
        TestReflection.invoke(transport, "checkForUnauthorizedException", testException);

        //assert
        assertTrue(testException.isRetryable());
    }

    //Tests_SRS_IOTHUBTRANSPORT_28_001: [This function shall set the MqttUnauthorizedException, UnauthorizedException or
    //AmqpUnauthorizedAccessException as retryable if the sas token has not expired.]
    @Test
    public void checkForUnauthorizedExceptionWithExpiredSASToken()
    {
        //arrange
        when(mockedConfig.getAuthenticationType()).thenReturn(ClientConfiguration.AuthType.SAS_TOKEN);
        when(mockedConfig.getSasTokenAuthentication().isAuthenticationProviderRenewalNecessary()).thenReturn(true);
        final UnauthorizedException testException = new UnauthorizedException();

        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");

        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);

        //act
        TestReflection.invoke(transport, "checkForUnauthorizedException", testException);

        //assert
        assertFalse(testException.isRetryable());
    }

    //Tests_SRS_IOTHUBTRANSPORT_28_001: [This function shall set the MqttUnauthorizedException, UnauthorizedException or
    //AmqpUnauthorizedAccessException as retryable if the sas token has not expired.]
    @Test
    public void checkForUnauthorizedExceptionWithOtherTransportException()
    {
        //arrange
        final TransportException testException = new TransportException();
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);

        //act
        TestReflection.invoke(transport, "checkForUnauthorizedException", testException);

        //assert
        assertFalse(testException.isRetryable());
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_072: [This function shall check if the provided message should expect an ACK or not.]
    //Tests_SRS_IOTHUBTRANSPORT_34_073: [This function shall send the provided message over the saved connection
    // and save the response code.]
    @Test
    public void sendPacketHappyPathWithAck() throws TransportException
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        Map<String, IotHubTransportPacket> inProgressMessages = new HashMap<>();
        TestReflection.setField(transport, "inProgressPackets", inProgressMessages);
        TestReflection.setField(transport, "iotHubTransportConnection", mockedHttpsIotHubConnection);
        when(mockedPacket.getMessage()).thenReturn(mockedTransportMessage);
        when(mockedTransportMessage.isMessageAckNeeded(nullable(IotHubClientProtocol.class))).thenReturn(true);
        when(mockedHttpsIotHubConnection.sendMessage(nullable(Message.class))).thenReturn(IotHubStatusCode.OK);

        //act
        TestReflection.invoke(transport, "sendPacket", mockedPacket);

        //assert
        assertEquals(1, inProgressMessages.size());
    }


    //Tests_SRS_IOTHUBTRANSPORT_34_074: [If the response from sending is not OK or OK, this function
    // shall invoke handleMessageException with that message.]
    @Test
    public void sendPacketReceivesStatusThatIsNotOkOrOkEmpty() throws TransportException
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        Map<String, IotHubTransportPacket> inProgressMessages = new HashMap<>();
        TestReflection.setField(transport, "inProgressPackets", inProgressMessages);
        TestReflection.setField(transport, "iotHubTransportConnection", mockedHttpsIotHubConnection);
        when(mockedPacket.getMessage()).thenReturn(mockedTransportMessage);
        when(mockedTransportMessage.isMessageAckNeeded(nullable(IotHubClientProtocol.class))).thenReturn(true);
        when(mockedHttpsIotHubConnection.sendMessage(nullable(Message.class))).thenReturn(IotHubStatusCode.NOT_FOUND);

        //act
        TestReflection.invoke(transport, "sendPacket", mockedPacket);

        //assert
        assertEquals(0, inProgressMessages.size());
        verify(mockedPacket).incrementRetryAttempt();
        verify(mockedPacket).setStatus(IotHubStatusCode.NOT_FOUND);
        assertTrue(transport.hasCallbacksToExecute());
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_075: [If the response from sending is OK or OK and no ack is expected,
    // this function shall put that set that status in the sent packet and add that packet to the callbacks queue.]
    @Test
    public void sendPacketHappyPathWithoutAck() throws TransportException
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        Map<String, IotHubTransportPacket> inProgressMessages = new HashMap<>();
        Queue<IotHubTransportPacket> callbackPacketsQueue = new ConcurrentLinkedQueue<>();
        TestReflection.setField(transport, "callbackPacketsQueue", callbackPacketsQueue);
        TestReflection.setField(transport, "inProgressPackets", inProgressMessages);
        TestReflection.setField(transport, "iotHubTransportConnection", mockedHttpsIotHubConnection);
        when(mockedPacket.getMessage()).thenReturn(mockedTransportMessage);
        when(mockedTransportMessage.isMessageAckNeeded(nullable(IotHubClientProtocol.class))).thenReturn(false);
        when(mockedHttpsIotHubConnection.sendMessage(nullable(Message.class))).thenReturn(IotHubStatusCode.OK);

        //act
        TestReflection.invoke(transport, "sendPacket", mockedPacket);

        //assert
        assertEquals(0, inProgressMessages.size());
        assertEquals(1, callbackPacketsQueue.size());
        verify(mockedPacket, times(1)).setStatus(IotHubStatusCode.OK);
    }


    //Tests_SRS_IOTHUBTRANSPORT_34_076: [If an exception is encountered while sending the message, this function
    // shall invoke handleMessageException with that packet.]
    @Test
    public void sendPacketFailsToSend() throws TransportException
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");

        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        Map<String, IotHubTransportPacket> inProgressMessages = new HashMap<>();
        Queue<IotHubTransportPacket> callbackPacketsQueue = new ConcurrentLinkedQueue<>();
        TestReflection.setField(transport, "callbackPacketsQueue", callbackPacketsQueue);
        TestReflection.setField(transport, "inProgressPackets", inProgressMessages);
        TestReflection.setField(transport, "iotHubTransportConnection", mockedHttpsIotHubConnection);
        when(mockedPacket.getMessage()).thenReturn(mockedTransportMessage);
        when(mockedTransportMessage.isMessageAckNeeded(nullable(IotHubClientProtocol.class))).thenReturn(false);
        doAnswer(invocation -> { throw mockedTransportException; }).when(mockedHttpsIotHubConnection).sendMessage(nullable(Message.class));

        //act
        TestReflection.invoke(transport, "sendPacket", mockedPacket);

        //assert
        assertEquals(0, inProgressMessages.size());
        assertEquals(1, callbackPacketsQueue.size());
        assertSame(mockedPacket, callbackPacketsQueue.peek());
        verify(mockedPacket).incrementRetryAttempt();
        verify(mockedPacket).setStatus(IotHubStatusCode.ERROR);
    }

    //Tests_SRS_IOTHUBTRANSPORT_34_076: [If an exception is encountered while sending the message, this function
    // shall invoke handleMessageException with that packet.]
    @Test
    public void sendPacketFailsToSendAndExpectsAck() throws TransportException
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        final IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        Map<String, IotHubTransportPacket> inProgressMessages = new HashMap<>();
        Queue<IotHubTransportPacket> callbackPacketsQueue = new ConcurrentLinkedQueue<>();
        TestReflection.setField(transport, "callbackPacketsQueue", callbackPacketsQueue);
        TestReflection.setField(transport, "inProgressPackets", inProgressMessages);
        TestReflection.setField(transport, "iotHubTransportConnection", mockedHttpsIotHubConnection);
        when(mockedPacket.getMessage()).thenReturn(mockedTransportMessage);
        when(mockedTransportMessage.isMessageAckNeeded(nullable(IotHubClientProtocol.class))).thenReturn(true);
        doAnswer(invocation -> { throw mockedTransportException; }).when(mockedHttpsIotHubConnection).sendMessage(nullable(Message.class));

        //act
        TestReflection.invoke(transport, "sendPacket", mockedPacket);

        //assert
        assertEquals(0, inProgressMessages.size());
        assertEquals(1, callbackPacketsQueue.size());
        assertSame(mockedPacket, callbackPacketsQueue.peek());
        verify(mockedPacket).incrementRetryAttempt();
        verify(mockedPacket).setStatus(IotHubStatusCode.ERROR);
    }

    @Test
    public void sendMessagesChecksForExpiredMessagesInWaitingQueue()
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        Map<String, IotHubTransportPacket> inProgressMessages = new HashMap<>();
        Queue<IotHubTransportPacket> callbackPacketsQueue = new ConcurrentLinkedQueue<>();
        Queue<IotHubTransportPacket> waitingPacketsQueue = new ConcurrentLinkedQueue<>();
        TestReflection.setField(transport, "callbackPacketsQueue", callbackPacketsQueue);
        TestReflection.setField(transport, "inProgressPackets", inProgressMessages);
        TestReflection.setField(transport, "waitingPacketsQueue", waitingPacketsQueue);
        TestReflection.setField(transport, "connectionStatus", CONNECTED);

        waitingPacketsQueue.add(mockedPacket);

        when(mockedPacket.getMessage()).thenReturn(mockedMessage);
        when(mockedMessage.isExpired()).thenReturn(true);

        //act
        transport.sendMessages();

        //assert
        assertTrue(waitingPacketsQueue.isEmpty());
        assertTrue(callbackPacketsQueue.contains(mockedPacket));
        verify(mockedPacket, times(1)).setStatus(IotHubStatusCode.MESSAGE_EXPIRED);
    }

    @Test
    public void sendMessagesChecksForExpiredMessagesInInProgressPackets()
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");

        IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);
        Map<String, IotHubTransportPacket> inProgressMessages = new HashMap<>();
        Queue<IotHubTransportPacket> callbackPacketsQueue = new ConcurrentLinkedQueue<>();
        Queue<IotHubTransportPacket> waitingPacketsQueue = new ConcurrentLinkedQueue<>();
        TestReflection.setField(transport, "callbackPacketsQueue", callbackPacketsQueue);
        TestReflection.setField(transport, "inProgressPackets", inProgressMessages);
        TestReflection.setField(transport, "waitingPacketsQueue", waitingPacketsQueue);
        TestReflection.setField(transport, "connectionStatus", CONNECTED);

        inProgressMessages.put("someMessageId", mockedPacket);

        when(mockedPacket.getMessage()).thenReturn(mockedMessage);
        when(mockedMessage.isExpired()).thenReturn(true);

        //act
        transport.sendMessages();

        //assert
        assertTrue(callbackPacketsQueue.contains(mockedPacket));
        assertTrue(inProgressMessages.isEmpty());
        verify(mockedPacket, times(1)).setStatus(IotHubStatusCode.MESSAGE_EXPIRED);
    }

    @Test
    public void openWithRetryThrowsIfOperationTimesOut() throws IotHubClientException, TransportException
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        when(mockedConfig.getRetryPolicy()).thenReturn(mockedRetryPolicy);
        when(mockedRetryPolicy.getRetryDecision(anyInt(), nullable(TransportException.class))).thenReturn(mockedRetryDecision);
        when(mockedRetryDecision.getDuration()).thenReturn(0L);
        when(mockedRetryDecision.shouldRetry()).thenReturn(true);

        IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);

        ProtocolException failure = new ProtocolException("mock exception");
        TestReflection.setField(transport, "iotHubTransportConnection", mockedIotHubTransportConnection);
        doThrow(failure).when(mockedIotHubTransportConnection).open();
        when(mockedConfig.getOperationTimeout()).thenReturn(-1L);

        //act
        try
        {
            transport.open(true);
            fail("open call should have thrown an exception");
        }
        catch (TransportException transportException)
        {
            assertFalse(transportException instanceof ProtocolException);
            assertSame(failure, transportException.getCause());
            assertTrue(transportException.getMessage().contains("timed out"));
            verify(mockedIotHubTransportConnection).open();
        }
    }

    @Test
    public void openWithRetryThrowsIfRetryExpires() throws IotHubClientException, TransportException
    {
        //arrange
        when(mockedConfig.getDeviceId()).thenReturn("someDeviceId");
        when(mockedConfig.getRetryPolicy()).thenReturn(mockedRetryPolicy);
        when(mockedRetryPolicy.getRetryDecision(anyInt(), nullable(TransportException.class))).thenReturn(mockedRetryDecision);
        when(mockedRetryDecision.getDuration()).thenReturn(0L);
        when(mockedRetryDecision.shouldRetry()).thenReturn(false);

        IotHubTransport transport = new IotHubTransport(mockedConfig, mockedIotHubConnectionStatusChangeCallback, false);

        ProtocolException failure = new ProtocolException("mock exception");
        TestReflection.setField(transport, "iotHubTransportConnection", mockedIotHubTransportConnection);
        doThrow(failure).when(mockedIotHubTransportConnection).open();
        when(mockedConfig.getOperationTimeout()).thenReturn(Long.MAX_VALUE);

        //act
        try
        {
            transport.open(true);
            fail("open call should have thrown an exception");
        }
        catch (TransportException transportException)
        {
            assertFalse(transportException instanceof ProtocolException);
            assertSame(failure, transportException.getCause());
            assertTrue(transportException.getMessage().contains("Retry expired"));
            verify(mockedIotHubTransportConnection).open();
        }
    }
}
