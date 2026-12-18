// Copyright (c) Microsoft. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

package com.microsoft.azure.sdk.iot.device;

import com.microsoft.azure.sdk.iot.device.exceptions.IotHubClientException;
import com.microsoft.azure.sdk.iot.device.transport.*;
import org.junit.Test;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.After;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import static org.mockito.Mockito.*;
import static org.mockito.AdditionalAnswers.delegatesTo;
import com.microsoft.azure.sdk.iot.test.TestReflection;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

/**
 * Unit tests for DeviceIO.
 * Coverage :
 * 100% method,
 * 97% line
 */

public class DeviceIOTest
{
    private MockedConstruction<IotHubTransport> constructedIotHubTransport;
    private final List<List<?>> argumentsIotHubTransport = new ArrayList<>();
    private MockedConstruction<IotHubSendTask> constructedIotHubSendTask;
    private final List<List<?>> argumentsIotHubSendTask = new ArrayList<>();
    private MockedConstruction<IotHubReceiveTask> constructedIotHubReceiveTask;
    private final List<List<?>> argumentsIotHubReceiveTask = new ArrayList<>();
    private MockedStatic<Executors> staticExecutors;

    @Before
    public void setUpMockito() throws Exception
    {
        constructedIotHubTransport = mockConstruction(IotHubTransport.class, withSettings().defaultAnswer(delegatesTo(mockedTransport)), (mock, context) -> argumentsIotHubTransport.add(context.arguments()));
        constructedIotHubSendTask = mockConstruction(IotHubSendTask.class, withSettings().defaultAnswer(delegatesTo(mockIotHubSendTask)), (mock, context) -> argumentsIotHubSendTask.add(context.arguments()));
        constructedIotHubReceiveTask = mockConstruction(IotHubReceiveTask.class, withSettings().defaultAnswer(delegatesTo(mockIotHubReceiveTask)), (mock, context) -> argumentsIotHubReceiveTask.add(context.arguments()));
        staticExecutors = mockStatic(Executors.class);
        staticExecutors.when(() -> Executors.newScheduledThreadPool(anyInt())).thenReturn(mockScheduler);
    }

    @After
    public void tearDownMockito()
    {
        staticExecutors.closeOnDemand();
        constructedIotHubReceiveTask.closeOnDemand();
        constructedIotHubSendTask.closeOnDemand();
        constructedIotHubTransport.closeOnDemand();
    }

    IotHubSendTask mockIotHubSendTask = mock(IotHubSendTask.class);

    IotHubReceiveTask mockIotHubReceiveTask = mock(IotHubReceiveTask.class);

    IotHubTransport mockedTransport = mock(IotHubTransport.class);

    ClientConfiguration mockConfig = mock(ClientConfiguration.class);

    Executors mockExecutors = mock(Executors.class);

    ScheduledExecutorService mockScheduler = mock(ScheduledExecutorService.class);

    private final static Collection<ClientConfiguration> configs = new ArrayList<>();

    MessageSentCallback mockedMessageSentCallback = mock(MessageSentCallback.class);

    private final static long SEND_PERIOD_MILLIS = 10L;
    private final static long RECEIVE_PERIOD_MILLIS_AMQPS = 10L;
    private final static long RECEIVE_PERIOD_MILLIS_HTTPS = 25*60*1000; /*25 minutes*/

    private DeviceIO newDeviceIO()
    {

        final DeviceIO deviceIO = TestReflection.newInstance("com.microsoft.azure.sdk.iot.device.DeviceIO",
                new Class[] {ClientConfiguration.class},
                mockConfig);

        assertEquals("DISCONNECTED", TestReflection.getField(deviceIO, "state").toString());
        assertEquals(Arrays.asList(mockConfig, deviceIO, false), argumentsIotHubTransport.get(0));

        return deviceIO;
    }

    private void openDeviceIO(
            final Object deviceIO,
            final IotHubTransport transport,
            final Executors executors,
            final ScheduledExecutorService scheduledExecutorService) throws IOException
    {
        TestReflection.invoke(deviceIO, "open", false);
    }

