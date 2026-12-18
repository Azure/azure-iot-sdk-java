/*
 *  Copyright (c) Microsoft. All rights reserved.
 *  Licensed under the MIT license. See LICENSE file in the project root for full license information.
 */

package com.microsoft.azure.sdk.iot.provisioning.device.transport.amqp;

import com.microsoft.azure.sdk.iot.test.TestReflection;
import static org.mockito.Mockito.*;

import com.microsoft.azure.sdk.iot.provisioning.device.internal.ObjectLock;
import org.apache.qpid.proton.Proton;

import org.apache.qpid.proton.amqp.messaging.Released;
import org.apache.qpid.proton.amqp.transport.DeliveryState;
import org.apache.qpid.proton.engine.*;
import org.apache.qpid.proton.reactor.*;
import org.junit.Test;
import java.nio.BufferOverflowException;
import java.util.concurrent.*;

import java.io.IOException;

import static org.junit.Assert.*;

/** Unit tests for AmqpConnection.
 * Coverage : 95% method, 100% line */
public class AmqpConnectionTest
{
    private org.mockito.MockedStatic<Executors> executorsStatic;
    private org.mockito.MockedStatic<Proton> ProtonStatic;
    private org.mockito.MockedConstruction<AmqpReactor> AmqpReactorConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> AmqpReactorConstructionContexts = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<AmqpMessage> AmqpMessageConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> AmqpMessageConstructionContexts = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<ObjectLock> ObjectLockConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> ObjectLockConstructionContexts = new java.util.ArrayList<>();
    private final java.util.List<org.junit.function.ThrowingRunnable> mockChecks = new java.util.ArrayList<>();

