// Copyright (c) Microsoft. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

package com.microsoft.azure.sdk.iot.provisioning.service.contract;

import org.junit.Test;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import org.mockito.MockedStatic;
import org.mockito.MockedConstruction;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.AdditionalAnswers.delegatesTo;

import static org.junit.Assert.*;

/**
 * Unit tests for Device Provisioning Service Contract APIs for HTTP.
 * 100% methods, 100% lines covered
 */
public class SDKUtilsTest
{
    /* SRS_SDK_UTILS_21_001: [The getServiceApiVersion shall return a string with the rest API version.] */
    @Test
    public void getServiceApiVersionSucceed() throws Exception
    {
        // arrange
        // act
        String serviceApiVersion = TestReflection.invoke(com.microsoft.azure.sdk.iot.provisioning.service.contract.SDKUtils.class, "getServiceApiVersion");

        // assert
        assertEquals("2026-11-01", serviceApiVersion);
    }

    /* SRS_SDK_UTILS_21_002: [The getUserAgentString shall return a string with the SDK name and version separated by `/`.] */
    @Test
    public void getUserAgentStringSucceed() throws Exception
    {
        // arrange
        // act
        String userAgentString = TestReflection.invoke(com.microsoft.azure.sdk.iot.provisioning.service.contract.SDKUtils.class, "getUserAgentString");

        // assert
        assertNotNull(userAgentString);
        assertFalse(userAgentString.isEmpty());
        String[] fields = userAgentString.split("/");
        assertTrue(fields.length > 1);
    }

}