    /* Tests_SRS_DEVICE_IO_21_001: [The constructor shall store the provided protocol and config information.] */
    /* Tests_SRS_DEVICE_IO_21_003: [The constructor shall initialize the IoT Hub transport that uses the `protocol` specified.] */
    /* Tests_SRS_DEVICE_IO_21_006: [The constructor shall set the `state` as `CLOSED`.] */
    /* Tests_SRS_DEVICE_IO_21_037: [The constructor shall initialize the `sendPeriodInMilliseconds` with default value of 10 milliseconds.] */
    /* Tests_SRS_DEVICE_IO_21_038: [The constructor shall initialize the `receivePeriodInMilliseconds` with default value of each protocol.] */
    @Test
    public void constructorAmqpSuccess()
    {
        // arrange
        final IotHubClientProtocol protocol = IotHubClientProtocol.AMQPS;
        when(mockConfig.getProtocol()).thenReturn(protocol);

        // act
        Object deviceIO = TestReflection.newInstance("com.microsoft.azure.sdk.iot.device.DeviceIO",
                new Class[] {ClientConfiguration.class},
                mockConfig);

        // assert
        assertEquals("DISCONNECTED", TestReflection.getField(deviceIO, "state").toString());
    }

    /* Tests_SRS_DEVICE_IO_21_003: [The constructor shall initialize the IoT Hub transport that uses the `protocol` specified.] */
    @Test
    public void constructorMqttSuccess()
    {
        ClientConfiguration mockConfig = mock(ClientConfiguration.class);
        // arrange
        final IotHubClientProtocol protocol = IotHubClientProtocol.MQTT;

        // act
        Object deviceIO = TestReflection.newInstance("com.microsoft.azure.sdk.iot.device.DeviceIO",
                new Class[] {ClientConfiguration.class},
                mockConfig);

        // assert
        assertEquals("DISCONNECTED", TestReflection.getField(deviceIO, "state").toString());
    }

    /* Tests_SRS_DEVICE_IO_21_003: [The constructor shall initialize the IoT Hub transport that uses the `protocol` specified.] */
    @Test
    public void constructorHttpSuccess()
    {
        // arrange
        DeviceIO deviceIO = TestReflection.newInstance("com.microsoft.azure.sdk.iot.device.DeviceIO",
                new Class[] {ClientConfiguration.class},
                mockConfig);

        // assert
        assertEquals("DISCONNECTED", TestReflection.getField(deviceIO, "state").toString());
    }

    /* Tests_SRS_DEVICE_IO_21_012: [The open shall open the transport to communicate with an IoT Hub.] */
    /* Tests_SRS_DEVICE_IO_21_013: [The open shall schedule send tasks to run every SEND_PERIOD_MILLIS milliseconds.] */
    /* Tests_SRS_DEVICE_IO_21_014: [The open shall schedule receive tasks to run every RECEIVE_PERIOD_MILLIS milliseconds.] */
    /* Tests_SRS_DEVICE_IO_21_016: [The open shall set the `state` as `CONNECTED`.] */
    @Test
    public void openSuccess() throws TransportException, IOException, IotHubClientException
    {
        // arrange
        final Object deviceIO = newDeviceIO();

        // act
        TestReflection.invoke(deviceIO, "open", false);

        // assert
        verify(mockedTransport).open(false);
    }

    /* Tests_SRS_DEVICE_IO_21_019: [The close shall close the transport.] */
    @Test
    public void closeClosesTransportSuccess() throws IOException, IotHubClientException
    {
        // arrange
        final Object deviceIO = newDeviceIO();
        openDeviceIO(deviceIO, mockedTransport, mockExecutors, mockScheduler);
        TestReflection.setField(deviceIO, "state", IotHubConnectionStatus.CONNECTED);

        // act
        TestReflection.invoke(deviceIO, "close");

        // assert
        verify(mockedTransport).close(IotHubConnectionStatusChangeReason.CLIENT_CLOSE, null);
    }

    /* Tests_SRS_DEVICE_IO_21_021: [The close shall set the `state` as `CLOSE`.] */
    @Test
    public void closeDoesNothingOnClosedClientSuccess()
            throws IOException
    {
        // arrange
        final Object deviceIO = newDeviceIO();
        openDeviceIO(deviceIO, mockedTransport, mockExecutors, mockScheduler);
        TestReflection.invoke(deviceIO, "close");
        assertEquals("DISCONNECTED", TestReflection.getField(deviceIO, "state").toString());

        // act
        TestReflection.invoke(deviceIO, "close");

        // assert
        assertEquals("DISCONNECTED", TestReflection.getField(deviceIO, "state").toString());
    }

