/*
*  Copyright (c) Microsoft. All rights reserved.
*  Licensed under the MIT license. See LICENSE file in the project root for full license information.
*/

package com.microsoft.azure.sdk.iot.provisioning.device.transport.amqp;

import com.microsoft.azure.sdk.iot.test.TestReflection;
import static org.mockito.Mockito.*;

import org.apache.qpid.proton.engine.Event;
import org.junit.Test;

public class ErrorLoggingBaseHandlerTest
{
    private org.mockito.MockedConstruction<ProtonJExceptionParser> ProtonJExceptionParserConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> ProtonJExceptionParserConstructionContexts = new java.util.ArrayList<>();

    @org.junit.Before
    public void initializeMocks() throws Exception
    {
        mockEvent = mock(Event.class, RETURNS_DEEP_STUBS);
        mockProtonJExceptionParser = mock(ProtonJExceptionParser.class, RETURNS_DEEP_STUBS);
        ProtonJExceptionParserConstruction = mockConstruction(ProtonJExceptionParser.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockProtonJExceptionParser)), (mock, context) -> ProtonJExceptionParserConstructionContexts.add(context));
    }

    @org.junit.After
    public void closeMocks() throws Throwable
    {
        try
        {
        }
        finally
        {
            if (ProtonJExceptionParserConstruction != null) ProtonJExceptionParserConstruction.close();
        }
    }

    Event mockEvent;

    ProtonJExceptionParser mockProtonJExceptionParser;

    @Test
    public void onTransportErrorParsesError() throws Exception
    {
        doReturn("amqp:io").when(mockProtonJExceptionParser).getError();

        ErrorLoggingBaseHandler errorLoggingBaseHandler = new ErrorLoggingBaseHandler();
        errorLoggingBaseHandler.onTransportError(mockEvent);
        org.junit.Assert.assertEquals(mockEvent, ProtonJExceptionParserConstructionContexts.get(0).arguments().get(0));
        verify(mockProtonJExceptionParser, atLeastOnce()).getError();
    }
}
