/*
 *  Copyright (c) Microsoft. All rights reserved.
 *  Licensed under the MIT license. See LICENSE file in the project root for full license information.
 */

package com.microsoft.azure.sdk.iot.provisioning.device.transport.amqp;

import com.microsoft.azure.sdk.iot.test.TestReflection;
import static org.mockito.Mockito.*;

import org.apache.qpid.proton.amqp.messaging.ApplicationProperties;
import org.apache.qpid.proton.amqp.messaging.Data;
import org.apache.qpid.proton.message.Message;
import org.apache.qpid.proton.message.impl.MessageImpl;
import org.junit.Test;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/** Unit tests for AmqpConnection.
 * Coverage : 100% method, 100% line */
public class AmqpMessageTest
{
    private org.mockito.MockedConstruction<Data> DataConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> DataConstructionContexts = new java.util.ArrayList<>();
    private final java.util.List<org.junit.function.ThrowingRunnable> mockChecks = new java.util.ArrayList<>();

    @org.junit.Before
    public void initializeMocks() throws Exception
    {
        mockedMessageImpl = mock(MessageImpl.class, RETURNS_DEEP_STUBS);
        mockedData = mock(Data.class, RETURNS_DEEP_STUBS);
        mockedMessage = mock(Message.class, RETURNS_DEEP_STUBS);
        DataConstruction = mockConstruction(Data.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedData)), (mock, context) -> DataConstructionContexts.add(context));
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
            if (DataConstruction != null) DataConstruction.close();
        }
    }

    private MessageImpl mockedMessageImpl;

    private Data mockedData;

    private Message mockedMessage;

    @Test
    public void amqpMessageEmptyConstructorSucceeds() throws Exception
    {
        new AmqpMessage();
    }

    @Test
    public void amqpMessageConstructorSucceeds() throws Exception
    {

        new AmqpMessage(mockedMessageImpl);
    }

    @Test
    public void setBodySucceeds() throws Exception
    {
        AmqpMessage amqpMessage = new AmqpMessage(mockedMessageImpl);



        amqpMessage.setBody(mockedData);
    }

    @Test
    public void getAmqpBodySucceeds() throws Exception
    {
        AmqpMessage amqpMessage = new AmqpMessage(mockedMessageImpl);

        doReturn(mockedData).when(mockedMessageImpl).getBody();
        byte[] expected = {1, 2, 3};
        when(mockedData.getValue()).thenReturn(new org.apache.qpid.proton.amqp.Binary(expected));
        mockChecks.add(() -> verify(mockedMessageImpl, times(1)).getBody());

        org.junit.Assert.assertArrayEquals(expected, amqpMessage.getAmqpBody());
    }

    @Test
    public void setApplicationPropertySucceeds() throws Exception
    {
        AmqpMessage amqpMessage = new AmqpMessage(mockedMessageImpl);

        mockChecks.add(() -> verify(mockedMessageImpl, times(1)).setApplicationProperties(nullable(ApplicationProperties.class)));

        Map<String, Object> userProperties = new HashMap<>();
        amqpMessage.setApplicationProperty(userProperties);
    }

    @Test (expected = IllegalArgumentException.class)
    public void decodeThrowsOnDataNull() throws Exception
    {
        AmqpMessage amqpMessage = new AmqpMessage(mockedMessageImpl);
        amqpMessage.decode(null, 0, 10);
    }

    @Test
    public void decodeSucceeds() throws Exception
    {
        AmqpMessage amqpMessage = new AmqpMessage(mockedMessageImpl);

        mockChecks.add(() -> verify(mockedMessageImpl, times(1)).decode(nullable(byte[].class), eq(0), eq(10)));

        byte[] data = new byte[10];

        amqpMessage.decode(data, 0, 10);
    }

    @Test (expected = IllegalArgumentException.class)
    public void encodeThrowsOnDataNull() throws Exception
    {
        AmqpMessage amqpMessage = new AmqpMessage(mockedMessageImpl);
        amqpMessage.encode(null, 0);
    }

    @Test
    public void encodeSucceeds() throws Exception
    {
        AmqpMessage amqpMessage = new AmqpMessage(mockedMessageImpl);

        mockChecks.add(() -> verify(mockedMessageImpl, times(1)).encode(nullable(byte[].class), eq(0), eq(10)));

        byte[] data = new byte[10];

        amqpMessage.encode(data, 0);
    }
}