    /* Tests_SRS_DEVICE_IO_21_021: [The close shall set the `state` as `CLOSE`.] */
    @Test
    public void closeChangeStateToClosedSuccess()
            throws URISyntaxException, IOException
    {
        // arrange
        final Object deviceIO = newDeviceIO();
        openDeviceIO(deviceIO, mockedTransport, mockExecutors, mockScheduler);
        TestReflection.setField(deviceIO, "state", IotHubConnectionStatus.CONNECTED);
        // act
        TestReflection.invoke(deviceIO, "close");

        // assert
        assertEquals("DISCONNECTED", TestReflection.getField(deviceIO, "state").toString());
    }

    // Tests_SRS_DEVICE_IO_12_009: [THe function shall call close().]
    @Test
    public void multiplexCloseCallClose() throws IOException
    {
        DeviceIO deviceIO = spy(newDeviceIO());
        openDeviceIO(deviceIO, mockedTransport, mockExecutors, mockScheduler);

        deviceIO.close();

        verify(deviceIO).close();
        assertEquals("DISCONNECTED", TestReflection.getField(deviceIO, "state").toString());
    }

    /* Tests_SRS_DEVICE_IO_21_022: [The sendEventAsync shall add the message, with its associated callback and callback context, to the transport.] */
    // Tests_SRS_DEVICE_IO_12_001: [The function shall set the deviceId on the message if the deviceId parameter is not null.]
    @Test
    public void sendEventAsyncAddsMessageToTransportSuccess()
            throws IOException
    {
        Message mockMsg = mock(Message.class);
        MessageSentCallback mockCallback = mock(MessageSentCallback.class);
        // arrange
        final DeviceIO deviceIO = newDeviceIO();
        openDeviceIO(deviceIO, mockedTransport, mockExecutors, mockScheduler);
        ConnectionStatusChangeContext context = new ConnectionStatusChangeContext(IotHubConnectionStatus.CONNECTED, IotHubConnectionStatus.DISCONNECTED, IotHubConnectionStatusChangeReason.CONNECTION_OK, new Exception(), new Object());
        TestReflection.invoke(deviceIO, "onStatusChanged", context);

        // act
        TestReflection.invoke(deviceIO, "sendEventAsync",
                new Class[] {Message.class, MessageSentCallback.class, Object.class, String.class},
                mockMsg, mockCallback, context, "someDeviceId");

        // assert
        verify(mockMsg).setConnectionDeviceId("someDeviceId");
        verify(mockedTransport).addMessage(eq(mockMsg), eq(mockCallback), eq(context), anyString());
    }

    /* Tests_SRS_DEVICE_IO_21_023: [If the message given is null, the sendEventAsync shall throw an IllegalArgumentException.] */
    @Test (expected = IllegalArgumentException.class)
    public void sendEventAsyncRejectsNullMessageThrows()
            throws IOException
    {
        MessageSentCallback mockCallback = mock(MessageSentCallback.class);
        // arrange
        final Map<String, Object> context = new HashMap<>();
        final Object deviceIO = newDeviceIO();
        openDeviceIO(deviceIO, mockedTransport, mockExecutors, mockScheduler);

        TestReflection.setField(deviceIO, "state", IotHubConnectionStatus.CONNECTED);

        // act
        TestReflection.invoke(deviceIO, "sendEventAsync",
                new Class[] {Message.class, MessageSentCallback.class, Object.class, String.class},
                null, mockCallback, context, mockConfig.getDeviceId());
    }

    /* Tests_SRS_DEVICE_IO_21_024: [If the client is closed, the sendEventAsync shall throw an IllegalStateException.] */
    @Test (expected = IllegalStateException.class)
    public void sendEventAsyncClientNotOpenedThrows()
    {
        Message mockMsg = mock(Message.class);
        MessageSentCallback mockCallback = mock(MessageSentCallback.class);
        // arrange
        final Map<String, Object> context = new HashMap<>();
        final Object deviceIO = newDeviceIO();

        // act
        TestReflection.invoke(deviceIO, "sendEventAsync",
                new Class[] {Message.class, MessageSentCallback.class, Object.class, String.class},
                mockMsg, mockCallback, context, mockConfig.getDeviceId());
    }

