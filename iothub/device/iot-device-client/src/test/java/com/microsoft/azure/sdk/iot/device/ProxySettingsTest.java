/*
 *  Copyright (c) Microsoft. All rights reserved.
 *  Licensed under the MIT license. See LICENSE file in the project root for full license information.
 */

package com.microsoft.azure.sdk.iot.device;

import org.junit.Test;
import static org.mockito.Mockito.*;
import com.microsoft.azure.sdk.iot.test.TestReflection;

import java.net.InetSocketAddress;
import java.net.Proxy;

import static junit.framework.TestCase.assertEquals;

public class ProxySettingsTest
{
    Proxy mockProxy = mock(Proxy.class);

    InetSocketAddress mockInetSocketAddress = mock(InetSocketAddress.class);

    @Test
    public void constructorSavesProxy()
    {
        //act
        ProxySettings proxySettings = new ProxySettings(mockProxy);

        //assert
        Proxy actualProxy = TestReflection.getField(proxySettings, "proxy");
        assertEquals(mockProxy, actualProxy);
    }

    @Test (expected = IllegalArgumentException.class)
    public void constructorThrowsForDirectProxy()
    {
        //arrange
        when(mockProxy.type()).thenReturn(Proxy.Type.DIRECT);

        //act
        new ProxySettings(mockProxy);

        verify(mockProxy, atLeastOnce()).type();
    }

    @Test (expected = IllegalArgumentException.class)
    public void constructorThrowsForNullProxy()
    {
        //act
        new ProxySettings(null);
    }

    @Test
    public void getHostnameGetsHostnameFromAddress()
    {
        //arrange
        final String expectedHostname = "127.0.0.1";
        when(mockProxy.address()).thenReturn(mockInetSocketAddress);
        when(mockInetSocketAddress.getHostName()).thenReturn(expectedHostname);

        ProxySettings proxySettings = new ProxySettings(mockProxy);

        //act
        String actualHostname = proxySettings.getHostname();

        //assert
        assertEquals(expectedHostname, actualHostname);

        verify(mockProxy, atLeastOnce()).address();
        verify(mockInetSocketAddress, atLeastOnce()).getHostName();
    }

    @Test
    public void getPortGetsPortFromAddress()
    {
        //arrange
        final int expectedPort = 1234;
        when(mockProxy.address()).thenReturn(mockInetSocketAddress);
        when(mockInetSocketAddress.getPort()).thenReturn(expectedPort);

        ProxySettings proxySettings = new ProxySettings(mockProxy);

        //act
        int actualPort = proxySettings.getPort();

        //assert
        assertEquals(expectedPort, actualPort);

        verify(mockProxy, atLeastOnce()).address();
        verify(mockInetSocketAddress, atLeastOnce()).getPort();
    }
}
