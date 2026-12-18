// Copyright (c) Microsoft. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

package com.microsoft.azure.sdk.iot.provisioning.service.configs;

import com.microsoft.azure.sdk.iot.provisioning.service.configs.CustomAllocationDefinition;
import org.junit.Test;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import org.mockito.MockedStatic;
import org.mockito.MockedConstruction;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.AdditionalAnswers.delegatesTo;

import static junit.framework.TestCase.assertEquals;

/**
 * Unit tests for CustomAllocationDefinition
 * 100% methods, 100% lines covered
 */
public class CustomAllocationDefinitionTest
{
    private static final String expectedWebhookUrl = "https://www.microsoft.com";
    private static final String expectedApiVersion = "2026-11-01";

    //Tests_SRS_CUSTOM_ALLOCATION_DEFINITION_34_001: [This function shall return the saved webhook uri.]
    @Test
    public void getWebhookUrlGets() throws Exception
    {
        //arrange
        CustomAllocationDefinition customAllocationDefinition = new CustomAllocationDefinition();
        TestReflection.setField(customAllocationDefinition, "webhookUrl", expectedWebhookUrl);

        //act
        String actualWebHookUrl = customAllocationDefinition.getWebhookUrl();

        //assert
        assertEquals(expectedWebhookUrl, actualWebHookUrl);
    }

    //Tests_SRS_CUSTOM_ALLOCATION_DEFINITION_34_002: [This function shall save the provided webhook uri.]
    @Test
    public void setWebhookUrlSets() throws Exception
    {
        //arrange
        CustomAllocationDefinition customAllocationDefinition = new CustomAllocationDefinition();

        //act
        customAllocationDefinition.setWebhookUrl(expectedWebhookUrl);

        //assert
        assertEquals(expectedWebhookUrl, TestReflection.getField(customAllocationDefinition, "webhookUrl"));
    }

    //Tests_SRS_CUSTOM_ALLOCATION_DEFINITION_34_003: [This function shall return the saved api version.]
    @Test
    public void getApiVersionGets() throws Exception
    {
        //arrange
        CustomAllocationDefinition customAllocationDefinition = new CustomAllocationDefinition();
        TestReflection.setField(customAllocationDefinition, "apiVersion", expectedApiVersion);

        //act
        String actualApiVersion = customAllocationDefinition.getApiVersion();

        //assert
        assertEquals(expectedApiVersion, actualApiVersion);
    }

    //Tests_SRS_CUSTOM_ALLOCATION_DEFINITION_34_004: [This function shall save the provided api version.]
    @Test
    public void setApiVersionSets() throws Exception
    {
        //arrange
        CustomAllocationDefinition customAllocationDefinition = new CustomAllocationDefinition();

        //act
        customAllocationDefinition.setApiVersion(expectedApiVersion);

        //assert
        assertEquals(expectedApiVersion, TestReflection.getField(customAllocationDefinition, "apiVersion"));
    }
}