    /* Tests_SRS_DEVICE_IO_21_024: [If the client is closed, the sendEventAsync shall throw an IllegalStateException.] */
    @Test (expected = IllegalStateException.class)
    public void sendEventAsyncClientAlreadyClosedThrows()
            throws IOException
    {
        Message mockMsg = mock(Message.class);
        MessageSentCallback mockCallback = mock(MessageSentCallback.class);
        // arrange
        final Map<String, Object> context = new HashMap<>();
        final Object deviceIO = newDeviceIO();
        openDeviceIO(deviceIO, mockedTransport, mockExecutors, mockScheduler);
        TestReflection.invoke(deviceIO, "close");
        assertEquals("DISCONNECTED", TestReflection.getField(deviceIO, "state").toString());

        // act
        TestReflection.invoke(deviceIO, "sendEventAsync", new Class[] {Message.class, MessageSentCallback.class, Object.class, String.class}, mockMsg, mockCallback, context, mockConfig.getDeviceId());
    }

    @Test
    public void getProtocolSuccess()
    {
        final IotHubClientProtocol protocol = IotHubClientProtocol.AMQPS_WS;
        final DeviceIO deviceIO = newDeviceIO();
        TestReflection.setField(deviceIO, "transport", mockedTransport);

        when(mockedTransport.getProtocol()).thenReturn(protocol);

        assertEquals(protocol, deviceIO.getProtocol());

        verify(mockedTransport, atLeastOnce()).getProtocol();
    }

    /* Tests_SRS_DEVICE_IO_21_027: [The setReceivePeriodInMilliseconds shall store the new receive period in milliseconds.] */
    @Test
    public void setReceivePeriodInMillisecondsSuccess()
            throws URISyntaxException, IOException
    {
        // arrange
        final Object deviceIO = newDeviceIO();

        // act
        TestReflection.invoke(deviceIO, "setReceivePeriodInMilliseconds",  20L);

        // assert
        assertEquals(20L, (long) TestReflection.getField(deviceIO, "receivePeriodInMilliseconds"));
    }

     /* Tests_SRS_DEVICE_IO_21_028: [If the task scheduler already exists, the setReceivePeriodInMilliseconds shall change the `scheduleAtFixedRate` for the receiveTask to the new value.] */
    @Test
    public void setReceivePeriodInMillisecondsTransportOpenedSuccess()
            throws URISyntaxException, IOException, InterruptedException
    {
        // arrange
        final long interval = 1234L;
        final long lastInterval = 4321L;
        final Object deviceIO = newDeviceIO();
        TestReflection.invoke(deviceIO, "setReceivePeriodInMilliseconds",  lastInterval);
        assertEquals(lastInterval, (long) TestReflection.getField(deviceIO, "receivePeriodInMilliseconds"));

        // act
        TestReflection.invoke(deviceIO, "setReceivePeriodInMilliseconds",  interval);

        // assert
        assertEquals(interval, (long) TestReflection.getField(deviceIO, "receivePeriodInMilliseconds"));
    }

    /* Tests_SRS_DEVICE_IO_21_030: [If the the provided interval is zero or negative, the setReceivePeriodInMilliseconds shall throw IllegalArgumentException.] */
    @Test (expected = IllegalArgumentException.class)
    public void setReceivePeriodInMillisecondsZeroIntervalThrows()
            throws URISyntaxException, IOException, InterruptedException
    {
        // arrange
        final Object deviceIO = newDeviceIO();

        // act
        TestReflection.invoke(deviceIO, "setReceivePeriodInMilliseconds",  0L);
    }

    /* Tests_SRS_DEVICE_IO_21_030: [If the the provided interval is zero or negative, the setReceivePeriodInMilliseconds shall throw IllegalArgumentException.] */
    @Test (expected = IllegalArgumentException.class)
    public void setReceivePeriodInMillisecondsNegativeIntervalThrows()
            throws URISyntaxException, IOException, InterruptedException
    {
        IotHubTransport mockedTransport = mock(IotHubTransport.class);
        ClientConfiguration mockConfig = mock(ClientConfiguration.class);
        // arrange
        final Object deviceIO = newDeviceIO();

        // act
        TestReflection.invoke(deviceIO, "setReceivePeriodInMilliseconds",  -10L);
    }

