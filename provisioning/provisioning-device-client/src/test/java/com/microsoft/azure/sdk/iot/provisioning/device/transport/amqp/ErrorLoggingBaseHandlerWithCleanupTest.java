/*
*  Copyright (c) Microsoft. All rights reserved.
*  Licensed under the MIT license. See LICENSE file in the project root for full license information.
*/

package com.microsoft.azure.sdk.iot.provisioning.device.transport.amqp;

import com.microsoft.azure.sdk.iot.test.TestReflection;
import static org.mockito.Mockito.*;

import org.apache.qpid.proton.engine.Connection;
import org.apache.qpid.proton.engine.EndpointState;
import org.apache.qpid.proton.engine.Event;
import org.apache.qpid.proton.engine.Link;
import org.apache.qpid.proton.engine.Session;
import org.apache.qpid.proton.reactor.Reactor;
import org.junit.Test;

public class ErrorLoggingBaseHandlerWithCleanupTest
{
    private final java.util.List<org.junit.function.ThrowingRunnable> mockChecks = new java.util.ArrayList<>();

    @org.junit.Before
    public void initializeMocks() throws Exception
    {
        mockEvent = mock(Event.class, RETURNS_DEEP_STUBS);
        mockReactor = mock(Reactor.class, RETURNS_DEEP_STUBS);
        mockConnection = mock(Connection.class, RETURNS_DEEP_STUBS);
        mockSession = mock(Session.class, RETURNS_DEEP_STUBS);
        mockLink = mock(Link.class, RETURNS_DEEP_STUBS);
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

    Event mockEvent;
    Reactor mockReactor;
    Connection mockConnection;
    Session mockSession;
    Link mockLink;

    @Test
    public void onConnectionLocalCloseStopsReactorIfConnectionClosedRemotely() throws Exception
    {
        doReturn(mockConnection).when(mockEvent).getConnection();
        doReturn(EndpointState.CLOSED).when(mockConnection).getRemoteState();
        doReturn(mockReactor).when(mockEvent).getReactor();
        mockChecks.add(() -> verify(mockReactor, times(1)).stop());

        ErrorLoggingBaseHandlerWithCleanup handler = new ErrorLoggingBaseHandlerWithCleanup();
        handler.onConnectionLocalClose(mockEvent);
    }

    @Test
    public void onConnectionLocalCloseStopsReactorIfConnectionOpenRemotely() throws Exception
    {
        doReturn(mockConnection).when(mockEvent).getConnection();
        doReturn(EndpointState.ACTIVE).when(mockConnection).getRemoteState();
        doReturn(mockReactor).when(mockEvent).getReactor();
        mockChecks.add(() -> verify(mockReactor, times(0)).stop());

        ErrorLoggingBaseHandlerWithCleanup handler = new ErrorLoggingBaseHandlerWithCleanup();
        handler.onConnectionLocalClose(mockEvent);
    }

    @Test
    public void onConnectionRemoteCloseStopsReactorIfConnectionLocallyClosed() throws Exception
    {
        doReturn(mockConnection).when(mockEvent).getConnection();
        doReturn(EndpointState.CLOSED).when(mockConnection).getLocalState();
        doReturn(mockReactor).when(mockEvent).getReactor();
        mockChecks.add(() -> verify(mockReactor, times(1)).stop());
        mockChecks.add(() -> verify(mockConnection, times(0)).close());

        ErrorLoggingBaseHandlerWithCleanup handler = new ErrorLoggingBaseHandlerWithCleanup();
        handler.onConnectionRemoteClose(mockEvent);
    }

    //Expect the handler to close the connection locally, but not the reactor yet
    @Test
    public void onConnectionRemoteCloseIfConnectionLocallyOpen() throws Exception
    {
        doReturn(mockConnection).when(mockEvent).getConnection();
        doReturn(EndpointState.ACTIVE).when(mockConnection).getLocalState();
        doReturn(mockReactor).when(mockEvent).getReactor();
        mockChecks.add(() -> verify(mockReactor, times(0)).stop());
        mockChecks.add(() -> verify(mockConnection, times(1)).close());

        ErrorLoggingBaseHandlerWithCleanup handler = new ErrorLoggingBaseHandlerWithCleanup();
        handler.onConnectionRemoteClose(mockEvent);
    }

    @Test
    public void onLinkLocalCloseClosesLocalSession() throws Exception
    {
        doReturn(mockSession).when(mockEvent).getSession();
        mockChecks.add(() -> verify(mockSession, times(1)).close());

        ErrorLoggingBaseHandlerWithCleanup handler = new ErrorLoggingBaseHandlerWithCleanup();
        handler.onLinkLocalClose(mockEvent);
    }

    @Test
    public void onSessionLocalCloseClosesLocalConnection() throws Exception
    {
        doReturn(mockConnection).when(mockEvent).getConnection();
        mockChecks.add(() -> verify(mockConnection, times(1)).close());

        ErrorLoggingBaseHandlerWithCleanup handler = new ErrorLoggingBaseHandlerWithCleanup();
        handler.onSessionLocalClose(mockEvent);
    }

    @Test
    public void onLinkRemoteCloseClosesLocalLink() throws Exception
    {
        doReturn(mockLink).when(mockEvent).getLink();
        doReturn(EndpointState.ACTIVE).when(mockLink).getLocalState();
        mockChecks.add(() -> verify(mockLink, times(1)).close());

        ErrorLoggingBaseHandlerWithCleanup handler = new ErrorLoggingBaseHandlerWithCleanup();
        handler.onLinkRemoteClose(mockEvent);
    }

    @Test
    public void onLinkRemoteCloseDoesNotCloseLocalLinkIfNotLocallyOpen() throws Exception
    {
        doReturn(mockLink).when(mockEvent).getLink();
        doReturn(EndpointState.CLOSED).when(mockLink).getLocalState();
        mockChecks.add(() -> verify(mockLink, times(0)).close());

        ErrorLoggingBaseHandlerWithCleanup handler = new ErrorLoggingBaseHandlerWithCleanup();
        handler.onLinkRemoteClose(mockEvent);
    }

    @Test
    public void onSessionRemoteCloseClosesLocalSession() throws Exception
    {
        doReturn(mockSession).when(mockEvent).getSession();
        doReturn(EndpointState.ACTIVE).when(mockSession).getLocalState();
        mockChecks.add(() -> verify(mockSession, times(1)).close());

        ErrorLoggingBaseHandlerWithCleanup handler = new ErrorLoggingBaseHandlerWithCleanup();
        handler.onSessionRemoteClose(mockEvent);
    }

    @Test
    public void onSessionRemoteCloseDoesNotCloseLocalSessionIfNotLocallyOpen() throws Exception
    {
        doReturn(mockSession).when(mockEvent).getSession();
        doReturn(EndpointState.CLOSED).when(mockSession).getLocalState();
        mockChecks.add(() -> verify(mockSession, times(0)).close());

        ErrorLoggingBaseHandlerWithCleanup handler = new ErrorLoggingBaseHandlerWithCleanup();
        handler.onSessionRemoteClose(mockEvent);
    }

    @Test
    public void onTransportErrorClosesConnection() throws Exception
    {
        doReturn(mockConnection).when(mockEvent).getConnection();
        mockChecks.add(() -> verify(mockConnection, times(1)).close());

        ErrorLoggingBaseHandlerWithCleanup handler = new ErrorLoggingBaseHandlerWithCleanup();
        handler.onTransportError(mockEvent);
    }
}
