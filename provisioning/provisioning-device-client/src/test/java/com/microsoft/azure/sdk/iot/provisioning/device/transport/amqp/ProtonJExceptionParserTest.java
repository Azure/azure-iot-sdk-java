/*
*  Copyright (c) Microsoft. All rights reserved.
*  Licensed under the MIT license. See LICENSE file in the project root for full license information.
*/

package com.microsoft.azure.sdk.iot.provisioning.device.transport.amqp;

import com.microsoft.azure.sdk.iot.test.TestReflection;
import static org.mockito.Mockito.*;

import org.apache.qpid.proton.amqp.transport.ErrorCondition;
import org.apache.qpid.proton.engine.Event;
import org.junit.Assert;
import org.junit.Test;

public class ProtonJExceptionParserTest
{


    @org.junit.Before
    public void initializeMocks() throws Exception
    {
        mockEvent = mock(Event.class, RETURNS_DEEP_STUBS);
        mockErrorCondition = mock(ErrorCondition.class, RETURNS_DEEP_STUBS);
        when(mockErrorCondition.getCondition()).thenReturn(org.apache.qpid.proton.amqp.Symbol.valueOf(expectedErrorCondition));
        for (org.apache.qpid.proton.engine.Endpoint endpoint : new org.apache.qpid.proton.engine.Endpoint[]
            {mockEvent.getSender(), mockEvent.getReceiver(), mockEvent.getConnection(),
                mockEvent.getTransport(), mockEvent.getSession(), mockEvent.getLink()})
        {
            doReturn(null).when(endpoint).getCondition();
            doReturn(null).when(endpoint).getRemoteCondition();
        }
    }

    Event mockEvent;

    ErrorCondition mockErrorCondition;

    private final String expectedErrorDescription = "an error occurred";
    private final String expectedErrorCondition = "amqp:foo";

    @Test
    public void errorFromTransport() throws Exception
    {
        when(mockEvent.getTransport().getCondition()).thenReturn(mockErrorCondition);
        doReturn(expectedErrorDescription).when(mockErrorCondition).getDescription();

        ProtonJExceptionParser exceptionParser = new ProtonJExceptionParser(mockEvent);

        Assert.assertEquals(expectedErrorCondition, exceptionParser.getError());
        Assert.assertEquals(expectedErrorDescription, exceptionParser.getErrorDescription());
    }

    @Test
    public void errorFromSender() throws Exception
    {
        when(mockEvent.getSender().getCondition()).thenReturn(mockErrorCondition);
        doReturn(expectedErrorDescription).when(mockErrorCondition).getDescription();

        ProtonJExceptionParser exceptionParser = new ProtonJExceptionParser(mockEvent);

        Assert.assertEquals(expectedErrorCondition, exceptionParser.getError());
        Assert.assertEquals(expectedErrorDescription, exceptionParser.getErrorDescription());
    }

    @Test
    public void errorFromReceiver() throws Exception
    {
        when(mockEvent.getReceiver().getCondition()).thenReturn(mockErrorCondition);
        doReturn(expectedErrorDescription).when(mockErrorCondition).getDescription();

        ProtonJExceptionParser exceptionParser = new ProtonJExceptionParser(mockEvent);

        Assert.assertEquals(expectedErrorCondition, exceptionParser.getError());
        Assert.assertEquals(expectedErrorDescription, exceptionParser.getErrorDescription());
    }

    @Test
    public void errorFromConnection() throws Exception
    {
        when(mockEvent.getConnection().getCondition()).thenReturn(mockErrorCondition);
        doReturn(expectedErrorDescription).when(mockErrorCondition).getDescription();

        ProtonJExceptionParser exceptionParser = new ProtonJExceptionParser(mockEvent);

        Assert.assertEquals(expectedErrorCondition, exceptionParser.getError());
        Assert.assertEquals(expectedErrorDescription, exceptionParser.getErrorDescription());
    }

    @Test
    public void errorFromSession() throws Exception
    {
        when(mockEvent.getSession().getCondition()).thenReturn(mockErrorCondition);
        doReturn(expectedErrorDescription).when(mockErrorCondition).getDescription();

        ProtonJExceptionParser exceptionParser = new ProtonJExceptionParser(mockEvent);

        Assert.assertEquals(expectedErrorCondition, exceptionParser.getError());
        Assert.assertEquals(expectedErrorDescription, exceptionParser.getErrorDescription());
    }

    @Test
    public void errorFromLink() throws Exception
    {
        when(mockEvent.getLink().getCondition()).thenReturn(mockErrorCondition);
        doReturn(expectedErrorDescription).when(mockErrorCondition).getDescription();

        ProtonJExceptionParser exceptionParser = new ProtonJExceptionParser(mockEvent);

        Assert.assertEquals(expectedErrorCondition, exceptionParser.getError());
        Assert.assertEquals(expectedErrorDescription, exceptionParser.getErrorDescription());
    }

    @Test
    public void noError() throws Exception
    {
        doReturn(null).when(mockEvent).getLink();
        doReturn(null).when(mockEvent).getSession();
        doReturn(null).when(mockEvent).getSender();
        doReturn(null).when(mockEvent).getReceiver();
        doReturn(null).when(mockEvent).getConnection();
        doReturn(null).when(mockEvent).getTransport();

        ProtonJExceptionParser exceptionParser = new ProtonJExceptionParser(mockEvent);

        Assert.assertNull(exceptionParser.getError());
        Assert.assertNull(exceptionParser.getErrorDescription());
    }

    @Test
    public void errorWithNoDescription() throws Exception
    {
        //errors without descriptions should set the description to a non-null value for logging purposes
        when(mockEvent.getTransport().getCondition()).thenReturn(mockErrorCondition);
        doReturn(null).when(mockErrorCondition).getDescription();

        ProtonJExceptionParser exceptionParser = new ProtonJExceptionParser(mockEvent);

        Assert.assertNotNull(exceptionParser.getErrorDescription());
    }
}