    @org.junit.Before
    public void initializeMocks() throws Exception
    {
        mockedProton = mock(Proton.class, RETURNS_DEEP_STUBS);
        mockedReactor = mock(Reactor.class, RETURNS_DEEP_STUBS);
        mockedAmqpReactor = mock(AmqpReactor.class, RETURNS_DEEP_STUBS);
        mockedExecutorService = mock(ExecutorService.class, RETURNS_DEEP_STUBS);
        mockedProvisionOperations = mock(AmqpDeviceOperations.class, RETURNS_DEEP_STUBS);
        mockedTransport = mock(Transport.class, RETURNS_DEEP_STUBS);
        mockedAmqpListener = mock(AmqpListener.class, RETURNS_DEEP_STUBS);
        mockedMessage = mock(AmqpMessage.class, RETURNS_DEEP_STUBS);
        mockedObjectLock = mock(ObjectLock.class, RETURNS_DEEP_STUBS);
        mockedSession = mock(Session.class, RETURNS_DEEP_STUBS);
        mockedConnection = mock(Connection.class, RETURNS_DEEP_STUBS);
        mockedEvent = mock(Event.class, RETURNS_DEEP_STUBS);
        domain = mock(SslDomain.class, RETURNS_DEEP_STUBS);
        mockedLink = mock(Link.class, RETURNS_DEEP_STUBS);
        mockedDelivery = mock(Delivery.class, RETURNS_DEEP_STUBS);
        mockDeliveryState = mock(DeliveryState.class, RETURNS_DEEP_STUBS);
        ProtonStatic = mockStatic(Proton.class);
        ProtonStatic.when(() -> Proton.reactor(nullable(ReactorOptions.class), nullable(Handler.class))).thenReturn(mockedReactor);
        executorsStatic = mockStatic(Executors.class);
        executorsStatic.when(() -> Executors.newFixedThreadPool(anyInt())).thenReturn(mockedExecutorService);
        executorsStatic.when(() -> Executors.newSingleThreadExecutor()).thenReturn(mockedExecutorService);
        AmqpReactorConstruction = mockConstruction(AmqpReactor.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedAmqpReactor)), (mock, context) -> AmqpReactorConstructionContexts.add(context));
        AmqpMessageConstruction = mockConstruction(AmqpMessage.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedMessage)), (mock, context) -> AmqpMessageConstructionContexts.add(context));
        ObjectLockConstruction = mockConstruction(ObjectLock.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedObjectLock)), (mock, context) -> ObjectLockConstructionContexts.add(context));
    }

    @org.junit.After
    public void closeMocks() throws Throwable
    {
        try
        {
            for (org.junit.function.ThrowingRunnable check : mockChecks) check.run();
        }
        finally
        {
            if (executorsStatic != null) executorsStatic.close();
            if (ObjectLockConstruction != null) ObjectLockConstruction.close();
            if (AmqpMessageConstruction != null) AmqpMessageConstruction.close();
            if (AmqpReactorConstruction != null) AmqpReactorConstruction.close();
            if (ProtonStatic != null) ProtonStatic.close();
        }
    }

    private static final String TEST_HOST_NAME = "testHostName";
    private static final String TEST_LINK_NAME = "testLinkName";

    private Proton mockedProton;

    private Reactor mockedReactor;

    private AmqpReactor mockedAmqpReactor;

    private ExecutorService mockedExecutorService;

    private AmqpDeviceOperations mockedProvisionOperations;

    private Transport mockedTransport;

    private AmqpListener mockedAmqpListener;

    private AmqpMessage mockedMessage;

    private ObjectLock mockedObjectLock;

    private Session mockedSession;

    private Connection mockedConnection;

    private Event mockedEvent;

    private SslDomain domain;

    private Link mockedLink;

    private Delivery mockedDelivery;

    private DeliveryState mockDeliveryState;

    @Test (expected = IllegalArgumentException.class)
    public void AmqpsConnectionThrowsOnHostNameNull() throws Exception
    {
        new AmqpsConnection(null, mockedProvisionOperations, null, null, false);
    }

    @Test
    public void AmqpsConnectionConstructorSucceeds() throws Exception
    {
        // Arrange
        ProtonStatic.when(() -> Proton.reactor(nullable(ReactorOptions.class), nullable(Handler.class))).thenReturn(mockedReactor);

        // Act
        AmqpsConnection amqpsConnection = new AmqpsConnection(TEST_HOST_NAME, mockedProvisionOperations, null, null,  false);

        //assert
        assertEquals(TEST_HOST_NAME, TestReflection.getField(amqpsConnection, "hostName"));
    }

    @Test (expected = IOException.class)
    public void AmqpsConnectionConstructorThrowsOnReactor() throws Exception
    {
        // Arrange
        ProtonStatic.when(() -> Proton.reactor(nullable(ReactorOptions.class), nullable(Handler.class))).thenAnswer(invocation -> { throw new IOException(); });

        // Act
        AmqpsConnection amqpsConnection = new AmqpsConnection(TEST_HOST_NAME, mockedProvisionOperations, null, null,  false);
    }

    @Test (expected = IllegalArgumentException.class)
    public void SetListenerNullSucceeds() throws Exception
    {
        // Arrange
        AmqpsConnection amqpsConnection = new AmqpsConnection(TEST_HOST_NAME, mockedProvisionOperations, null, null,  false);

        // Act
        amqpsConnection.setListener(null);

        //assert
    }

    @Test
    public void SetListenerSucceeds() throws Exception
    {
        // Arrange
        AmqpsConnection amqpsConnection = new AmqpsConnection(TEST_HOST_NAME, mockedProvisionOperations, null, null,  false);

        // Act
        amqpsConnection.setListener(mockedAmqpListener);

        //assert
    }

    @Test (expected = Exception.class)
    public void OpenThrowExceptionReactorFinal() throws Exception
    {
        AmqpsConnection amqpsConnection = new AmqpsConnection(TEST_HOST_NAME, mockedProvisionOperations, null, null,  false);

        // CONSTRUCTOR_THROW AmqpReactor new Exception()

        // Act
        amqpsConnection.open();

        //assert
    }
    
    @Test (expected = IOException.class)
    public void closeThrowsOnWaitLock() throws Exception
    {
        AmqpsConnection amqpsConnection = new AmqpsConnection(TEST_HOST_NAME, mockedProvisionOperations, null, null,  false);

        TestReflection.setField(amqpsConnection, "isOpen", true);
        TestReflection.setField(amqpsConnection, "session", mockedSession);
        TestReflection.setField(amqpsConnection, "connection", mockedConnection);
        TestReflection.setField(amqpsConnection, "reactor", mockedReactor);

        doAnswer(invocation -> { throw new InterruptedException(); }).when(mockedObjectLock).waitLock(anyLong());

        // Act
        amqpsConnection.close();

        //assert
    }

    @Test
    public void closeThrowOnShutdown() throws Exception
    {
        AmqpsConnection amqpsConnection = new AmqpsConnection(TEST_HOST_NAME, mockedProvisionOperations, null, null,  false);

        TestReflection.setField(amqpsConnection, "isOpen", true);
        TestReflection.setField(amqpsConnection, "session", mockedSession);
        TestReflection.setField(amqpsConnection, "connection", mockedConnection);
        TestReflection.setField(amqpsConnection, "reactor", mockedReactor);
        TestReflection.setField(amqpsConnection, "executorService", mockedExecutorService);

        mockChecks.add(() -> verify(mockedObjectLock, times(1)).waitLock(anyLong()));
        mockChecks.add(() -> verify(mockedExecutorService, times(1)).shutdown());
        doAnswer(invocation -> { throw new InterruptedException(); }).when(mockedExecutorService).awaitTermination(anyLong(), nullable(TimeUnit.class));
        mockChecks.add(() -> verify(mockedExecutorService, times(1)).shutdownNow());

        // Act
        amqpsConnection.close();

        //assert
    }

    @Test
    public void closeSucceeds() throws Exception
    {
        AmqpsConnection amqpsConnection = new AmqpsConnection(TEST_HOST_NAME, mockedProvisionOperations, null, null,  false);

        TestReflection.setField(amqpsConnection, "isOpen", true);
        TestReflection.setField(amqpsConnection, "session", mockedSession);
        TestReflection.setField(amqpsConnection, "connection", mockedConnection);
        TestReflection.setField(amqpsConnection, "reactor", mockedReactor);
        TestReflection.setField(amqpsConnection, "executorService", mockedExecutorService);

        mockChecks.add(() -> verify(mockedObjectLock, times(1)).waitLock(anyLong()));

        // Act
        amqpsConnection.close();

        //assert
    }

    @Test
    public void onReactorInitSucceeds() throws Exception
    {
        AmqpsConnection amqpsConnection = new AmqpsConnection(TEST_HOST_NAME, mockedProvisionOperations, null, null,  false);

        doReturn(mockedReactor).when(mockedEvent).getReactor();

        // Act
        amqpsConnection.onReactorInit(mockedEvent);

        //assert
    }

    @Test
    public void onReactorFinalSucceeds() throws Exception
    {
        AmqpsConnection amqpsConnection = new AmqpsConnection(TEST_HOST_NAME, mockedProvisionOperations, null, null,  false);

        // Act
        amqpsConnection.onReactorFinal(mockedEvent);

        //assert
    }

    @Test
    public void onConnectionInitSucceeds() throws Exception
    {
        AmqpsConnection amqpsConnection = new AmqpsConnection(TEST_HOST_NAME, mockedProvisionOperations, null, null,  false);

        doReturn(mockedConnection).when(mockedEvent).getConnection();
        doReturn(mockedSession).when(mockedConnection).session();
        mockChecks.add(() -> verify(mockedConnection, times(1)).open());
        mockChecks.add(() -> verify(mockedSession, times(1)).open());
        mockChecks.add(() -> verify(mockedProvisionOperations, times(1)).openLinks(mockedSession));

        // Act
        amqpsConnection.onConnectionInit(mockedEvent);

        //assert
    }

    @Test
    public void onConnectionBoundSucceeds() throws Exception
    {
        AmqpsConnection amqpsConnection = new AmqpsConnection(TEST_HOST_NAME, mockedProvisionOperations, null, null,  false);

        doReturn(mockedConnection).when(mockedEvent).getConnection();
        doReturn(mockedTransport).when(mockedConnection).getTransport();
        ProtonStatic.when(() -> Proton.sslDomain()).thenReturn(domain);
        mockChecks.add(() -> verify(mockedTransport, times(1)).ssl(domain));

        // Act
        amqpsConnection.onConnectionBound(mockedEvent);

        //assert
    }

    @Test
    public void onConnectionUnboundSucceeds() throws Exception
    {
        AmqpsConnection amqpsConnection = new AmqpsConnection(TEST_HOST_NAME, mockedProvisionOperations, null, null,  false);

        // Act
        amqpsConnection.onConnectionUnbound(mockedEvent);

        //assert
        assertEquals(false, TestReflection.getField(amqpsConnection, "isOpen"));
    }

    @Test
    public void onLinkInitSucceeds() throws Exception
    {
        AmqpsConnection amqpsConnection = new AmqpsConnection(TEST_HOST_NAME, mockedProvisionOperations, null, null,  false);

        doReturn(mockedLink).when(mockedEvent).getLink();
        mockChecks.add(() -> verify(mockedProvisionOperations, times(1)).initLink(mockedLink));

        // Act
        amqpsConnection.onLinkInit(mockedEvent);

        //assert
    }

    @Test
    public void onLinkRemoteOpenSucceeds() throws Exception
    {
        AmqpsConnection amqpsConnection = new AmqpsConnection(TEST_HOST_NAME, mockedProvisionOperations, null, null,  false);

        TestReflection.setField(amqpsConnection, "msgListener", mockedAmqpListener);

        doReturn(mockedLink).when(mockedEvent).getLink();
        doReturn(TEST_LINK_NAME).when(mockedLink).getName();
        doReturn(true).when(mockedProvisionOperations).isReceiverLinkTag(nullable(String.class));

        // Act
        amqpsConnection.onLinkRemoteOpen(mockedEvent);

        //assert
    }

    @Test
    public void sendAmqpMessageNotConnected() throws Exception
    {
        AmqpsConnection amqpsConnection = new AmqpsConnection(TEST_HOST_NAME, mockedProvisionOperations, null, null,  false);

        // Act
        boolean result = amqpsConnection.sendAmqpMessage(mockedMessage);

        //assert
        assertFalse(result);
    }

    @Test
    public void sendAmqpMessageEncodeThrowsBufferOverflowSuccess() throws Exception
    {
        AmqpsConnection amqpsConnection = new AmqpsConnection(TEST_HOST_NAME, mockedProvisionOperations, null, null,  false);

        TestReflection.setField(amqpsConnection, "isOpen", true);
        TestReflection.setField(amqpsConnection, "amqpDeviceOperations", mockedProvisionOperations);

        doAnswer(invocation -> { throw new BufferOverflowException(); }).when(mockedMessage).encode(nullable(byte[].class), eq(0));
        doReturn(10).when(mockedMessage).encode(nullable(byte[].class), eq(0));

        // Act
        boolean result = amqpsConnection.sendAmqpMessage(mockedMessage);

        //assert
        assertTrue(result);
    }

    @Test
    public void sendAmqpMessageLengthZero() throws Exception
    {
        AmqpsConnection amqpsConnection = new AmqpsConnection(TEST_HOST_NAME, mockedProvisionOperations, null, null,  false);

        TestReflection.setField(amqpsConnection, "isOpen", true);
        TestReflection.setField(amqpsConnection, "amqpDeviceOperations", mockedProvisionOperations);

        doReturn(0).when(mockedMessage).encode(nullable(byte[].class), eq(0));

        // Act
        boolean result = amqpsConnection.sendAmqpMessage(mockedMessage);

        //assert
        assertFalse(result);
    }

    @Test
    public void sendAmqpMessageSucceeds() throws Exception
    {
        AmqpsConnection amqpsConnection = new AmqpsConnection(TEST_HOST_NAME, mockedProvisionOperations, null, null,  false);

        TestReflection.setField(amqpsConnection, "isOpen", true);
        TestReflection.setField(amqpsConnection, "amqpDeviceOperations", mockedProvisionOperations);

        doReturn(10).when(mockedMessage).encode(nullable(byte[].class), eq(0));

        // Act
        boolean result = amqpsConnection.sendAmqpMessage(mockedMessage);

        //assert
        assertTrue(result);
    }

    @Test
    public void onDeliverySucceeds() throws Exception
    {
        AmqpsConnection amqpsConnection = new AmqpsConnection(TEST_HOST_NAME, mockedProvisionOperations, null, null,  false);

        TestReflection.setField(amqpsConnection, "msgListener", mockedAmqpListener);

        doReturn(mockedMessage).when(mockedProvisionOperations).receiverMessageFromLink(nullable(String.class));
        doReturn(Event.Type.TRANSPORT).when(mockedEvent).getType();
        doReturn(mock(Receiver.class)).when(mockedEvent).getLink();

        // Act
        amqpsConnection.onDelivery(mockedEvent);

        //assert
        verify(mockedAmqpListener).messageReceived(mockedMessage);
    }

    @Test
    public void onDeliveryNotifiesListenerIfMessageSendFailsSucceeds() throws Exception
    {
        Sender mockedSender = mock(Sender.class);
        AmqpsConnection amqpsConnection = new AmqpsConnection(TEST_HOST_NAME, mockedProvisionOperations, null, null,  false);

        TestReflection.setField(amqpsConnection, "msgListener", mockedAmqpListener);

        doReturn(mockedMessage).when(mockedProvisionOperations).receiverMessageFromLink(nullable(String.class));
        doReturn(mockedSender).when(mockedEvent).getLink();
        doReturn(mockedDelivery).when(mockedEvent).getDelivery();
        doReturn(Released.getInstance()).when(mockedDelivery).getRemoteState();

        // Act
        amqpsConnection.onDelivery(mockedEvent);

        //assert
        verify(mockedAmqpListener, times(1)).messageSendFailed(nullable(String.class));
    }

    @Test
    public void onDeliveryTypeDeliverySucceeds() throws Exception
    {
        AmqpsConnection amqpsConnection = new AmqpsConnection(TEST_HOST_NAME, mockedProvisionOperations, null, null,  false);

        TestReflection.setField(amqpsConnection, "msgListener", mockedAmqpListener);
        doReturn(null).when(mockedProvisionOperations).receiverMessageFromLink(nullable(String.class));
        doReturn(Event.Type.DELIVERY).when(mockedEvent).getType();
        doReturn(mockedDelivery).when(mockedEvent).getDelivery();
        doReturn(mockDeliveryState).when(mockedDelivery).getRemoteState();
        doReturn(mock(Sender.class)).when(mockedEvent).getLink();
        mockChecks.add(() -> verify(mockedDelivery, times(1)).free());

        // Act
        amqpsConnection.onDelivery(mockedEvent);

        //assert
    }

    @Test
    public void onLinkFlowSucceeds() throws Exception
    {
        // Arrange
        AmqpsConnection amqpsConnection = new AmqpsConnection(TEST_HOST_NAME, mockedProvisionOperations, null, null,  false);

        doReturn(mockedLink).when(mockedEvent).getLink();
        doReturn(100).when(mockedLink).getCredit();

        // Act
        amqpsConnection.onLinkFlow(mockedEvent);

        //assert
    }

    @Test
    public void onLinkRemoteCloseSucceeds() throws Exception
    {
        // Arrange
        AmqpsConnection amqpsConnection = new AmqpsConnection(TEST_HOST_NAME, mockedProvisionOperations, null, null,  false);

        // Act
        amqpsConnection.onLinkRemoteClose(mockedEvent);

        //assert
    }

    @Test
    public void onTransportErrorSucceeds() throws Exception
    {
        // Arrange
        AmqpsConnection amqpsConnection = new AmqpsConnection(TEST_HOST_NAME, mockedProvisionOperations, null, null,  false);

        // Act
        amqpsConnection.onTransportError(mockedEvent);

        //assert
        assertEquals(false, TestReflection.getField(amqpsConnection, "isOpen"));
    }
}

