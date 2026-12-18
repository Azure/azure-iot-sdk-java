/*
 *  Copyright (c) Microsoft. All rights reserved.
 *  Licensed under the MIT license. See LICENSE file in the project root for full license information.
 */

package com.microsoft.azure.sdk.iot.provisioning.device.transport.amqp;

import com.microsoft.azure.sdk.iot.test.TestReflection;
import static org.mockito.Mockito.*;

import org.apache.qpid.proton.amqp.Symbol;
import org.apache.qpid.proton.amqp.messaging.Target;
import org.apache.qpid.proton.amqp.messaging.Source;
import org.apache.qpid.proton.amqp.transport.SenderSettleMode;
import org.apache.qpid.proton.engine.Delivery;
import org.apache.qpid.proton.engine.Link;
import org.apache.qpid.proton.engine.Receiver;
import org.apache.qpid.proton.engine.Sender;
import org.apache.qpid.proton.engine.Session;
import org.junit.Assert;
import org.junit.Test;
import java.io.IOException;
import java.util.Map;

/** Unit tests for AmqpConnection.
 * Coverage : 100% method, 100% line */
public class AmqpDeviceOperationsTest
{
    private org.mockito.MockedConstruction<Target> TargetConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> TargetConstructionContexts = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<AmqpMessage> AmqpMessageConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> AmqpMessageConstructionContexts = new java.util.ArrayList<>();
    private final java.util.List<org.junit.function.ThrowingRunnable> mockChecks = new java.util.ArrayList<>();

