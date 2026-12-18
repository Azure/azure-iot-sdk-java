/*
 *
 *  Copyright (c) Microsoft. All rights reserved.
 *  Licensed under the MIT license. See LICENSE file in the project root for full license information.
 *
 */

package com.microsoft.azure.sdk.iot.provisioning.device.internal.task;

import com.microsoft.azure.sdk.iot.test.TestReflection;
import static org.mockito.Mockito.*;

import com.microsoft.azure.sdk.iot.provisioning.device.internal.task.Authorization;
import org.junit.Test;
import javax.net.ssl.SSLContext;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/*
    Unit Tests for Authorization
    Coverage : 100% lines, 100% method
 */
public class AuthorizationTest
{
    //SRS_Authorization_25_001: [ Constructor shall create null SasToken and null SSL Context ]
    @Test
    public void constructorSucceeds() throws Exception
    {
        //act
        Authorization testAuth = TestReflection.newInstance(Authorization.class);

        //assert
        assertNull(TestReflection.invoke(testAuth, "getSasToken"));
        assertNull(TestReflection.invoke(testAuth, "getSslContext"));
    }

    //SRS_Authorization_25_002: [ This method shall save the value of SSLContext. ]
    //SRS_Authorization_25_003: [ This method shall return the saved value of SSLContext. ]
    @Test
    public void setAndGetSSL() throws Exception
    {
        SSLContext mockedSslContext = mock(SSLContext.class, RETURNS_DEEP_STUBS);
        //arrange
        Authorization testAuth = TestReflection.newInstance(Authorization.class);

        //act
        TestReflection.invoke(testAuth, "setSslContext", mockedSslContext);
        //assert
        assertEquals(mockedSslContext, TestReflection.invoke(testAuth, "getSslContext"));
    }

    //SRS_Authorization_25_004: [ This method shall save the value of sasToken. ]
    //SRS_Authorization_25_005: [ This method shall return the saved value of sasToken. ]
    @Test
    public void setAndGetSasToken() throws Exception
    {
        //arrange
        Authorization testAuth = TestReflection.newInstance(Authorization.class);

        //act
        TestReflection.invoke(testAuth, "setSasToken", "testSasToken");
        //assert
        assertEquals("testSasToken", TestReflection.invoke(testAuth, "getSasToken"));
    }
}