    /* Tests_SRS_DEVICE_IO_21_033: [The setSendPeriodInMilliseconds shall store the new send period in milliseconds.] */
    @Test
    public void setSendPeriodInMillisecondsSuccess()
            throws URISyntaxException, IOException
    {
        // arrange
        final Object deviceIO = newDeviceIO();

        // act
        TestReflection.invoke(deviceIO, "setSendPeriodInMilliseconds",  20L);

        // assert
        assertEquals(20L, (long) TestReflection.getField(deviceIO, "sendPeriodInMilliseconds"));
    }

    /* Tests_SRS_DEVICE_IO_21_034: [If the task scheduler already exists, the setSendPeriodInMilliseconds shall change the `scheduleAtFixedRate` for the sendTask to the new value.] */
    @Test
    public void setSendPeriodInMillisecondsTransportOpenedSuccess()
            throws URISyntaxException, IOException, InterruptedException
    {
        // arrange
        final long interval = 1234L;
        final long lastInterval = 4321L;
        final Object deviceIO = newDeviceIO();
        TestReflection.invoke(deviceIO, "setSendPeriodInMilliseconds",  lastInterval);

        TestReflection.invoke(deviceIO, "open", false);
        assertEquals(lastInterval, (long) TestReflection.getField(deviceIO, "sendPeriodInMilliseconds"));

        // act
        TestReflection.invoke(deviceIO, "setSendPeriodInMilliseconds",  interval);

        // assert
        assertEquals(interval, (long) TestReflection.getField(deviceIO, "sendPeriodInMilliseconds"));
    }

    /* Tests_SRS_DEVICE_IO_21_036: [If the the provided interval is zero or negative, the setSendPeriodInMilliseconds shall throw IllegalArgumentException.] */
    @Test (expected = IllegalArgumentException.class)
    public void setSendPeriodInMillisecondsZeroIntervalThrows()
            throws URISyntaxException, IOException, InterruptedException
    {
        // arrange
        final Object deviceIO = newDeviceIO();

        // act
        TestReflection.invoke(deviceIO, "setSendPeriodInMilliseconds",  0L);
    }

    /* Tests_SRS_DEVICE_IO_21_036: [If the the provided interval is zero or negative, the setSendPeriodInMilliseconds shall throw IllegalArgumentException.] */
    @Test (expected = IllegalArgumentException.class)
    public void setSendPeriodInMillisecondsNegativeIntervalThrows()
            throws URISyntaxException, IOException, InterruptedException
    {
        // arrange
        final Object deviceIO = newDeviceIO();

        // act
        TestReflection.invoke(deviceIO, "setSendPeriodInMilliseconds",  -10L);
    }

    /* Tests_SRS_DEVICE_IO_21_031: [The isOpen shall return the connection state, true if connection is open, false if it is closed.] */
    @Test
    public void isOpenOpenedSuccess()
            throws URISyntaxException, IOException
    {
        // arrange
        final DeviceIO deviceIO = newDeviceIO();
        openDeviceIO(deviceIO, mockedTransport, mockExecutors, mockScheduler);
        ConnectionStatusChangeContext context = new ConnectionStatusChangeContext(IotHubConnectionStatus.CONNECTED, IotHubConnectionStatus.DISCONNECTED, IotHubConnectionStatusChangeReason.CONNECTION_OK, new Exception(), new Object());
        TestReflection.invoke(deviceIO, "onStatusChanged", context);

        // act
        boolean isOpen = TestReflection.invoke(deviceIO, "isOpen" );

        // assert
        assertTrue(isOpen);
    }

    /* Tests_SRS_DEVICE_IO_21_031: [The isOpen shall return the connection state, true if connection is open, false if it is closed.] */
    @Test
    public void isOpenClosedSuccess()
            throws URISyntaxException, IOException
    {
        // arrange
        final Object deviceIO = newDeviceIO();

        // act
        boolean isOpen = TestReflection.invoke(deviceIO, "isOpen" );

        // assert
        assertFalse(isOpen);
    }

