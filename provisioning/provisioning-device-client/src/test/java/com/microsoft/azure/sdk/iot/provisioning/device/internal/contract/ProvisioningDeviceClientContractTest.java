/*
 *
 *  Copyright (c) Microsoft. All rights reserved.
 *  Licensed under the MIT license. See LICENSE file in the project root for full license information.
 *
 */

package com.microsoft.azure.sdk.iot.provisioning.device.internal.contract;

import com.microsoft.azure.sdk.iot.test.TestReflection;
import static org.mockito.Mockito.*;

import com.microsoft.azure.sdk.iot.provisioning.device.internal.ProvisioningDeviceClientConfig;
import com.microsoft.azure.sdk.iot.provisioning.device.ProvisioningDeviceClientTransportProtocol;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.contract.ProvisioningDeviceClientContract;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.contract.http.ContractAPIHttp;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.exceptions.ProvisioningDeviceClientException;
import org.junit.Test;
import static org.junit.Assert.assertTrue;

/*
    Unit tests for ProvisioningDeviceClientContract
    Coverage : 45% line, 100% method
 */
public class ProvisioningDeviceClientContractTest
{
    private org.mockito.MockedConstruction<ProvisioningDeviceClientConfig> ProvisioningDeviceClientConfigConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> ProvisioningDeviceClientConfigConstructionContexts = new java.util.ArrayList<>();

    @org.junit.Before
    public void initializeMocks() throws Exception
    {
        mockedProvisioningDeviceClientConfig = mock(ProvisioningDeviceClientConfig.class, RETURNS_DEEP_STUBS);
        ProvisioningDeviceClientConfigConstruction = mockConstruction(ProvisioningDeviceClientConfig.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedProvisioningDeviceClientConfig)), (mock, context) -> ProvisioningDeviceClientConfigConstructionContexts.add(context));
    }

    @org.junit.After
    public void closeMocks() throws Throwable
    {
        try
        {
        }
        finally
        {
            if (ProvisioningDeviceClientConfigConstruction != null) ProvisioningDeviceClientConfigConstruction.close();
        }
    }

    private static final String TEST_SCOPE_ID = "testScopeID";
    private static final String TEST_URI = "testUri";

    ProvisioningDeviceClientConfig mockedProvisioningDeviceClientConfig;

    @Test
    public void createContractSucceedsHttp() throws Exception
    {
        //arrange
        doReturn(TEST_SCOPE_ID).when(mockedProvisioningDeviceClientConfig).getIdScope();
        doReturn(TEST_URI).when(mockedProvisioningDeviceClientConfig).getProvisioningServiceGlobalEndpoint();
        doReturn(ProvisioningDeviceClientTransportProtocol.HTTPS).when(mockedProvisioningDeviceClientConfig).getProtocol();

        //act
        ProvisioningDeviceClientContract clientContract = ProvisioningDeviceClientContract.createProvisioningContract(mockedProvisioningDeviceClientConfig);

        //assert
        assertTrue(clientContract instanceof  ContractAPIHttp);

    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void createContractThrowsIfLowerLayerThrowsHttp() throws Exception
    {
        //arrange

        //act
        ProvisioningDeviceClientContract clientContract = ProvisioningDeviceClientContract.createProvisioningContract(null);

        //assert
    }
}
