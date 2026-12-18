/*
 * Copyright (c) Microsoft. All rights reserved.
 * Licensed under the MIT license. See LICENSE file in the project root for full license information.
 */
package com.microsoft.azure.sdk.iot.provisioning.device.transport.amqp;

import com.microsoft.azure.sdk.iot.test.TestReflection;
import static org.mockito.Mockito.*;

import org.apache.qpid.proton.amqp.messaging.Accepted;
import org.apache.qpid.proton.amqp.transport.DeliveryState;
import org.apache.qpid.proton.engine.Delivery;
import org.junit.Test;

/**
*  Unit tests for AmqpsMessage
* 100% methods covered
* 100% lines covered
*/
public class AmqpsMessageTest
{


    @org.junit.Before
    public void initializeMocks() throws Exception
    {
        mockDelivery = mock(Delivery.class, RETURNS_DEEP_STUBS);
    }

    protected Delivery mockDelivery;

    @Test
    public void acknowledgeTest() throws Exception
    {
        //arrange
        AmqpsMessage message = new AmqpsMessage();
        message.setDelivery(mockDelivery);

        final DeliveryState expectedDisposition = Accepted.getInstance();

        //act
        message.acknowledge(expectedDisposition);

        //assert
        verify(mockDelivery, atLeastOnce()).disposition(expectedDisposition);
        verify(mockDelivery, atLeastOnce()).settle();

    }
}