    @Test
    public void isOpenWhenReconnecting()
            throws IOException
    {
        // arrange
        final DeviceIO deviceIO = newDeviceIO();
        openDeviceIO(deviceIO, mockedTransport, mockExecutors, mockScheduler);

        ConnectionStatusChangeContext context = new ConnectionStatusChangeContext(IotHubConnectionStatus.DISCONNECTED_RETRYING, IotHubConnectionStatus.DISCONNECTED, IotHubConnectionStatusChangeReason.CONNECTION_OK, new Exception(), new Object());
        TestReflection.invoke(deviceIO, "onStatusChanged", context);

        // act
        boolean isOpen = TestReflection.invoke(deviceIO, "isOpen");

        // assert
        assertTrue(isOpen);
    }

    @Test
    public void receiverThreadPoolsIsClosedOnDisconnection() throws IOException
    {
        // arrange
        final DeviceIO deviceIO = newDeviceIO();
        TestReflection.setField(deviceIO, "state", IotHubConnectionStatus.CONNECTED);
        TestReflection.setField(deviceIO, "receiveTaskScheduler", mockScheduler);

        // act
        ConnectionStatusChangeContext context = new ConnectionStatusChangeContext(IotHubConnectionStatus.DISCONNECTED_RETRYING, IotHubConnectionStatus.DISCONNECTED, IotHubConnectionStatusChangeReason.CONNECTION_OK, new Exception(), new Object());
        TestReflection.invoke(deviceIO, "onStatusChanged", context);

        // assert
        verify(mockScheduler).shutdownNow();
    }

    @Test
    public void senderThreadPoolsIsClosedOnDisconnection() throws IOException
    {
        // arrange
        final DeviceIO deviceIO = newDeviceIO();
        TestReflection.setField(deviceIO, "state", IotHubConnectionStatus.CONNECTED);
        TestReflection.setField(deviceIO, "sendTaskScheduler", mockScheduler);

        // act
        ConnectionStatusChangeContext context = new ConnectionStatusChangeContext(IotHubConnectionStatus.DISCONNECTED_RETRYING, IotHubConnectionStatus.DISCONNECTED, IotHubConnectionStatusChangeReason.CONNECTION_OK, new Exception(), new Object());
        TestReflection.invoke(deviceIO, "onStatusChanged", context);

        // assert
        verify(mockScheduler).shutdownNow();
    }

    @Test
    public void receiverThreadPoolsIsClosedBeforeOpeningIfAlreadyOpen() throws IOException
    {
        // arrange
        final DeviceIO deviceIO = newDeviceIO();
        TestReflection.setField(deviceIO, "state", IotHubConnectionStatus.DISCONNECTED);
        TestReflection.setField(deviceIO, "receiveTaskScheduler", mockScheduler);

        // act
        ConnectionStatusChangeContext context = new ConnectionStatusChangeContext(IotHubConnectionStatus.CONNECTED, IotHubConnectionStatus.DISCONNECTED, IotHubConnectionStatusChangeReason.CONNECTION_OK, new Exception(), new Object());
        TestReflection.invoke(deviceIO, "onStatusChanged", context);

        // assert
        verify(mockScheduler).shutdownNow();
        verify(mockScheduler, atLeastOnce()).scheduleWithFixedDelay((Runnable) any(), anyLong(), anyLong(), (TimeUnit) any());
    }

    @Test
    public void senderThreadPoolsIsClosedBeforeOpeningIfAlreadyOpen() throws IOException
    {
        // arrange
        final DeviceIO deviceIO = newDeviceIO();
        TestReflection.setField(deviceIO, "state", IotHubConnectionStatus.DISCONNECTED);
        TestReflection.setField(deviceIO, "sendTaskScheduler", mockScheduler);

        // act
        ConnectionStatusChangeContext context = new ConnectionStatusChangeContext(IotHubConnectionStatus.CONNECTED, IotHubConnectionStatus.DISCONNECTED, IotHubConnectionStatusChangeReason.CONNECTION_OK, new Exception(), new Object());
        TestReflection.invoke(deviceIO, "onStatusChanged", context);

        // assert
        verify(mockScheduler).shutdownNow();
        verify(mockScheduler, atLeastOnce()).scheduleWithFixedDelay((Runnable) any(), anyLong(), anyLong(), (TimeUnit) any());
    }
}
