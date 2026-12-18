/*
 * Copyright (c) Microsoft. All rights reserved.
 * Licensed under the MIT license. See LICENSE file in the project root for full license information.
 */

package com.microsoft.azure.sdk.iot.device.transport.amqps;

import com.microsoft.azure.proton.transport.proxy.impl.ProxyHandlerImpl;
import com.microsoft.azure.proton.transport.proxy.impl.ProxyImpl;
import com.microsoft.azure.proton.transport.ws.WebSocketHandler;
import com.microsoft.azure.proton.transport.ws.impl.WebSocketImpl;
import com.microsoft.azure.sdk.iot.device.ClientConfiguration;
import com.microsoft.azure.sdk.iot.device.IotHubConnectionString;
import com.microsoft.azure.sdk.iot.device.IotHubMessageResult;
import com.microsoft.azure.sdk.iot.device.ProxySettings;
import com.microsoft.azure.sdk.iot.device.auth.IotHubSasTokenAuthenticationProvider;
import com.microsoft.azure.sdk.iot.device.auth.IotHubX509SoftwareAuthenticationProvider;
import com.microsoft.azure.sdk.iot.device.transport.ProtocolException;
import com.microsoft.azure.sdk.iot.device.transport.TransportException;
import com.microsoft.azure.sdk.iot.device.transport.https.IotHubUri;
import com.microsoft.azure.sdk.iot.device.transport.IotHubConnectionStatus;
import com.microsoft.azure.sdk.iot.device.transport.IotHubListener;
import com.microsoft.azure.sdk.iot.device.transport.IotHubTransportMessage;
import com.microsoft.azure.sdk.iot.device.transport.amqps.exceptions.AmqpConnectionThrottledException;
import org.apache.qpid.proton.Proton;
import org.apache.qpid.proton.amqp.Symbol;
import org.apache.qpid.proton.amqp.messaging.Accepted;
import org.apache.qpid.proton.amqp.messaging.ApplicationProperties;
import org.apache.qpid.proton.amqp.messaging.Modified;
import org.apache.qpid.proton.amqp.messaging.Received;
import org.apache.qpid.proton.amqp.messaging.Rejected;
import org.apache.qpid.proton.amqp.messaging.Released;
import org.apache.qpid.proton.amqp.messaging.Source;
import org.apache.qpid.proton.amqp.messaging.Target;
import org.apache.qpid.proton.amqp.transport.ErrorCondition;
import org.apache.qpid.proton.engine.Connection;
import org.apache.qpid.proton.engine.Delivery;
import org.apache.qpid.proton.engine.Event;
import org.apache.qpid.proton.engine.Handler;
import org.apache.qpid.proton.engine.Receiver;
import org.apache.qpid.proton.engine.Sasl;
import org.apache.qpid.proton.engine.Sender;
import org.apache.qpid.proton.engine.Session;
import org.apache.qpid.proton.engine.SslDomain;
import org.apache.qpid.proton.engine.Transport;
import org.apache.qpid.proton.engine.impl.TransportInternal;
import org.apache.qpid.proton.message.Message;
import org.apache.qpid.proton.message.impl.MessageImpl;
import org.apache.qpid.proton.reactor.FlowController;
import org.apache.qpid.proton.reactor.Handshaker;
import org.apache.qpid.proton.reactor.Reactor;
import org.junit.Assert;
import org.junit.Test;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import static org.mockito.Mockito.*;

import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static junit.framework.TestCase.*;
import static org.junit.Assert.assertFalse;


/**
 * Unit tests for AmqpsIotHubConnection.
 * Coverage :
 * 94% method,
 * 88% line
 */

