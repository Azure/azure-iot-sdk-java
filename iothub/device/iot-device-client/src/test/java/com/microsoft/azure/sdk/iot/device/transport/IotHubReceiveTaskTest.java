// Copyright (c) Microsoft. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

package com.microsoft.azure.sdk.iot.device.transport;

import com.microsoft.azure.sdk.iot.device.IotHubClientProtocol;
import com.microsoft.azure.sdk.iot.device.exceptions.IotHubClientException;
import org.junit.Test;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.concurrent.Semaphore;

/** Unit tests for IotHubReceiveTask. */
public class IotHubReceiveTaskTest
{
    IotHubTransport mockTransport = mock(IotHubTransport.class);

    // Tests_SRS_IOTHUBRECEIVETASK_11_001: [The constructor shall save the transport.]
    // Tests_SRS_IOTHUBRECEIVETASK_11_002: [The function shall poll an IoT Hub for messages, invoke the message callback if one exists, and return one of COMPLETE, ABANDON, or REJECT to the IoT Hub.]
    @Test
    public void runReceivesAllMessages() throws IotHubClientException, TransportException
    {
        final Semaphore receiveThreadSemaphore = new Semaphore(1);
        when(mockTransport.getReceiveThreadSemaphore()).thenReturn(receiveThreadSemaphore);
        when(mockTransport.hasReceivedMessagesToHandle()).thenReturn(true);
        when(mockTransport.getProtocol()).thenReturn(IotHubClientProtocol.AMQPS);
        IotHubReceiveTask receiveTask = new IotHubReceiveTask(mockTransport, true, null, null);

        // act
        receiveTask.run();

        verify(mockTransport, atLeastOnce()).handleMessage();
    }

    @Test
    public void runReceivesAllMessagesHTTP()
    {
        when(mockTransport.getProtocol()).thenReturn(IotHubClientProtocol.HTTPS);

        IotHubReceiveTask receiveTask = new IotHubReceiveTask(mockTransport, true, null, null);

        // act
        receiveTask.run();

        verify(mockTransport, times(0)).hasReceivedMessagesToHandle();
    }

    // Tests_SRS_IOTHUBRECEIVETASK_11_004: [The function shall not crash because of an IOException thrown by the transport.]
    @Test
    public void runDoesNotCrashFromIoException() throws IOException, URISyntaxException, IotHubClientException, TransportException
    {
        doAnswer(invocation -> { throw new IOException(); }).when(mockTransport).handleMessage();

        IotHubReceiveTask receiveTask = new IotHubReceiveTask(mockTransport, true, null, null);
        receiveTask.run();
    }

    // Tests_SRS_IOTHUBRECEIVETASK_11_005: [The function shall not crash because of any error or exception thrown by the transport.]
    @Test
    public void runDoesNotCrashFromThrowable() throws IOException, URISyntaxException, IotHubClientException, TransportException
    {
        doAnswer(invocation -> { throw new Throwable("Test if the receive task does not crash."); }).when(mockTransport).handleMessage();

        IotHubReceiveTask receiveTask = new IotHubReceiveTask(mockTransport, true, null, null);
        receiveTask.run();
    }
}
