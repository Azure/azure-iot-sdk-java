// Copyright (c) Microsoft. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

package com.microsoft.azure.sdk.iot.device.transport.mqtt;

import com.microsoft.azure.sdk.iot.test.TestReflection;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.withSettings;

final class MqttTestMocking
{
    private MqttTestMocking()
    {
    }

    // Exercise the protocol-specific implementation without invoking inherited network operations.
    static <T extends Mqtt> T mockClient(Class<T> type, Mqtt network, Object... constructorArguments)
    {
        return mock(type, withSettings().useConstructor(constructorArguments).defaultAnswer(invocation ->
        {
            String method = invocation.getMethod().getName();
            if (method.equals("connect") || method.equals("disconnect")
                || method.equals("subscribe") || method.equals("publish"))
            {
                return TestReflection.invoke(network, method,
                    invocation.getMethod().getParameterTypes(), invocation.getArguments());
            }
            return invocation.callRealMethod();
        }));
    }
}