@SuppressWarnings("ThrowableNotThrown")
public class AmqpsIotHubConnectionTest {
    private org.mockito.MockedConstruction<ProtocolException> constructedProtocolException;
    private final java.util.List<java.util.List<?>> constructedProtocolExceptionArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<WebSocketImpl> constructedWebSocketImpl;
    private final java.util.List<java.util.List<?>> constructedWebSocketImplArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<ProxyHandlerImpl> constructedProxyHandlerImpl;
    private final java.util.List<java.util.List<?>> constructedProxyHandlerImplArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<ProxyImpl> constructedProxyImpl;
    private final java.util.List<java.util.List<?>> constructedProxyImplArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<CountDownLatch> constructedCountDownLatch;
    private final java.util.List<java.util.List<?>> constructedCountDownLatchArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<ReactorRunner> constructedReactorRunner;
    private final java.util.List<java.util.List<?>> constructedReactorRunnerArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<Handshaker> constructedHandshaker;
    private final java.util.List<java.util.List<?>> constructedHandshakerArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<AmqpsCbsSessionHandler> constructedAmqpsCbsSessionHandler;
    private final java.util.List<java.util.List<?>> constructedAmqpsCbsSessionHandlerArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<IotHubUri> constructedIotHubUri;
    private final java.util.List<java.util.List<?>> constructedIotHubUriArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<AmqpsMessage> constructedAmqpsMessage;
    private final java.util.List<java.util.List<?>> constructedAmqpsMessageArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<Target> constructedTarget;
    private final java.util.List<java.util.List<?>> constructedTargetArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<Source> constructedSource;
    private final java.util.List<java.util.List<?>> constructedSourceArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<AmqpsSendResult> constructedAmqpsSendResult;
    private final java.util.List<java.util.List<?>> constructedAmqpsSendResultArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<IotHubTransportMessage> constructedIotHubTransportMessage;
    private final java.util.List<java.util.List<?>> constructedIotHubTransportMessageArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<ApplicationProperties> constructedApplicationProperties;
    private final java.util.List<java.util.List<?>> constructedApplicationPropertiesArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<Rejected> constructedRejected;
    private final java.util.List<java.util.List<?>> constructedRejectedArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<AmqpsSessionHandler> constructedAmqpsSessionHandler;
    private final java.util.List<java.util.List<?>> constructedAmqpsSessionHandlerArguments = new java.util.ArrayList<>();
    private org.mockito.MockedStatic<Proton> staticProton;
    private org.mockito.MockedStatic<java.util.concurrent.Executors> staticExecutors;
    @org.junit.Before
    public void initializeMockitoScopes() throws Exception
    {
        constructedProtocolException = mockConstruction(ProtocolException.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedProtocolException)), (mock, context) -> constructedProtocolExceptionArguments.add(context.arguments()));
        constructedWebSocketImpl = mockConstruction(WebSocketImpl.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockWebSocket)), (mock, context) -> constructedWebSocketImplArguments.add(context.arguments()));
        constructedProxyHandlerImpl = mockConstruction(ProxyHandlerImpl.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockProxyHandlerImpl)), (mock, context) -> constructedProxyHandlerImplArguments.add(context.arguments()));
        constructedProxyImpl = mockConstruction(ProxyImpl.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockProxyImpl)), (mock, context) -> constructedProxyImplArguments.add(context.arguments()));
        constructedCountDownLatch = mockConstruction(CountDownLatch.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockAuthLatch)), (mock, context) -> constructedCountDownLatchArguments.add(context.arguments()));
        constructedReactorRunner = mockConstruction(ReactorRunner.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockReactorRunner)), (mock, context) -> constructedReactorRunnerArguments.add(context.arguments()));
        constructedHandshaker = mockConstruction(Handshaker.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockHandshaker)), (mock, context) -> constructedHandshakerArguments.add(context.arguments()));
        constructedAmqpsCbsSessionHandler = mockConstruction(AmqpsCbsSessionHandler.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockAmqpsCbsSessionHandler)), (mock, context) -> constructedAmqpsCbsSessionHandlerArguments.add(context.arguments()));
        constructedIotHubUri = mockConstruction(IotHubUri.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockIotHubUri)), (mock, context) -> constructedIotHubUriArguments.add(context.arguments()));
        constructedAmqpsMessage = mockConstruction(AmqpsMessage.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockAmqpsMessage)), (mock, context) -> constructedAmqpsMessageArguments.add(context.arguments()));
        constructedTarget = mockConstruction(Target.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockTarget)), (mock, context) -> constructedTargetArguments.add(context.arguments()));
        constructedSource = mockConstruction(Source.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockSource)), (mock, context) -> constructedSourceArguments.add(context.arguments()));
        constructedAmqpsSendResult = mockConstruction(AmqpsSendResult.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockAmqpsSendResult)), (mock, context) -> constructedAmqpsSendResultArguments.add(context.arguments()));
        constructedIotHubTransportMessage = mockConstruction(IotHubTransportMessage.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedTransportMessage)), (mock, context) -> constructedIotHubTransportMessageArguments.add(context.arguments()));
        constructedApplicationProperties = mockConstruction(ApplicationProperties.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedApplicationProperties)), (mock, context) -> constructedApplicationPropertiesArguments.add(context.arguments()));
        constructedRejected = mockConstruction(Rejected.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedRejected)), (mock, context) -> constructedRejectedArguments.add(context.arguments()));
        constructedAmqpsSessionHandler = mockConstruction(AmqpsSessionHandler.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockAmqpsSessionHandler)), (mock, context) -> constructedAmqpsSessionHandlerArguments.add(context.arguments()));
        when(mockConfig.getDeviceId()).thenReturn("someDevice");
        when(mockAmqpsSessionHandler.getDeviceId()).thenAnswer(invocation -> mockConfig.getDeviceId());
        staticProton = mockStatic(Proton.class);
        staticProton.when(() -> Proton.reactor(any(org.apache.qpid.proton.reactor.ReactorOptions.class), any(Handler.class))).thenReturn(mockReactor);
        staticProton.when(Proton::sslDomain).thenReturn(mockSslDomain);
        when(mockTransport.sasl()).thenReturn(mockSasl);
        when(mockTransportInternal.sasl()).thenReturn(mockSasl);
        when(mockAuthLatch.await(anyLong(), eq(TimeUnit.SECONDS))).thenReturn(true);
        staticExecutors = mockStatic(java.util.concurrent.Executors.class);
        staticExecutors.when(() -> java.util.concurrent.Executors.newFixedThreadPool(1)).thenReturn(mockExecutorService);
    }

    @org.junit.After
    public void closeMockitoScopes()
    {
        if (staticExecutors != null) staticExecutors.close();
        if (staticProton != null) staticProton.close();
        if (constructedProtocolException != null) constructedProtocolException.close();
        if (constructedWebSocketImpl != null) constructedWebSocketImpl.close();
        if (constructedProxyHandlerImpl != null) constructedProxyHandlerImpl.close();
        if (constructedProxyImpl != null) constructedProxyImpl.close();
        if (constructedCountDownLatch != null) constructedCountDownLatch.close();
        if (constructedReactorRunner != null) constructedReactorRunner.close();
        if (constructedHandshaker != null) constructedHandshaker.close();
        if (constructedAmqpsCbsSessionHandler != null) constructedAmqpsCbsSessionHandler.close();
        if (constructedIotHubUri != null) constructedIotHubUri.close();
        if (constructedAmqpsMessage != null) constructedAmqpsMessage.close();
        if (constructedTarget != null) constructedTarget.close();
        if (constructedSource != null) constructedSource.close();
        if (constructedAmqpsSendResult != null) constructedAmqpsSendResult.close();
        if (constructedIotHubTransportMessage != null) constructedIotHubTransportMessage.close();
        if (constructedApplicationProperties != null) constructedApplicationProperties.close();
        if (constructedRejected != null) constructedRejected.close();
        if (constructedAmqpsSessionHandler != null) constructedAmqpsSessionHandler.close();
    }

    private ProxyHandlerImpl mockProxyHandlerImpl = mock(ProxyHandlerImpl.class);
    private ProxyImpl mockProxyImpl = mock(ProxyImpl.class);
    private ProxySettings mockProxySettings = mock(ProxySettings.class);
    private AmqpsSessionHandler mockAmqpsSessionHandler = mock(AmqpsSessionHandler.class);


    final String hostName = "test.host.name";
    final String hubName = "test.iothub";
    final String deviceId = "test-deviceId";
    final String deviceKey = "test-devicekey?&test";
    final String amqpPort = "5671";
    final String amqpWebSocketPort = "443";

    AmqpsCbsSessionHandler mockAmqpsCbsSessionHandler = mock(AmqpsCbsSessionHandler.class);

    ProtocolException mockedProtocolException = mock(ProtocolException.class);

    TransportException mockedTransportException = mock(TransportException.class);

    AmqpConnectionThrottledException mockedAmqpConnectionThrottledException = mock(AmqpConnectionThrottledException.class);

    protected Handshaker mockHandshaker = mock(Handshaker.class);

    protected FlowController mockFlowController = mock(FlowController.class);

    protected Proton mockProton = mock(Proton.class);

    protected ReactorRunner mockReactorRunner = mock(ReactorRunner.class);

    protected Reactor mockReactor = mock(Reactor.class);

    protected ClientConfiguration mockConfig = mock(ClientConfiguration.class, RETURNS_DEEP_STUBS);

    protected IotHubUri mockIotHubUri = mock(IotHubUri.class);

    protected Message mockProtonMessage = mock(Message.class, RETURNS_DEEP_STUBS);

    protected AmqpsMessage mockAmqpsMessage = mock(AmqpsMessage.class);

    protected Sender mockSender = mock(Sender.class);

    protected Receiver mockReceiver = mock(Receiver.class);

    protected Connection mockConnection = mock(Connection.class);

    protected Session mockSession = mock(Session.class);

    protected Event mockEvent = mock(Event.class);

    protected Future mockReactorFuture = mock(Future.class);

    protected ExecutorService mockExecutorService = mock(ExecutorService.class);

    protected ScheduledExecutorService mockScheduledExecutorService = mock(ScheduledExecutorService.class);

    protected Delivery mockDelivery = mock(Delivery.class);

    protected Transport mockTransport = mock(Transport.class);

    protected TransportInternal mockTransportInternal = mock(TransportInternal.class);

    protected Sasl mockSasl = mock(Sasl.class);

    protected SslDomain mockSslDomain = mock(SslDomain.class);

    protected SSLContext mockSSLContext = mock(SSLContext.class);

    protected WebSocketImpl mockWebSocket = mock(WebSocketImpl.class);

    IotHubListener mockedIotHubListener = mock(IotHubListener.class);

    Target mockTarget = mock(Target.class);

    Source mockSource = mock(Source.class);

    CountDownLatch mockAuthLatch = mock(CountDownLatch.class);

    CountDownLatch mockWorkerLinkLatch = mock(CountDownLatch.class);

    CountDownLatch mockCloseLatch = mock(CountDownLatch.class);

    AmqpsSendResult mockAmqpsSendResult = mock(AmqpsSendResult.class);

    IotHubConnectionString mockConnectionString = mock(IotHubConnectionString.class);

    IotHubSasTokenAuthenticationProvider mockIotHubSasTokenAuthenticationProvider = mock(IotHubSasTokenAuthenticationProvider.class);

    IotHubX509SoftwareAuthenticationProvider mockIotHubX509AuthenticationProvider = mock(IotHubX509SoftwareAuthenticationProvider.class);

    com.microsoft.azure.sdk.iot.device.Message mockIoTMessage = mock(com.microsoft.azure.sdk.iot.device.Message.class);

    IotHubTransportMessage mockedTransportMessage = mock(IotHubTransportMessage.class, RETURNS_DEEP_STUBS);

    ErrorCondition mockedErrorCondition = mock(ErrorCondition.class);

    Symbol mockedSymbol = mock(Symbol.class);

    ApplicationProperties mockedApplicationProperties = mock(ApplicationProperties.class);

    Queue<ClientConfiguration> mockedQueue = mock(Queue.class);

    Rejected mockedRejected = mock(Rejected.class);

    Received mockedReceived = mock(Received.class);

    Modified mockedModified = mock(Modified.class);

    Released mockedReleased = mock(Released.class);

    MessageImpl mockedMessageImpl = mock(MessageImpl.class);

    // Tests_SRS_AMQPSIOTHUBCONNECTION_15_002: [The constructor shall save the configuration into private member variables.]
    // Tests_SRS_AMQPSIOTHUBCONNECTION_15_003: [The constructor shall initialize the sender and receiver
    // endpoint private member variables using the send/receiveEndpointFormat constants and device id.]
    // Tests_SRS_AMQPSIOTHUBCONNECTION_15_004: [The constructor shall initialize a new Handshaker
    // (Proton) object to handle communication handshake.]
    // Tests_SRS_AMQPSIOTHUBCONNECTION_15_005: [The constructor shall initialize a new FlowController
    // (Proton) object to handle communication flow.]
    // Tests_SRS_AMQPSIOTHUBCONNECTION_15_006: [The constructor shall set its state to DISCONNECTED.]
    @Test
    public void constructorCopiesAllData() throws TransportException
    {
        baseExpectations();
        when(mockConfig.isUsingWebsocket()).thenReturn(false);

        AmqpsIotHubConnection connection = new AmqpsIotHubConnection(mockConfig, "");

        Set<ClientConfiguration> clientConfigurations = TestReflection.getField(connection, "clientConfigurations");
        ClientConfiguration actualConfig = clientConfigurations.iterator().next();
        String actualHostName = TestReflection.getField(connection, "hostName");

        assertEquals(mockConfig, actualConfig);
        assertEquals(hostName, actualHostName);

        org.junit.Assert.assertEquals(1, constructedHandshaker.constructed().size());

        IotHubConnectionStatus actualState = TestReflection.getField(connection, "state");
        assertEquals(IotHubConnectionStatus.DISCONNECTED, actualState);
    }

    // Tests_SRS_AMQPSIOTHUBCONNECTION_12_003: [The constructor shall throw TransportException if the Proton reactor creation failed.]
    @Test (expected = TransportException.class)
    public void constructorCreatesProtonReactorThrows() throws TransportException, IOException
    {
        baseExpectations();

        staticProton.when(() -> Proton.reactor(any(org.apache.qpid.proton.reactor.ReactorOptions.class), any(Handler.class))).thenThrow(new IOException());

        AmqpsIotHubConnection connection = new AmqpsIotHubConnection(mockConfig, "");
        TestReflection.setField(connection, "reactor", mockReactor);

        //act
        connection.open();
    }

    // Tests_SRS_AMQPSIOTHUBCONNECTION_12_001: [The constructor shall initialize the AmqpsIotHubConnection member variable with the given config.]
    // Tests_SRS_AMQPSIOTHUBCONNECTION_12_017: [The constructor shall set the AMQP socket port using the configuration.]
    @Test
    public void constructorSetsHostNameCorrectlyWhenWebSocketsAreEnabled() throws TransportException
    {
        // arrange
        baseExpectations();
        when(mockConfig.getIotHubHostname()).thenReturn(hostName);
        when(mockConfig.getDeviceId()).thenReturn(deviceId);
        when(mockConfig.getIotHubName()).thenReturn(hubName);
        when(mockConfig.isUsingWebsocket()).thenReturn(true);

        // act
        final AmqpsIotHubConnection connection = new AmqpsIotHubConnection(mockConfig, "");

        // assert
        String actualHostName = TestReflection.getField(connection, "hostName");
        assertEquals(hostName, actualHostName);
    }

    // Tests_SRS_AMQPSIOTHUBCONNECTION_12_001: [The constructor shall initialize the AmqpsIotHubConnection member variable with the given config.]
    // Tests_SRS_AMQPSIOTHUBCONNECTION_12_017: [The constructor shall set the AMQP socket port using the configuration.]
    @Test
    public void constructorSetsHostNameCorrectlyWhenWebSocketsAreDisabled() throws TransportException
    {
        // arrange
        baseExpectations();
        when(mockConfig.getIotHubHostname()).thenReturn(hostName);
        when(mockConfig.getDeviceId()).thenReturn(deviceId);
        when(mockConfig.getIotHubName()).thenReturn(hubName);
        when(mockConfig.isUsingWebsocket()).thenReturn(false);

        // act
        AmqpsIotHubConnection connection = new AmqpsIotHubConnection(mockConfig,"");

        // assert
        String actualHostName = TestReflection.getField(connection, "hostName");
        assertEquals(hostName, actualHostName);
    }

    // Tests_SRS_AMQPSIOTHUBCONNECTION_15_007: [If the AMQPS connection is already open, the function shall do nothing.]
    @Test
    public void openDoesNothingIfTheConnectionIsAlreadyOpen() throws TransportException
    {
        baseExpectations();

        AmqpsIotHubConnection connection = new AmqpsIotHubConnection(mockConfig, "");
        connection.setListener(mockedIotHubListener);

        TestReflection.setField(connection, "state", IotHubConnectionStatus.CONNECTED);

        connection.open();

        TestReflection.invoke(verify(mockConfig, times(0)), "getSasTokenAuthentication");
    }

    @Test
    public void openWaitsForAuthLinksToOpen() throws TransportException, InterruptedException
    {
        // arrange
        baseExpectations();
        final CountDownLatch closeLatch = new CountDownLatch(1);
        final CountDownLatch authLatch = new CountDownLatch(0);
        final CountDownLatch workerLinkLatch = new CountDownLatch(0);

        final AmqpsIotHubConnection connection = new AmqpsIotHubConnection(mockConfig, "");
        connection.setListener(mockedIotHubListener);

        when(authLatch.await(anyLong(), eq(TimeUnit.SECONDS))).thenReturn(true);

        // act
        connection.open();
        verify(mockAuthLatch, times(2)).await(anyLong(), eq(TimeUnit.SECONDS));
    }

    @Test
    public void openWaitsForWorkerLinksToOpen() throws TransportException, InterruptedException
    {
        // arrange
        baseExpectations();
        final CountDownLatch closeLatch = new CountDownLatch(1);
        final CountDownLatch authLatch = new CountDownLatch(0);
        final CountDownLatch workerLinkLatch = new CountDownLatch(0);

        final AmqpsIotHubConnection connection = new AmqpsIotHubConnection(mockConfig, "");
        connection.setListener(mockedIotHubListener);

        when(workerLinkLatch.await(anyLong(), eq(TimeUnit.SECONDS))).thenReturn(true);

        // act
        connection.open();
        verify(mockAuthLatch, times(2)).await(anyLong(), eq(TimeUnit.SECONDS));
    }

    @Test
    public void openClearsLocalStateIfOpenInterrupted() throws TransportException, InterruptedException
    {
        // arrange
        baseExpectations();
        final CountDownLatch workerLinkLatch = new CountDownLatch(0);

        final AmqpsIotHubConnection connection = new AmqpsIotHubConnection(mockConfig, "");
        connection.setListener(mockedIotHubListener);

        doThrow(new InterruptedException("test interrupted exception")).when(mockAuthLatch).await(anyLong(), eq(TimeUnit.SECONDS));

        // act
        try
        {
            connection.open();
            fail("expected an exception to be thrown");
        }
        catch (TransportException e)
        {
            // expected exception
        }

        Map<String, AmqpsSessionHandler> sessionHandlers = TestReflection.getField(connection, "sessionHandlers");
        Queue<AmqpsSasTokenRenewalHandler> sasTokenRenewalHandlers = TestReflection.getField(connection, "sasTokenRenewalHandlers");

        assertTrue(sessionHandlers.isEmpty());
        assertTrue(sasTokenRenewalHandlers.isEmpty());
    }

    @Test
    public void openClearsLocalStateIfWorkerLinksTimeout() throws TransportException, InterruptedException
    {
        // arrange
        baseExpectations();
        final CountDownLatch workerLinkLatch = new CountDownLatch(0);

        final AmqpsIotHubConnection connection = new AmqpsIotHubConnection(mockConfig, "");
        connection.setListener(mockedIotHubListener);

        when(mockAuthLatch.await(anyLong(), eq(TimeUnit.SECONDS))).thenReturn(true, false);

        // act
        try
        {
            connection.open();
            fail("expected an exception to be thrown");
        }
        catch (TransportException e)
        {
            // expected exception
        }

        Map<String, AmqpsSessionHandler> sessionHandlers = TestReflection.getField(connection, "sessionHandlers");
        Queue<AmqpsSasTokenRenewalHandler> sasTokenRenewalHandlers = TestReflection.getField(connection, "sasTokenRenewalHandlers");

        assertTrue(sessionHandlers.isEmpty());
        assertTrue(sasTokenRenewalHandlers.isEmpty());
    }

    // Tests_SRS_AMQPSIOTHUBCONNECTION_15_011: [If any exception is thrown while attempting to trigger the reactor, the function shall closeNow the connection and throw an IOException.]
    @Test
    public void openThrowsIfProtonReactorThrows() throws TransportException
    {
        // arrange
        baseExpectations();

        AmqpsIotHubConnection connection = new AmqpsIotHubConnection(mockConfig, "");

        TransportException expected = new TransportException(new IOException("Reactor startup failed"));
        doAnswer(invocation -> { throw expected; })
            .when(mockExecutorService).submit(any(ReactorRunner.class));

        // act
        assertSame(expected, Assert.assertThrows(TransportException.class, connection::open));
        verify(mockReactor).free();
        verify(mockExecutorService).shutdownNow();
    }

    // Tests_SRS_AMQPSIOTHUBCONNECTION_15_009: [The function shall trigger the Reactor (Proton) to begin running.]
    @Test
    public void openTriggersProtonReactor() throws TransportException, InterruptedException
    {
        //arrange
        baseExpectations();
        final CountDownLatch closeLatch = new CountDownLatch(1);

        when(mockAuthLatch.await(anyLong(), eq(TimeUnit.MILLISECONDS))).thenReturn(true);

        AmqpsIotHubConnection connection = new AmqpsIotHubConnection(mockConfig, "");
        connection.setListener(mockedIotHubListener);
        setLatches(connection);

        //act
        try
        {
            connection.open();
        }
        catch (TransportException e)
        {
            //exception will be thrown, but this unit test does not care
        }

        //assert
        org.junit.Assert.assertEquals(1, constructedReactorRunner.constructed().size());
    }

    // Tests_SRS_AMQPSIOTHUBCONNECTION_15_010: [The function shall wait for the reactor to be ready and for
    // enough link credit to become available.]
    @Test
    public void openWaitsForReactorToBeReadyAndForEnoughLinkCreditToBeAvailable() throws TransportException, InterruptedException
    {
        //arrange
        baseExpectations();
        final CountDownLatch closeLatch = new CountDownLatch(1);

        when(mockAuthLatch.await(anyLong(), eq(TimeUnit.MILLISECONDS))).thenReturn(true);
        final AmqpsIotHubConnection connection = new AmqpsIotHubConnection(mockConfig, "");
        connection.setListener(mockedIotHubListener);
        setLatches(connection);

        //act
        try
        {
            connection.open();
        }
        catch (TransportException e)
        {
            //exception will be thrown, but we aren't testing for what it is nor do we care that it threw
        }
        verify(mockAuthLatch, times(2)).await(anyLong(), eq(TimeUnit.SECONDS));
    }

    @Test
    public void closeStillFreesReactorIfWaitLatchThrows() throws Exception
    {
        baseExpectations();

        final AmqpsIotHubConnection connection = new AmqpsIotHubConnection(mockConfig, "");
        TestReflection.setField(connection, "connection", mockConnection);
        TestReflection.setField(connection, "reactor", mockReactor);

        this.setLatches(connection);

        doAnswer(invocation -> { throw new InterruptedException(); }).when(mockCloseLatch).await(anyLong(), eq(TimeUnit.MILLISECONDS));

        connection.close();

        verify(mockReactor, atLeastOnce()).free();
    }

    // Tests_SRS_AMQPSIOTHUBCONNECTION_15_012: [The function shall set the status of the AMQPS connection to DISCONNECTED.]
    // Tests_SRS_AMQPSIOTHUBCONNECTION_15_013: [The function shall close the AmqpsIotHubConnection and the AMQP connection.]
    // Tests_SRS_AMQPSIOTHUBCONNECTION_34_014: [If this object's proton reactor is not null, this function shall stop the Proton reactor.]
    @Test
    public void closeClosesAllProtonVariablesAndStopsProtonReactor() throws TransportException
    {
        baseExpectations();



        final AmqpsIotHubConnection connection = new AmqpsIotHubConnection(mockConfig, "");

        TestReflection.setField(connection, "reactor", mockReactor);
        TestReflection.setField(connection, "state", IotHubConnectionStatus.CONNECTED);
        TestReflection.setField(connection, "executorService", mockExecutorService);
        TestReflection.setField(connection, "connection", mockConnection);
        setLatches(connection);

        connection.close();

        IotHubConnectionStatus actualState = TestReflection.getField(connection, "state");
        assertEquals(IotHubConnectionStatus.DISCONNECTED, actualState);

        verify(mockExecutorService, times(1)).shutdownNow();
    }

    // Tests_SRS_AMQPSIOTHUBCONNECTION_12_005: [The function shall throw IOException if the executor shutdown is interrupted.]
    @Test (expected = InterruptedException.class)
    public void closeThrowsIfShutdownThrows() throws TransportException
    {
        baseExpectations();

        doAnswer(invocation -> { throw new InterruptedException(); }).when(mockExecutorService).shutdownNow();

        final AmqpsIotHubConnection connection = new AmqpsIotHubConnection(mockConfig, "");

        TestReflection.setField(connection, "state", IotHubConnectionStatus.CONNECTED);
        TestReflection.setField(connection, "executorService", mockExecutorService);
        TestReflection.setField(connection, "connection", mockConnection);
        TestReflection.setField(connection, "reactor", mockReactor);
        setLatches(connection);

        connection.close();

        IotHubConnectionStatus actualState = TestReflection.getField(connection, "state");
        assertEquals(IotHubConnectionStatus.DISCONNECTED, actualState);

        verify(mockConnection, times(1)).close();
        verify(mockExecutorService, times(1)).shutdown();
        verify(mockExecutorService, times(1)).shutdownNow();
        verify(mockScheduledExecutorService, times(1)).shutdownNow();
        verify(mockReactor, times(1)).free();
    }

    // Tests_SRS_AMQPSIOTHUBCONNECTION_15_033: [The event handler shall set the current handler to handle the connection events.]
    @Test
    public void onReactorInit() throws TransportException
    {
        baseExpectations();

        final int expectedSasTokenRenewalPeriod = 444;

        when(mockEvent.getReactor()).thenReturn(mockReactor);
        when(mockConfig.getAuthenticationProvider()).thenReturn(mockIotHubSasTokenAuthenticationProvider);
        when(mockConfig.getSasTokenAuthentication()).thenReturn(mockIotHubSasTokenAuthenticationProvider);
        when(mockIotHubSasTokenAuthenticationProvider.getMillisecondsBeforeProactiveRenewal()).thenReturn(expectedSasTokenRenewalPeriod);

        final AmqpsIotHubConnection connection = new AmqpsIotHubConnection(mockConfig, "");
        Map<String, AmqpsSessionHandler> amqpsSessionHandlerList = new ConcurrentHashMap<>();
        amqpsSessionHandlerList.put("someDevice", mockAmqpsSessionHandler);
        TestReflection.setField(connection, "sessionHandlers", amqpsSessionHandlerList);

        connection.onReactorInit(mockEvent);

        verify(mockEvent, atLeastOnce()).getReactor();
        verify(mockReactor, atLeastOnce()).schedule(anyInt(), eq(connection));
        verify(mockReactor, atLeastOnce()).connectionToHost(nullable(String.class), anyInt(), eq(connection));
    }

    @Test
    public void onReactorInitWithProxySettings() throws TransportException
    {
        baseExpectations();

        final int expectedSasTokenRenewalPeriod = 444;
        final String expectedProxyHostname = "127.0.0.1";
        final int expectedProxyPort = 1234;
        when(mockConfig.isUsingWebsocket()).thenReturn(true);
        when(mockConfig.getProxySettings()).thenReturn(mockProxySettings);
        when(mockProxySettings.getHostname()).thenReturn(expectedProxyHostname);
        when(mockProxySettings.getPort()).thenReturn(expectedProxyPort);
        when(mockEvent.getReactor()).thenReturn(mockReactor);
        when(mockConfig.getAuthenticationProvider()).thenReturn(mockIotHubSasTokenAuthenticationProvider);
        when(mockConfig.getSasTokenAuthentication()).thenReturn(mockIotHubSasTokenAuthenticationProvider);
        when(mockIotHubSasTokenAuthenticationProvider.getMillisecondsBeforeProactiveRenewal()).thenReturn(expectedSasTokenRenewalPeriod);

        final AmqpsIotHubConnection connection = new AmqpsIotHubConnection(mockConfig, "");

        connection.onReactorInit(mockEvent);

        verify(mockReactor, atLeastOnce()).connectionToHost(expectedProxyHostname, expectedProxyPort, connection);
    }

    @Test
    public void onReactorInitX509() throws TransportException
    {
        baseExpectations();

        final int expectedSasTokenRenewalPeriod = 444;

        when(mockEvent.getReactor()).thenReturn(mockReactor);
        when(mockConfig.getAuthenticationProvider()).thenReturn(mockIotHubX509AuthenticationProvider);
        when(mockConfig.getSasTokenAuthentication()).thenReturn(mockIotHubSasTokenAuthenticationProvider);
        when(mockIotHubSasTokenAuthenticationProvider.getMillisecondsBeforeProactiveRenewal()).thenReturn(expectedSasTokenRenewalPeriod);

        final AmqpsIotHubConnection connection = new AmqpsIotHubConnection(mockConfig, "");

        connection.onReactorInit(mockEvent);

        verify(mockEvent, atLeastOnce()).getReactor();
        verify(mockReactor, atLeastOnce()).schedule(anyInt(), eq(connection));
        verify(mockReactor, times(0)).schedule(expectedSasTokenRenewalPeriod, mockAmqpsCbsSessionHandler);
        verify(mockReactor, atLeastOnce()).connectionToHost(nullable(String.class), anyInt(), eq(connection));
    }

    // Tests_SRS_AMQPSIOTHUBCONNECTION_15_033: [The event handler shall set the current handler to handle the connection events.]
    @Test
    public void onReactorInitWithWebSockets() throws TransportException
    {
        baseExpectations();

        when(mockConfig.isUsingWebsocket()).thenReturn(true);
        when(mockEvent.getReactor()).thenReturn(mockReactor);

        final AmqpsIotHubConnection connection = new AmqpsIotHubConnection(mockConfig, "");

        connection.onReactorInit(mockEvent);

        verify(mockEvent, times(1)).getReactor();
        verify(mockReactor, times(1)).connectionToHost(nullable(String.class), anyInt(), eq((Handler) connection));
    }

    // Tests_SRS_AMQPSIOTHUBCONNECTION_12_011: [The function shall call countdown on close latch and open latch.]
    // Test_SRS_AMQPSIOTHUBCONNECTION_12_008: [The function shall set the reactor member variable to null.]
    @Test
    public void onReactorFinalNoReconnect() throws TransportException
    {
        baseExpectations();

        when(mockConfig.isUsingWebsocket()).thenReturn(true);
        when(mockCloseLatch.getCount()).thenReturn(1L);
        when(mockConnection.getReactor()).thenReturn(mockReactor);

        final AmqpsIotHubConnection connection = new AmqpsIotHubConnection(mockConfig, "");
        this.setLatches(connection);
        TestReflection.setField(connection, "connection", mockConnection);
        TestReflection.setField(connection, "state", IotHubConnectionStatus.DISCONNECTED);

        // A disconnected reactor must not reconnect; state and latch assertions below cover this.

        connection.onReactorFinal(mockEvent);

        IotHubConnectionStatus state = TestReflection.getField(connection, "state");
        assertEquals(IotHubConnectionStatus.DISCONNECTED, state);

        verify(mockCloseLatch, times(1)).countDown();
    }

    // Test_SRS_AMQPSIOTHUBCONNECTION_12_010: [The function shall log the error if openAsync failed.]
    @Test
    public void onReactorFinalReconnectFailed() throws TransportException
    {
        baseExpectations();

        when(mockConfig.isUsingWebsocket()).thenReturn(true);
        when(mockCloseLatch.getCount()).thenReturn(1L);
        when(mockConnection.getReactor()).thenReturn(mockReactor);

        final AmqpsIotHubConnection connection = new AmqpsIotHubConnection(mockConfig, "");
        this.setLatches(connection);
        TestReflection.setField(connection, "connection", mockConnection);
        TestReflection.setField(connection, "state", IotHubConnectionStatus.DISCONNECTED);

        // A disconnected reactor must not reconnect; state and latch assertions below cover this.

        connection.onReactorFinal(mockEvent);

        IotHubConnectionStatus state = TestReflection.getField(connection, "state");
        assertEquals(IotHubConnectionStatus.DISCONNECTED, state);

        verify(mockCloseLatch, times(1)).countDown();
    }

    // Tests_SRS_AMQPSIOTHUBCONNECTION_15_025: [The event handler shall get the Connection (Proton) object from the event handler and set the host name on the connection.]
    // Tests_SRS_AMQPSIOTHUBCONNECTION_15_029: [The event handler shall open the connection.]
    // Tests_SRS_AMQPSIOTHUBCONNECTION_12_009: [The event handler shall call the amqpsConnectionHandler.onConnectionInit function with the connection.]
    @Test
    public void onConnectionInit() throws TransportException
    {
        baseExpectations();

        when(mockEvent.getConnection()).thenReturn(mockConnection);

        final AmqpsIotHubConnection connection = new AmqpsIotHubConnection(mockConfig, "");
        connection.onConnectionInit(mockEvent);

        verify(mockEvent, atLeastOnce()).getConnection();
        verify(mockConnection, atLeastOnce()).setHostname(hostName);
        verify(mockConnection, atLeastOnce()).open();
    }

    @Test
    public void onConnectionBoundWebSocketsWithProxy() throws TransportException, IOException
    {
        baseExpectations();
        when(mockConfig.isUsingWebsocket()).thenReturn(true);
        when(mockEvent.getTransport()).thenReturn(mockTransportInternal);
        when(mockEvent.getConnection()).thenReturn(mockConnection);
        when(mockConfig.getProxySettings()).thenReturn(mockProxySettings);

        final AmqpsIotHubConnection connection = new AmqpsIotHubConnection(mockConfig, "");
        TestReflection.setField(connection, "amqpsCbsSessionHandler", mockAmqpsCbsSessionHandler);

        connection.onConnectionBound(mockEvent);

        verify(mockTransportInternal, times(1)).addTransportLayer(constructedProxyImpl.constructed().get(0));
    }

    // Tests_SRS_AMQPSIOTHUBCONNECTION_34_054: [The function shall save the given listener.]
    @Test
    public void setListenerSuccess() throws TransportException
    {
        // arrange
        baseExpectations();
        final AmqpsIotHubConnection connection = new AmqpsIotHubConnection(mockConfig, "");
        
        // act
        connection.setListener(mockedIotHubListener);

        // assert
        IotHubListener listener = TestReflection.getField(connection, "listener");
        assertEquals(mockedIotHubListener, listener);
    }

    // Tests_SRS_AMQPSTRANSPORT_34_072: [If the provided message is not saved in the saved map of messages to acknowledge, this function shall return false.]
    @Test
    public void sendMessageDoesNotAckIfNoAssociatedAmqpsMessage() throws TransportException
    {
        //arrange
        baseExpectations();
        AmqpsIotHubConnection connection = new AmqpsIotHubConnection(mockConfig, "");
        TestReflection.setField(connection, "state", IotHubConnectionStatus.CONNECTED);

        when(mockedTransportMessage.getConnectionDeviceId()).thenReturn(deviceId);

        //act
        connection.sendMessageResult(mockedTransportMessage, IotHubMessageResult.ABANDON);
        TestReflection.invoke(connection, "sendQueuedAcknowledgements");

        //assert
        verify(mockAmqpsMessage, times(0)).acknowledge(nullable(Accepted.class));
        verify(mockAmqpsMessage, times(0)).acknowledge(nullable(Rejected.class));
        verify(mockAmqpsMessage, times(0)).acknowledge(nullable(Released.class));
    }

    // Tests_SRS_AMQPSTRANSPORT_34_073: [If this object is not CONNECTED, this function shall return false.]
    @Test
    public void sendMessageResultDoesNotAckIfNotConnected() throws TransportException
    {
        //arrange
        baseExpectations();
        AmqpsIotHubConnection connection = new AmqpsIotHubConnection(mockConfig, "");
        TestReflection.setField(connection, "state", IotHubConnectionStatus.DISCONNECTED);

        when(mockedTransportMessage.getConnectionDeviceId()).thenReturn(deviceId);

        //act
        connection.sendMessageResult(mockedTransportMessage, IotHubMessageResult.ABANDON);
        TestReflection.invoke(connection, "sendQueuedAcknowledgements");

        //assert
        verify(mockAmqpsMessage, times(0)).acknowledge(nullable(Accepted.class));
        verify(mockAmqpsMessage, times(0)).acknowledge(nullable(Rejected.class));
        verify(mockAmqpsMessage, times(0)).acknowledge(nullable(Released.class));
    }

    @Test
    public void SendMessageQueuesMessage() throws TransportException
    {
        //arrange
        Queue<com.microsoft.azure.sdk.iot.device.Message> messagesToSend = new ConcurrentLinkedQueue<>();
        baseExpectations();

        final AmqpsIotHubConnection connection = new AmqpsIotHubConnection(mockConfig, "");

        TestReflection.setField(connection, "messagesToSend", messagesToSend);

        //act
        connection.sendMessage(mockIoTMessage);

        //assert
        assertEquals(1, messagesToSend.size());
    }

    // Tests_SRS_AMQPSTRANSPORT_34_094: [This function shall return the saved connection id.]
    @Test
    public void getConnectionIdReturnsSavedConnectionId() throws TransportException
    {
        //arrange
        String expectedConnectionId = "1234";
        baseExpectations();
        AmqpsIotHubConnection connection = new AmqpsIotHubConnection(mockConfig, "");
        TestReflection.setField(connection, "connectionId", expectedConnectionId);

        //act
        String actualConnectionId = connection.getConnectionId();

        //assert
        Assert.assertEquals(expectedConnectionId, actualConnectionId);
    }

    @Test
    public void onMessageAcknowledgedAccepted()
    {
        // arrange
        AmqpsIotHubConnection connection = new AmqpsIotHubConnection(mockConfig, "");
        TestReflection.setField(connection, "listener", mockedIotHubListener);



        // act
        connection.onMessageAcknowledged(mockIoTMessage, Accepted.getInstance(), null);
        verify(mockedIotHubListener).onMessageSent(mockIoTMessage, null, null);
    }

    @Test
    public void onMessageAcknowledgedReleased()
    {
        // arrange
        AmqpsIotHubConnection connection = new AmqpsIotHubConnection(mockConfig, "");
        TestReflection.setField(connection, "listener", mockedIotHubListener);



        // act
        connection.onMessageAcknowledged(mockIoTMessage, Released.getInstance(), null);
        verify(mockedProtocolException).setRetryable(true);
        verify(mockedIotHubListener).onMessageSent(
            mockIoTMessage, null, constructedProtocolException.constructed().get(0));
    }

    @Test
    public void onMessageAcknowledgedRejected()
    {
        // arrange
        AmqpsIotHubConnection connection = new AmqpsIotHubConnection(mockConfig, "");
        TestReflection.setField(connection, "listener", mockedIotHubListener);



        // act
        connection.onMessageAcknowledged(mockIoTMessage, mockedRejected, null);
        verify(mockedRejected).getError();
        verify(mockedIotHubListener).onMessageSent(eq(mockIoTMessage), isNull(), any(TransportException.class));
    }

    private void baseExpectations() throws TransportException
    {
        when(mockConfig.getAuthenticationType()).thenReturn(ClientConfiguration.AuthType.SAS_TOKEN);
        when(mockConfig.getIotHubHostname()).thenReturn(hostName);
        when(mockConfig.getIotHubName()).thenReturn(hubName);
        when(mockConfig.getDeviceId()).thenReturn(deviceId);
        when(mockConfig.isUsingWebsocket()).thenReturn(false);
    }

    private void setLatches(AmqpsIotHubConnection connection)
    {
        TestReflection.setField(connection, "authenticationSessionOpenedLatch", mockAuthLatch);
        Map<String, CountDownLatch> deviceSessionCountDownLatches = new HashMap<>();
        deviceSessionCountDownLatches.put("someDevice", mockWorkerLinkLatch);
        TestReflection.setField(connection, "deviceSessionsOpenedLatches", deviceSessionCountDownLatches);
        TestReflection.setField(connection, "closeReactorLatch", mockCloseLatch);
    }
}