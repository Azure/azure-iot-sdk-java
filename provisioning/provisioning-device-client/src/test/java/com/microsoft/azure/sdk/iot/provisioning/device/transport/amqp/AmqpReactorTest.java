/*
 *  Copyright (c) Microsoft. All rights reserved.
 *  Licensed under the MIT license. See LICENSE file in the project root for full license information.
 */

package com.microsoft.azure.sdk.iot.provisioning.device.transport.amqp;

import com.microsoft.azure.sdk.iot.test.TestReflection;
import static org.mockito.Mockito.*;

import org.apache.qpid.proton.reactor.Reactor;
import org.junit.Test;
/** Unit tests for AmqpConnection.
 * Coverage : 100% method, 100% line */
public class AmqpReactorTest
{
    private final java.util.List<org.junit.function.ThrowingRunnable> mockChecks = new java.util.ArrayList<>();

    @org.junit.Before
    public void initializeMocks() throws Exception
    {
        mockedReactor = mock(Reactor.class, RETURNS_DEEP_STUBS);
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

        }
    }

    private Reactor mockedReactor;

    @Test
    public void amqpReactorConstructorSucceeds() throws Exception
    {
        new AmqpReactor(mockedReactor);
    }

    @Test
    public void amqpReactorNullReactorConstructorSucceeds() throws Exception
    {
        new AmqpReactor(null);
    }

    @Test
    public void amqpReactorRun() throws Exception
    {
        AmqpReactor amqpReactor = new AmqpReactor(mockedReactor);

        mockChecks.add(() -> verify(mockedReactor, times(1)).setTimeout(anyLong()));
        mockChecks.add(() -> verify(mockedReactor, times(1)).start());
        doReturn(false).when(mockedReactor).process();
        mockChecks.add(() -> verify(mockedReactor, times(1)).stop());
        mockChecks.add(() -> verify(mockedReactor, times(2)).process());
        mockChecks.add(() -> verify(mockedReactor, times(1)).free());

        amqpReactor.run();
    }

}
