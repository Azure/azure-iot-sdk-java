// Copyright (c) Microsoft. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

package com.microsoft.azure.sdk.iot.device.transport;

import org.junit.Test;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.util.concurrent.Semaphore;

/** Unit tests for IotHubSendTask. */
public class IotHubSendTaskTest
{
    IotHubTransport mockTransport = mock(IotHubTransport.class);

    // Tests_SRS_IOTHUBSENDTASK_11_001: [The constructor shall save the transport.]
    // Tests_SRS_IOTHUBSENDTASK_11_002: [The function shall send all messages on the transport queue.]
    @Test
    public void runSendsAllMessages()
    {
        final Semaphore sendThreadSemaphore = new Semaphore(1);
        when(mockTransport.getSendThreadSemaphore()).thenReturn(sendThreadSemaphore);
        when(mockTransport.hasMessagesToSend()).thenReturn(true);

        IotHubSendTask sendTask = new IotHubSendTask(mockTransport, true, null, null);
        sendTask.run();

        verify(mockTransport, atLeastOnce()).sendMessages();
    }

    @Test
    public void runInvokesAllCallbacks()
    {
        final Semaphore sendThreadSemaphore = new Semaphore(1);
        when(mockTransport.getSendThreadSemaphore()).thenReturn(sendThreadSemaphore);
        when(mockTransport.hasMessagesToSend()).thenReturn(false);
        when(mockTransport.hasCallbacksToExecute()).thenReturn(true);

        IotHubSendTask sendTask = new IotHubSendTask(mockTransport, true, null, null);
        sendTask.run();

        verify(mockTransport, atLeastOnce()).sendMessages();
    }

    // Tests_SRS_IOTHUBSENDTASK_11_005: [The function shall not crash because of an IOException thrown by the transport.]
    @Test
    public void runDoesNotCrashFromIoException()
    {
        doAnswer(invocation -> { throw new IOException(); }).when(mockTransport).sendMessages();

        IotHubSendTask sendTask = new IotHubSendTask(mockTransport, true, null, null);
        sendTask.run();
    }

    // Tests_SRS_IOTHUBSENDTASK_11_008: [The function shall not crash because of any error or exception thrown by the transport.]
    @Test
    public void runDoesNotCrashFromThrowable()
    {
        doAnswer(invocation -> { throw new Throwable("Test that send does not crash."); }).when(mockTransport).sendMessages();

        IotHubSendTask sendTask = new IotHubSendTask(mockTransport, true, null, null);
        sendTask.run();
    }
}