    @org.junit.Before
    public void initializeMocks() throws Exception
    {
        mockedReceiverLink = mock(Receiver.class, RETURNS_DEEP_STUBS);
        mockedSenderLink = mock(Sender.class, RETURNS_DEEP_STUBS);
        mockedDelivery = mock(Delivery.class, RETURNS_DEEP_STUBS);
        mockedAmqpMessage = mock(AmqpMessage.class, RETURNS_DEEP_STUBS);
        mockedSession = mock(Session.class, RETURNS_DEEP_STUBS);
        mockedLink = mock(Link.class, RETURNS_DEEP_STUBS);
        mockedTarget = mock(Target.class, RETURNS_DEEP_STUBS);
        TargetConstruction = mockConstruction(Target.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedTarget)), (mock, context) -> TargetConstructionContexts.add(context));
        AmqpMessageConstruction = mockConstruction(AmqpMessage.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedAmqpMessage)), (mock, context) -> AmqpMessageConstructionContexts.add(context));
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
            if (AmqpMessageConstruction != null) AmqpMessageConstruction.close();
            if (TargetConstruction != null) TargetConstruction.close();
        }
    }

    private static final String TEST_SENDER_LINK_NAME = "provision_sender_link";
    private static final String TEST_RECEIVER_LINK_NAME = "provision_receiver_link";

    private Receiver mockedReceiverLink;

    private Sender mockedSenderLink;

    private Delivery mockedDelivery;

    private AmqpMessage mockedAmqpMessage;

    private Session mockedSession;

    private Link mockedLink;

    private Target mockedTarget;

    @Test
    public void AmqpDeviceOperationsSucceeds() throws Exception
    {
        new AmqpDeviceOperations();
    }

    @Test
    public void ReceiverMessageFromLinkReturnNullOnLinkNameNull() throws Exception
    {
        // Arrange
        AmqpDeviceOperations amqpDeviceOperation = new AmqpDeviceOperations();



        // Act
        AmqpMessage result = amqpDeviceOperation.receiverMessageFromLink(null);

        //assert
        Assert.assertNull(result);
    }

    @Test
    public void ReceiverMessageFromLinkReturnNullOnLinkNameEmpty() throws Exception
    {
        // Arrange
        AmqpDeviceOperations amqpDeviceOperation = new AmqpDeviceOperations();



        // Act
        AmqpMessage result = amqpDeviceOperation.receiverMessageFromLink("");

        //assert
        Assert.assertNull(result);
    }

    @Test
    public void ReceiverMessageFromLinkReceiverLinkNull() throws Exception
    {
        // Arrange
        AmqpDeviceOperations amqpDeviceOperation = new AmqpDeviceOperations();



        // Act
        AmqpMessage result = amqpDeviceOperation.receiverMessageFromLink(TEST_SENDER_LINK_NAME);

        //assert
        Assert.assertNull(result);
    }

    @Test
    public void ReceiverMessageFromLinkWrongName() throws Exception
    {
        // Arrange
        AmqpDeviceOperations amqpDeviceOperation = new AmqpDeviceOperations();

        TestReflection.setField(amqpDeviceOperation, "receiverLink", mockedReceiverLink);

        doReturn(mockedDelivery).when(mockedReceiverLink).current();
        doReturn(true).when(mockedDelivery).isReadable();
        doReturn(10).when(mockedDelivery).pending();
        mockChecks.add(() -> verify(mockedReceiverLink, never()).recv(nullable(byte[].class), eq(0), anyInt()));
        mockChecks.add(() -> verify(mockedReceiverLink, never()).advance());
        mockChecks.add(() -> verify(mockedAmqpMessage, never()).decode(nullable(byte[].class), eq(0), anyInt()));

        // Act
        AmqpMessage result = amqpDeviceOperation.receiverMessageFromLink("WRONG_LINK_NAME");

        //assert
        Assert.assertNull(result);
    }

    @Test
    public void ReceiverMessageFromLinkSucceeds() throws Exception
    {
        // Arrange
        AmqpDeviceOperations amqpDeviceOperation = new AmqpDeviceOperations();

        TestReflection.setField(amqpDeviceOperation, "receiverLink", mockedReceiverLink);

        doReturn(mockedDelivery).when(mockedReceiverLink).current();
        doReturn(true).when(mockedDelivery).isReadable();
        doReturn(10).when(mockedDelivery).pending();
        mockChecks.add(() -> verify(mockedReceiverLink, times(1)).recv(nullable(byte[].class), eq(0), anyInt()));
        mockChecks.add(() -> verify(mockedReceiverLink, times(1)).advance());
        mockChecks.add(() -> verify(mockedAmqpMessage, times(1)).decode(nullable(byte[].class), eq(0), anyInt()));

        // Act
        AmqpMessage result = amqpDeviceOperation.receiverMessageFromLink(TEST_RECEIVER_LINK_NAME);

        //assert
        Assert.assertNotNull(result);
    }

    @Test
    public void openLinksSucceeds() throws Exception
    {
        // Arrange
        AmqpDeviceOperations amqpDeviceOperation = new AmqpDeviceOperations();

        doReturn(mockedReceiverLink).when(mockedSession).receiver(nullable(String.class));
        mockChecks.add(() -> verify(mockedReceiverLink, times(1)).setProperties((Map< Symbol, Object>)any()));
        mockChecks.add(() -> verify(mockedReceiverLink, times(1)).open());
        doReturn(mockedSenderLink).when(mockedSession).sender(nullable(String.class));
        mockChecks.add(() -> verify(mockedSenderLink, times(1)).setProperties((Map< Symbol, Object>)any()));
        mockChecks.add(() -> verify(mockedSenderLink, times(1)).open());

        // Act
        amqpDeviceOperation.openLinks(mockedSession);

        //assert
    }

    @Test (expected = IllegalArgumentException.class)
    public void openLinksThrowsOnSessionNull() throws Exception
    {
        // Arrange
        AmqpDeviceOperations amqpDeviceOperation = new AmqpDeviceOperations();



        // Act
        amqpDeviceOperation.openLinks(null);

        //assert
    }

    @Test
    public void isRecieverLinkTagFalseSucceeds() throws Exception
    {
        // Arrange
        AmqpDeviceOperations amqpDeviceOperation = new AmqpDeviceOperations();

        // Act
        boolean result = amqpDeviceOperation.isReceiverLinkTag("");

        //assert
        Assert.assertFalse(result);
    }

    @Test
    public void isRecieverLinkTagTrueSucceeds() throws Exception
    {
        // Arrange
        AmqpDeviceOperations amqpDeviceOperation = new AmqpDeviceOperations();

        // Act
        boolean result = amqpDeviceOperation.isReceiverLinkTag(TEST_RECEIVER_LINK_NAME);

        //assert
        Assert.assertTrue(result);
    }

    @Test (expected = IllegalArgumentException.class)
    public void initLinkThrowOnLinkNull() throws Exception
    {
        // Arrange
        AmqpDeviceOperations amqpDeviceOperation = new AmqpDeviceOperations();

        // Act
        amqpDeviceOperation.initLink(null);

        //assert
    }

    @Test
    public void initLinkSenderSuccess() throws Exception
    {
        // Arrange
        AmqpDeviceOperations amqpDeviceOperation = new AmqpDeviceOperations();

        doReturn(TEST_SENDER_LINK_NAME).when(mockedLink).getName();
        mockChecks.add(() -> verify(mockedTarget, times(1)).setAddress(nullable(String.class)));
        mockChecks.add(() -> verify(mockedLink, times(1)).setTarget(TargetConstruction.constructed().get(0)));
        mockChecks.add(() -> verify(mockedLink, times(1)).setSenderSettleMode(SenderSettleMode.UNSETTLED));

        // Act
        amqpDeviceOperation.initLink(mockedLink);

        //assert
    }

    @Test
    public void initLinkReceiverSuccess() throws Exception
    {
        // Arrange
        AmqpDeviceOperations amqpDeviceOperation = new AmqpDeviceOperations();

        doReturn(TEST_RECEIVER_LINK_NAME).when(mockedLink).getName();
        try (org.mockito.MockedConstruction<Source> sources = mockConstruction(Source.class))
        {
            // Act
            amqpDeviceOperation.initLink(mockedLink);

            //assert
            Assert.assertEquals(1, sources.constructed().size());
            Source source = sources.constructed().get(0);
            verify(source).setAddress(nullable(String.class));
            verify(mockedLink).setSource(source);
            verify(mockedLink, never()).setTarget(any());
            verify(mockedLink, never()).setSenderSettleMode(any());
        }
    }

    @Test (expected = Exception.class)
    public void initLinkThrowsOnGetName() throws Exception
    {
        // Arrange
        AmqpDeviceOperations amqpDeviceOperation = new AmqpDeviceOperations();

        doAnswer(invocation -> { throw new Exception(); }).when(mockedLink).getName();

        // Act
        amqpDeviceOperation.initLink(mockedLink);

        //assert
    }

    @Test
    public void sendMessageSuccess() throws Exception
    {
        // Arrange
        AmqpDeviceOperations amqpDeviceOperation = new AmqpDeviceOperations();

        TestReflection.setField(amqpDeviceOperation, "senderLink", mockedSenderLink);

        mockChecks.add(() -> verify(mockedSenderLink, times(1)).delivery(nullable(byte[].class)));

        byte[] tag = new byte[10];
        byte[] data = new byte[10];

        // Act
        amqpDeviceOperation.sendMessage(tag, data, 128, 0);

        //assert
    }

    @Test
    public void closeLinksSuccess() throws Exception
    {
        // Arrange
        AmqpDeviceOperations amqpDeviceOperation = new AmqpDeviceOperations();

        TestReflection.setField(amqpDeviceOperation, "receiverLink", mockedReceiverLink);
        TestReflection.setField(amqpDeviceOperation, "senderLink", mockedSenderLink);

        mockChecks.add(() -> verify(mockedReceiverLink, times(1)).close());
        mockChecks.add(() -> verify(mockedSenderLink, times(1)).close());

        // Act
        amqpDeviceOperation.closeLinks();

        //assert
    }

}
