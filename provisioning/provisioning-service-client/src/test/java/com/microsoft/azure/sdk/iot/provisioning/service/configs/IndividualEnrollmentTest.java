// Copyright (c) Microsoft. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

package com.microsoft.azure.sdk.iot.provisioning.service.configs;

import com.google.gson.*;
import com.microsoft.azure.sdk.iot.provisioning.service.exceptions.ProvisioningServiceClientException;
import org.junit.Test;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import org.mockito.MockedStatic;
import org.mockito.MockedConstruction;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.AdditionalAnswers.delegatesTo;
import com.microsoft.azure.sdk.iot.provisioning.service.Helpers;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Unit tests for Device Provisioning Service IndividualEnrollment serializer
 * 100% methods, 100% lines covered
 */
public class IndividualEnrollmentTest
{
    private static final String VALID_REGISTRATION_ID = "8be9cd0e-8934-4991-9cbf-cc3b6c7ac647";
    private static final String VALID_DEVICE_ID = "19adff39-9cb4-4dcc-8f66-ac36ca2bdb15";
    private static final String VALID_IOTHUB_HOST_NAME = "foo.net";
    private static final String VALID_ENDORSEMENT_KEY = "76cadbbd-67af-49ab-b112-0c2e6a8445b0";
    private static final String VALID_STORAGE_ROOT_KEY = "validStorageRootKey";
    private static final String VALID_REGISTRATION_ID_STATUS = "ID";
    private static final String VALID_ASSIGNED_HUB_STATUS = "IoTHub-1";
    private static final String VALID_DEVICE_ID_STATUS = "Device-1";
    private static final String VALID_ETAG = "\\\"00000000-0000-0000-0000-00000000000\\\"";
    private static final String VALID_PARSED_ETAG = "\"00000000-0000-0000-0000-00000000000\"";

    private static final Date VALID_DATE = new Date();
    private static final String VALID_DATE_AS_STRING = ParserUtility.dateTimeUtcToString(VALID_DATE);

    private static final class MockIndividualEnrollment extends IndividualEnrollment
    {
        String mockedRegistrationId;
        String mockedDeviceId;
        AttestationMechanism mockedAttestationMechanism;
        Attestation mockedAttestation;
        String mockedIotHubHostName;
        ProvisioningStatus mockedProvisioningStatus;
        DeviceRegistrationState mockedRegistrationState;
        TwinState mockedInitialTwin;
        String mockedCreatedDateTimeUtc;
        String mockedLastUpdatedDateTimeUtc;
        String mockedEtag;
        JsonObject mockedJsonElement;

        @SuppressWarnings("SameParameterValue") // Since this is a constructor "registrationId" can be passed any value.
        MockIndividualEnrollment(
                String registrationId,
                Attestation attestation)
        {
            super(registrationId, attestation);
        }

        MockIndividualEnrollment(String json)
        {
            super(json);
        }

        @Override
        public void setAttestation(Attestation attestation)
        {
            mockedAttestation = attestation;
        }

        @Override
        public Attestation getAttestation()
        {
            return mockedAttestation;
        }

        @Override
        public void setInitialTwin(TwinState initialTwin)
        {
            mockedInitialTwin = initialTwin;
        }

        @Override
        public JsonElement toJsonElement()
        {
            Gson gson = new GsonBuilder().excludeFieldsWithoutExposeAnnotation().disableHtmlEscaping().create();
            mockedJsonElement = gson.toJsonTree(this).getAsJsonObject();
            mockedJsonElement.addProperty("mockedKey1","mockedValue1");
            return mockedJsonElement;
        }
    }

    private static IndividualEnrollment makeStandardEnrollment()
    {
        IndividualEnrollment individualEnrollment = new IndividualEnrollment(
                VALID_REGISTRATION_ID,
                new TpmAttestation(VALID_ENDORSEMENT_KEY, VALID_STORAGE_ROOT_KEY));
        individualEnrollment.setDeviceId(VALID_DEVICE_ID);
        individualEnrollment.setIotHubHostName(VALID_IOTHUB_HOST_NAME);
        individualEnrollment.setProvisioningStatus(ProvisioningStatus.ENABLED);

        return individualEnrollment;
    }

    private MockIndividualEnrollment makeMockedEnrollment()
    {
        return new MockIndividualEnrollment(
                VALID_REGISTRATION_ID,
                new TpmAttestation(VALID_ENDORSEMENT_KEY, VALID_STORAGE_ROOT_KEY));
    }


    /* SRS_INDIVIDUAL_ENROLLMENT_21_001: [The constructor shall judge and store the provided parameters using the IndividualEnrollment setters.] */
    @Test
    public void constructorWithParametersUsesSetters() throws Exception
    {
        // arrange

        // act
        MockIndividualEnrollment enrollment = makeMockedEnrollment();

        // assert
        assertNotNull(enrollment);
        assertEquals(VALID_REGISTRATION_ID, TestReflection.getField(enrollment, "registrationId"));
        assertNotNull(enrollment.mockedAttestation);
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_002: [The constructor shall throw IllegalArgumentException if the JSON is null or empty.] */
    @Test (expected = IllegalArgumentException.class)
    public void constructorWithJsonThrowsOnNullJson() throws Exception
    {
        // arrange
        final String json = null;

        // act
        new MockIndividualEnrollment(json);

        // assert
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_002: [The constructor shall throw IllegalArgumentException if the JSON is null or empty.] */
    @Test (expected = IllegalArgumentException.class)
    public void constructorWithJsonThrowsOnEmptyJson() throws Exception
    {
        // arrange
        final String json = "";

        // act
        new MockIndividualEnrollment(json);

        // assert
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_003: [The constructor shall throw JsonSyntaxException if the JSON is invalid.] */
    @Test (expected = JsonSyntaxException.class)
    public void constructorWithJsonThrowsOnInvalidJson() throws Exception
    {
        // arrange
        final String jsonWithExtraComma = "{\"a\":\"b\",}";

        // act
        new MockIndividualEnrollment(jsonWithExtraComma);

        // assert
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_004: [The constructor shall deserialize the provided JSON for the enrollment class and subclasses.] */
    /* SRS_INDIVIDUAL_ENROLLMENT_21_005: [The constructor shall judge and store the provided mandatory parameters `registrationId` and `attestation` using the IndividualEnrollment setters.] */
    @Test
    public void constructorWithJsonUsesSetters() throws Exception
    {
        // arrange
        final String json = "{\n" +
                "  \"registrationId\": \"" + VALID_REGISTRATION_ID + "\",\n" +
                "  \"deviceId\": \"" + VALID_DEVICE_ID + "\",\n" +
                "  \"attestation\": {\n" +
                "    \"type\": \"tpm\",\n" +
                "    \"tpm\": {\n" +
                "      \"endorsementKey\": \"" + VALID_ENDORSEMENT_KEY + "\"\n" +
                "    }\n" +
                "  },\n" +
                "  \"iotHubHostName\": \"" + VALID_IOTHUB_HOST_NAME + "\",\n" +
                "  \"provisioningStatus\": \"enabled\"\n" +
                "}";

        // act
        MockIndividualEnrollment enrollment = new MockIndividualEnrollment(json);

        // assert
        assertEquals(VALID_REGISTRATION_ID, TestReflection.getField(enrollment, "registrationId"));
        assertNotNull(enrollment.getAttestation());
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_006: [If the `deviceId`, `iotHubHostName`, `provisioningStatus`, or `deviceRegistrationState` is not null, the constructor shall judge and store it using the IndividualEnrollment setter.] */
    @Test
    public void constructorWithJsonSetsOptionalParametersUsesSetters() throws Exception
    {
        // arrange
        final String json = "{\n" +
                "  \"registrationId\": \"" + VALID_REGISTRATION_ID + "\",\n" +
                "  \"deviceId\": \"" + VALID_DEVICE_ID + "\",\n" +
                "  \"registrationState\": {\n" +
                "    \"registrationId\": \"" + VALID_REGISTRATION_ID_STATUS + "\",\n" +
                "    \"createdDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\",\n" +
                "    \"assignedHub\": \"" + VALID_ASSIGNED_HUB_STATUS + "\",\n" +
                "    \"deviceId\": \"" + VALID_DEVICE_ID_STATUS + "\",\n" +
                "    \"status\": \"" + EnrollmentStatus.ASSIGNED + "\",\n" +
                "    \"lastUpdatedDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\"\n" +
                "  },\n" +
                "  \"attestation\": {\n" +
                "    \"type\": \"tpm\",\n" +
                "    \"tpm\": {\n" +
                "      \"endorsementKey\": \"" + VALID_ENDORSEMENT_KEY + "\"\n" +
                "    }\n" +
                "  },\n" +
                "  \"iotHubHostName\": \"" + VALID_IOTHUB_HOST_NAME + "\",\n" +
                "  \"provisioningStatus\": \"enabled\",\n" +
                "  \"createdDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\",\n" +
                "  \"lastUpdatedDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\"\n" +
                "}";

        // act
        MockIndividualEnrollment enrollment = new MockIndividualEnrollment(json);

        // assert
        assertEquals(VALID_DEVICE_ID, TestReflection.getField(enrollment, "deviceId"));
        assertNotNull(enrollment.getDeviceRegistrationState());
        assertEquals(VALID_IOTHUB_HOST_NAME, TestReflection.getField(enrollment, "iotHubHostName"));
        assertEquals(ProvisioningStatus.ENABLED, TestReflection.getField(enrollment, "provisioningStatus"));
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_006: [If the `deviceId`, `iotHubHostName`, `provisioningStatus`, or `deviceRegistrationState` is not null, the constructor shall judge and store it using the IndividualEnrollment setter.] */
    @Test
    public void constructorWithJsonWithOptionalParametersSucceedOnNull() throws Exception
    {
        // arrange
        final String json =
                "{\n" +
                        "  \"registrationId\": \"" + VALID_REGISTRATION_ID + "\",\n" +
                        "  \"attestation\": {\n" +
                        "    \"type\": \"tpm\",\n" +
                        "    \"tpm\": {\n" +
                        "      \"endorsementKey\": \"" + VALID_ENDORSEMENT_KEY + "\"\n" +
                        "    }\n" +
                        "  }\n" +
                        "}";

        // act
        MockIndividualEnrollment enrollment = new MockIndividualEnrollment(json);

        // assert
        assertNull(enrollment.mockedRegistrationState);
        assertNull(enrollment.mockedDeviceId);
        assertNull(enrollment.mockedIotHubHostName);
        assertNull(enrollment.mockedProvisioningStatus);
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_007: [If the initialTwin is not null, the constructor shall convert the raw Twin and store it.] */
    @Test
    public void constructorWithJsonSetsInitialTwinUsesSetters() throws Exception
    {
        final TwinState mockedTwinState = mock(TwinState.class);

        // arrange
        final String jsonTwin =
                "  {\n" +
                        "    \"properties\": {\n" +
                        "      \"desired\": {\n" +
                        "        \"prop1\": \"value1\",\n" +
                        "        \"$version\":4\n" +
                        "      }\n" +
                        "    }\n" +
                        "  }\n";
        final String json = "{\n" +
                "  \"registrationId\": \"" + VALID_REGISTRATION_ID + "\",\n" +
                "  \"deviceId\": \"" + VALID_DEVICE_ID + "\",\n" +
                "  \"attestation\": {\n" +
                "    \"type\": \"tpm\",\n" +
                "    \"tpm\": {\n" +
                "      \"endorsementKey\": \"" + VALID_ENDORSEMENT_KEY + "\"\n" +
                "    }\n" +
                "  },\n" +
                "  \"initialTwin\" : " + jsonTwin + ",\n" +
                "  \"iotHubHostName\": \"" + VALID_IOTHUB_HOST_NAME + "\",\n" +
                "  \"provisioningStatus\": \"enabled\",\n" +
                "  \"createdDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\",\n" +
                "  \"lastUpdatedDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\"\n" +
                "}";


        java.util.List<MockedConstruction.Context> constructedTwinStateContexts = new java.util.ArrayList<>();
        try (MockedConstruction<TwinState> constructedTwinState = mockConstruction(TwinState.class, withSettings().defaultAnswer(delegatesTo(mockedTwinState)), (created, context) -> constructedTwinStateContexts.add(context)))
        {





        // act
        IndividualEnrollment individualEnrollment = new IndividualEnrollment(json);

        // assert
        assertNotNull(individualEnrollment.getInitialTwin());


        assertEquals(1L, constructedTwinStateContexts.stream().filter(context -> context.arguments().size() == 2).count());

        }
}

    /* SRS_INDIVIDUAL_ENROLLMENT_21_007: [If the initialTwin is not null, the constructor shall convert the raw Twin and store it.] */
    @Test
    public void constructorWithJsonSetsInitialTwin() throws Exception
    {
        // arrange
        final String jsonTwin =
                "  {\n" +
                        "    \"properties\": {\n" +
                        "      \"desired\": {\n" +
                        "        \"prop1\": \"value1\",\n" +
                        "        \"$version\":4\n" +
                        "      }\n" +
                        "    }\n" +
                        "  }\n";
        final String json = "{\n" +
                "  \"registrationId\": \"" + VALID_REGISTRATION_ID + "\",\n" +
                "  \"deviceId\": \"" + VALID_DEVICE_ID + "\",\n" +
                "  \"attestation\": {\n" +
                "    \"type\": \"tpm\",\n" +
                "    \"tpm\": {\n" +
                "      \"endorsementKey\": \"" + VALID_ENDORSEMENT_KEY + "\"\n" +
                "    }\n" +
                "  },\n" +
                "  \"initialTwin\" : " + jsonTwin + ",\n" +
                "  \"iotHubHostName\": \"" + VALID_IOTHUB_HOST_NAME + "\",\n" +
                "  \"provisioningStatus\": \"enabled\",\n" +
                "  \"createdDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\",\n" +
                "  \"lastUpdatedDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\"\n" +
                "}";

        // act
        IndividualEnrollment individualEnrollment = new IndividualEnrollment(json);

        // assert
        TwinState twinState = individualEnrollment.getInitialTwin();
        Helpers.assertJson(twinState.toString(), jsonTwin);
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_007: [If the initialTwin is not null, the constructor shall convert the raw Twin and store it.] */
    @Test
    public void constructorWithJsonSetsInitialTwinSucceedOnNull() throws Exception
    {
        // arrange
        final String json = "{\n" +
                "  \"registrationId\": \"" + VALID_REGISTRATION_ID + "\",\n" +
                "  \"deviceId\": \"" + VALID_DEVICE_ID + "\",\n" +
                "  \"attestation\": {\n" +
                "    \"type\": \"tpm\",\n" +
                "    \"tpm\": {\n" +
                "      \"endorsementKey\": \"" + VALID_ENDORSEMENT_KEY + "\"\n" +
                "    }\n" +
                "  },\n" +
                "  \"iotHubHostName\": \"" + VALID_IOTHUB_HOST_NAME + "\",\n" +
                "  \"provisioningStatus\": \"enabled\",\n" +
                "  \"createdDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\",\n" +
                "  \"lastUpdatedDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\"\n" +
                "}";

        // act
        IndividualEnrollment individualEnrollment = new IndividualEnrollment(json);

        // assert
        assertNull(individualEnrollment.getInitialTwin());
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_009: [If the createdDateTimeUtc is not null, the constructor shall judge and store it using the IndividualEnrollment setter.] */
    @Test
    public void constructorWithJsonSetsCreatedDateTimeUtcUsesSetters() throws Exception
    {
        // arrange
        final String json = "{\n" +
                "  \"registrationId\": \"" + VALID_REGISTRATION_ID + "\",\n" +
                "  \"deviceId\": \"" + VALID_DEVICE_ID + "\",\n" +
                "  \"attestation\": {\n" +
                "    \"type\": \"tpm\",\n" +
                "    \"tpm\": {\n" +
                "      \"endorsementKey\": \"" + VALID_ENDORSEMENT_KEY + "\"\n" +
                "    }\n" +
                "  },\n" +
                "  \"iotHubHostName\": \"" + VALID_IOTHUB_HOST_NAME + "\",\n" +
                "  \"provisioningStatus\": \"enabled\",\n" +
                "  \"createdDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\",\n" +
                "  \"lastUpdatedDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\"\n" +
                "}";

        // act
        MockIndividualEnrollment enrollment = new MockIndividualEnrollment(json);

        // assert
        assertEquals(VALID_DATE.toString(), TestReflection.getField(enrollment, "createdDateTimeUtc").toString());
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_009: [If the createdDateTimeUtc is not null, the constructor shall judge and store it using the IndividualEnrollment setter.] */
    @Test
    public void constructorWithJsonSetsCreatedDateTimeUtcSucceedOnNull() throws Exception
    {
        // arrange
        final String json = "{\n" +
                "  \"registrationId\": \"" + VALID_REGISTRATION_ID + "\",\n" +
                "  \"deviceId\": \"" + VALID_DEVICE_ID + "\",\n" +
                "  \"attestation\": {\n" +
                "    \"type\": \"tpm\",\n" +
                "    \"tpm\": {\n" +
                "      \"endorsementKey\": \"" + VALID_ENDORSEMENT_KEY + "\"\n" +
                "    }\n" +
                "  },\n" +
                "  \"iotHubHostName\": \"" + VALID_IOTHUB_HOST_NAME + "\",\n" +
                "  \"provisioningStatus\": \"enabled\",\n" +
                "  \"lastUpdatedDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\"\n" +
                "}";

        // act
        MockIndividualEnrollment enrollment = new MockIndividualEnrollment(json);

        // assert
        assertNull(enrollment.mockedCreatedDateTimeUtc);
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_010: [If the lastUpdatedDateTimeUtc is not null, the constructor shall judge and store it using the IndividualEnrollment setter.] */
    @Test
    public void constructorWithJsonSetsLastUpdatedDateTimeUtcUsesSetters() throws Exception
    {
        // arrange
        final String json = "{\n" +
                "  \"registrationId\": \"" + VALID_REGISTRATION_ID + "\",\n" +
                "  \"deviceId\": \"" + VALID_DEVICE_ID + "\",\n" +
                "  \"attestation\": {\n" +
                "    \"type\": \"tpm\",\n" +
                "    \"tpm\": {\n" +
                "      \"endorsementKey\": \"" + VALID_ENDORSEMENT_KEY + "\"\n" +
                "    }\n" +
                "  },\n" +
                "  \"iotHubHostName\": \"" + VALID_IOTHUB_HOST_NAME + "\",\n" +
                "  \"provisioningStatus\": \"enabled\",\n" +
                "  \"createdDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\",\n" +
                "  \"lastUpdatedDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\"\n" +
                "}";

        // act
        MockIndividualEnrollment enrollment = new MockIndividualEnrollment(json);

        // assert
        assertEquals(VALID_DATE.toString(), TestReflection.getField(enrollment, "lastUpdatedDateTimeUtc").toString());
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_010: [If the lastUpdatedDateTimeUtc is not null, the constructor shall judge and store it using the IndividualEnrollment setter.] */
    @Test
    public void constructorWithJsonSetsLastUpdatedDateTimeUtcSucceedOnNull() throws Exception
    {
        // arrange
        final String json = "{\n" +
                "  \"registrationId\": \"" + VALID_REGISTRATION_ID + "\",\n" +
                "  \"deviceId\": \"" + VALID_DEVICE_ID + "\",\n" +
                "  \"attestation\": {\n" +
                "    \"type\": \"tpm\",\n" +
                "    \"tpm\": {\n" +
                "      \"endorsementKey\": \"" + VALID_ENDORSEMENT_KEY + "\"\n" +
                "    }\n" +
                "  },\n" +
                "  \"iotHubHostName\": \"" + VALID_IOTHUB_HOST_NAME + "\",\n" +
                "  \"provisioningStatus\": \"enabled\",\n" +
                "  \"createdDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\"\n" +
                "}";

        // act
        MockIndividualEnrollment enrollment = new MockIndividualEnrollment(json);

        // assert
        assertNull(enrollment.mockedLastUpdatedDateTimeUtc);
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_011: [If the etag is not null, the constructor shall judge and store it using the IndividualEnrollment setter.] */
    @Test
    public void constructorWithJsonSetsEtagUsesSetters() throws Exception
    {
        // arrange
        final String json = "{\n" +
                "  \"registrationId\": \"" + VALID_REGISTRATION_ID + "\",\n" +
                "  \"deviceId\": \"" + VALID_DEVICE_ID + "\",\n" +
                "  \"attestation\": {\n" +
                "    \"type\": \"tpm\",\n" +
                "    \"tpm\": {\n" +
                "      \"endorsementKey\": \"" + VALID_ENDORSEMENT_KEY + "\"\n" +
                "    }\n" +
                "  },\n" +
                "  \"iotHubHostName\": \"" + VALID_IOTHUB_HOST_NAME + "\",\n" +
                "  \"provisioningStatus\": \"enabled\",\n" +
                "  \"createdDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\",\n" +
                "  \"lastUpdatedDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\",\n" +
                "  \"etag\": \"" + VALID_ETAG + "\"\n" +
                "}";

        // act
        MockIndividualEnrollment enrollment = new MockIndividualEnrollment(json);

        // assert
        assertEquals(VALID_PARSED_ETAG, TestReflection.getField(enrollment, "etag"));
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_011: [If the etag is not null, the constructor shall judge and store it using the IndividualEnrollment setter.] */
    @Test
    public void constructorWithJsonSetsEtagSucceedOnNull() throws Exception
    {
        // arrange
        final String json = "{\n" +
                "  \"registrationId\": \"" + VALID_REGISTRATION_ID + "\",\n" +
                "  \"deviceId\": \"" + VALID_DEVICE_ID + "\",\n" +
                "  \"attestation\": {\n" +
                "    \"type\": \"tpm\",\n" +
                "    \"tpm\": {\n" +
                "      \"endorsementKey\": \"" + VALID_ENDORSEMENT_KEY + "\"\n" +
                "    }\n" +
                "  },\n" +
                "  \"iotHubHostName\": \"" + VALID_IOTHUB_HOST_NAME + "\",\n" +
                "  \"provisioningStatus\": \"enabled\",\n" +
                "  \"createdDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\",\n" +
                "  \"lastUpdatedDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\"\n" +
                "}";

        // act
        MockIndividualEnrollment enrollment = new MockIndividualEnrollment(json);

        // assert
        assertNull(enrollment.mockedEtag);
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_012: [The toJson shall return a String with the information in this class in a JSON format, by use the toJsonElement.] */
    @Test
    public void toJsonSimpleEnrollment() throws Exception
    {
        // arrange
        MockIndividualEnrollment enrollment = makeMockedEnrollment();

        // act
        String result = enrollment.toJson();

        // assert
        Helpers.assertJson(enrollment.mockedJsonElement.toString(), result);
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_013: [The toJsonElement shall return a JsonElement with the information in this class in a JSON format.] */
    @Test
    public void toJsonElementSimpleEnrollment() throws Exception
    {
        // arrange
        IndividualEnrollment individualEnrollment = makeStandardEnrollment();

        String json = "{\n" +
                "  \"registrationId\": \"" + VALID_REGISTRATION_ID + "\",\n" +
                "  \"deviceId\": \"" + VALID_DEVICE_ID + "\",\n" +
                "  \"attestation\": {\n" +
                "    \"type\": \"tpm\",\n" +
                "    \"tpm\": {\n" +
                "      \"endorsementKey\": \"" + VALID_ENDORSEMENT_KEY + "\",\n" +
                "      \"storageRootKey\": \"" + VALID_STORAGE_ROOT_KEY + "\"\n" +
                "    }\n" +
                "  },\n" +
                "  \"iotHubHostName\": \"" + VALID_IOTHUB_HOST_NAME + "\",\n" +
                "  \"provisioningStatus\": \"enabled\",\n" +
                "  \"capabilities\":" +
                "    {" +
                "        \"iotEdge\":false" +
                "    }" +
                "}";

        // act
        JsonElement result = individualEnrollment.toJsonElement();

        // assert
        Helpers.assertJson(result.toString(), json);
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_014: [If the initialTwin is not null, the toJsonElement shall include its content in the final JSON.] */
    @Test
    public void toJsonElementSimpleEnrollmentWithTwin() throws Exception
    {
        // arrange
        IndividualEnrollment individualEnrollment = makeStandardEnrollment();
        individualEnrollment.setInitialTwin(new TwinState(
                new TwinCollection() {{
                    put("tag1", "valueTag1");
                    put("tag2", "valueTag2");
                }},
                new TwinCollection() {{
                    put("prop1", "value1");
                    put("prop2", "value2");
                }}));

        String json = "{\n" +
                "  \"registrationId\": \"" + VALID_REGISTRATION_ID + "\",\n" +
                "  \"deviceId\": \"" + VALID_DEVICE_ID + "\",\n" +
                "  \"attestation\": {\n" +
                "    \"type\": \"tpm\",\n" +
                "    \"tpm\": {\n" +
                "      \"endorsementKey\": \"" + VALID_ENDORSEMENT_KEY + "\",\n" +
                "      \"storageRootKey\": \"" + VALID_STORAGE_ROOT_KEY + "\"\n" +
                "    }\n" +
                "  },\n" +
                "  \"initialTwin\" : {\n" +
                "    \"tags\": {\n" +
                "      \"tag1\": \"valueTag1\",\n" +
                "      \"tag2\": \"valueTag2\"\n" +
                "    },\n" +
                "    \"properties\": {\n" +
                "      \"desired\": {\n" +
                "        \"prop1\": \"value1\",\n" +
                "        \"prop2\": \"value2\"\n" +
                "      }\n" +
                "    }\n" +
                "  }," +
                "  \"iotHubHostName\": \"" + VALID_IOTHUB_HOST_NAME + "\",\n" +
                "  \"provisioningStatus\": \"enabled\",\n" +
                "  \"capabilities\": {\n" +
                "    \"iotEdge\": false\n" +
                "  }\n" +
                "}";

        // act
        JsonElement result = individualEnrollment.toJsonElement();

        // assert
        Helpers.assertJson(result.toString(), json);
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_015: [The toString shall return a String with the information in this class in a pretty print JSON.] */
    @Test
    public void toStringSimpleEnrollmentWithTwin() throws Exception
    {
        // arrange
        IndividualEnrollment individualEnrollment = makeStandardEnrollment();
        individualEnrollment.setInitialTwin(new TwinState(
                new TwinCollection() {{
                    put("tag1", "valueTag1");
                    put("tag2", "valueTag2");
                }},
                new TwinCollection() {{
                    put("prop1", "value1");
                    put("prop2", "value2");
                }}));

        String json = "{\n" +
                "  \"registrationId\": \"" + VALID_REGISTRATION_ID + "\",\n" +
                "  \"deviceId\": \"" + VALID_DEVICE_ID + "\",\n" +
                "  \"attestation\": {\n" +
                "    \"type\": \"tpm\",\n" +
                "    \"tpm\": {\n" +
                "      \"endorsementKey\": \"" + VALID_ENDORSEMENT_KEY + "\",\n" +
                "      \"storageRootKey\": \"" + VALID_STORAGE_ROOT_KEY + "\"\n" +
                "    }\n" +
                "  },\n" +
                "  \"initialTwin\" : {\n" +
                "    \"tags\": {\n" +
                "      \"tag1\": \"valueTag1\",\n" +
                "      \"tag2\": \"valueTag2\"\n" +
                "    },\n" +
                "    \"properties\": {\n" +
                "      \"desired\": {\n" +
                "        \"prop1\": \"value1\",\n" +
                "        \"prop2\": \"value2\"\n" +
                "      }\n" +
                "    }\n" +
                "  }," +
                "  \"iotHubHostName\": \"" + VALID_IOTHUB_HOST_NAME + "\",\n" +
                "  \"provisioningStatus\": \"enabled\",\n" +
                "  \"capabilities\": {\n" +
                "    \"iotEdge\": false\n" +
                "  }\n" +
                "}";

        // act
        String result = individualEnrollment.toString();

        // assert
        Helpers.assertJson(result, json);
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_016: [The getRegistrationId shall return a String with the stored registrationId.] */
    /* SRS_INDIVIDUAL_ENROLLMENT_21_019: [The getDeviceId shall return a String with the stored deviceId.] */
    /* SRS_INDIVIDUAL_ENROLLMENT_21_022: [The getDeviceRegistrationState shall return a DeviceRegistrationState with the stored deviceRegistrationState.] */
    /* SRS_INDIVIDUAL_ENROLLMENT_21_025: [The getAttestation shall return a AttestationMechanism with the stored attestation.] */
    /* SRS_INDIVIDUAL_ENROLLMENT_21_028: [The getIotHubHostName shall return a String with the stored iotHubHostName.] */
    /* SRS_INDIVIDUAL_ENROLLMENT_21_031: [The getInitialTwin shall return a TwinState with the stored initialTwin.] */
    /* SRS_INDIVIDUAL_ENROLLMENT_21_034: [The getProvisioningStatus shall return a TwinState with the stored provisioningStatus.] */
    /* SRS_INDIVIDUAL_ENROLLMENT_21_037: [The getCreatedDateTimeUtc shall return a Date with the stored createdDateTimeUtc.] */
    /* SRS_INDIVIDUAL_ENROLLMENT_21_040: [The getLastUpdatedDateTimeUtc shall return a Date with the stored lastUpdatedDateTimeUtc.] */
    /* SRS_INDIVIDUAL_ENROLLMENT_21_046: [The getEtag shall return a String with the stored etag.] */
    /* SRS_INDIVIDUAL_ENROLLMENT_34_052: [If the device capabilities is not null, the constructor shall judge and store it using the IndividualEnrollment setter.] */
    /* SRS_INDIVIDUAL_ENROLLMENT_34_053: [This function shall save the provided capabilities.] */
    @Test
    public void gettersSimpleEnrollment() throws Exception
    {
        // arrange
        final String json = "{\n" +
                "  \"registrationId\": \"" + VALID_REGISTRATION_ID + "\",\n" +
                "  \"deviceId\": \"" + VALID_DEVICE_ID + "\",\n" +
                "  \"registrationState\": {\n" +
                "    \"registrationId\": \"" + VALID_REGISTRATION_ID_STATUS + "\",\n" +
                "    \"createdDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\",\n" +
                "    \"assignedHub\": \"" + VALID_ASSIGNED_HUB_STATUS + "\",\n" +
                "    \"deviceId\": \"" + VALID_DEVICE_ID_STATUS + "\",\n" +
                "    \"status\": \"" + EnrollmentStatus.ASSIGNED + "\",\n" +
                "    \"lastUpdatedDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\"\n" +
                "  },\n" +
                "  \"attestation\": {\n" +
                "    \"type\": \"tpm\",\n" +
                "    \"tpm\": {\n" +
                "      \"endorsementKey\": \"" + VALID_ENDORSEMENT_KEY + "\"\n" +
                "    }\n" +
                "  },\n" +
                "  \"capabilities\": {\n" +
                "    \"iotEdge\": \"true\"\n" +
                "  },\n" +
                "  \"initialTwin\" : {\n" +
                "    \"tags\": {\n" +
                "      \"tag1\": \"valueTag1\",\n" +
                "      \"tag2\": \"valueTag2\"\n" +
                "    },\n" +
                "    \"properties\": {\n" +
                "      \"desired\": {\n" +
                "        \"prop1\": \"value1\",\n" +
                "        \"prop2\": \"value2\"\n" +
                "      }\n" +
                "    }\n" +
                "  }," +
                "  \"iotHubHostName\": \"" + VALID_IOTHUB_HOST_NAME + "\",\n" +
                "  \"provisioningStatus\": \"enabled\",\n" +
                "  \"createdDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\",\n" +
                "  \"lastUpdatedDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\",\n" +
                "  \"etag\": \"" + VALID_ETAG + "\"\n" +
                "}";
        IndividualEnrollment individualEnrollment = new IndividualEnrollment(json);

        // act - assert
        assertTrue(individualEnrollment.getCapabilities().isIotEdge());
        assertEquals(VALID_REGISTRATION_ID, individualEnrollment.getRegistrationId());
        assertEquals(VALID_DEVICE_ID, individualEnrollment.getDeviceId());
        assertNotNull(individualEnrollment.getDeviceRegistrationState());
        assertNotNull(individualEnrollment.getAttestation());
        assertEquals(VALID_IOTHUB_HOST_NAME, individualEnrollment.getIotHubHostName());
        assertNotNull(individualEnrollment.getInitialTwin());
        assertEquals(ProvisioningStatus.ENABLED, individualEnrollment.getProvisioningStatus());
        Helpers.assertDateWithError(individualEnrollment.getCreatedDateTimeUtc(), VALID_DATE_AS_STRING);
        Helpers.assertDateWithError(individualEnrollment.getLastUpdatedDateTimeUtc(), VALID_DATE_AS_STRING);
        assertEquals(VALID_PARSED_ETAG, individualEnrollment.getEtag());
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_018: [The setRegistrationId shall store the provided registrationId.] */
    @Test
    public void setRegistrationIdSucceed() throws Exception
    {
        // arrange
        IndividualEnrollment individualEnrollment = makeStandardEnrollment();
        final String newRegistrationId = "NewRegistrationId";
        assertNotEquals(newRegistrationId, TestReflection.getField(individualEnrollment, "registrationId"));

        // act
        TestReflection.invoke(individualEnrollment, "setRegistrationId", new Class[] {String.class}, newRegistrationId);

        // assert
        assertEquals(newRegistrationId, TestReflection.getField(individualEnrollment, "registrationId"));
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_021: [The setDeviceId shall store the provided deviceId.] */
    @Test
    public void setDeviceIdSucceed() throws Exception
    {
        // arrange
        IndividualEnrollment individualEnrollment = makeStandardEnrollment();
        final String newDeviceId = "NewDeviceId";
        assertNotEquals(newDeviceId, TestReflection.getField(individualEnrollment, "deviceId"));

        // act
        TestReflection.invoke(individualEnrollment, "setDeviceId", new Class[] {String.class}, newDeviceId);

        // assert
        assertEquals(newDeviceId, TestReflection.getField(individualEnrollment, "deviceId"));
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_024: [The setDeviceRegistrationState shall store the provided deviceRegistrationState.] */
    @Test
    public void setRegistrationStateSucceed() throws Exception
    {
        final DeviceRegistrationState mockedDeviceRegistrationState = mock(DeviceRegistrationState.class);

        // arrange
        IndividualEnrollment individualEnrollment = makeStandardEnrollment();
        assertNotEquals(mockedDeviceRegistrationState, TestReflection.getField(individualEnrollment, "deviceRegistrationState"));

        // act
        TestReflection.invoke(individualEnrollment, "setDeviceRegistrationState", new Class[] {DeviceRegistrationState.class}, mockedDeviceRegistrationState);

        // assert
        assertEquals(mockedDeviceRegistrationState, TestReflection.getField(individualEnrollment, "deviceRegistrationState"));
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_027: [The setAttestation shall store the provided attestation.] */
    @Test
    public void setAttestationMechanismSucceed() throws Exception
    {
        final TpmAttestation mockedTpmAttestation = mock(TpmAttestation.class);
        final AttestationMechanism mockedAttestationMechanism = mock(AttestationMechanism.class);

        // arrange
        IndividualEnrollment individualEnrollment = makeStandardEnrollment();
        assertNotEquals(mockedAttestationMechanism, TestReflection.getField(individualEnrollment, "attestation"));


        when(mockedAttestationMechanism.getAttestation()).thenReturn(mockedTpmAttestation);



        // act
        TestReflection.invoke(individualEnrollment, "setAttestation", mockedAttestationMechanism);

        // assert
        assertNotNull(TestReflection.getField(individualEnrollment, "attestation"));
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_050: [The setAttestation shall throw IllegalArgumentException if the attestation is null.] */
    @Test (expected = IllegalArgumentException.class)
    public void setAttestationThrowsOnNull() throws Exception
    {
        // arrange
        IndividualEnrollment individualEnrollment = makeStandardEnrollment();

        // act
        individualEnrollment.setAttestation((Attestation) null);

        // assert
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_051: [The setAttestation shall store the provided attestation using the AttestationMechanism object.] */
    @Test
    public void setAttestationSucceed() throws Exception
    {
        final TpmAttestation mockedTpmAttestation = mock(TpmAttestation.class);
        final AttestationMechanism mockedAttestationMechanism = mock(AttestationMechanism.class);

        // arrange
        IndividualEnrollment individualEnrollment = makeStandardEnrollment();


        java.util.List<MockedConstruction.Context> constructedAttestationMechanismContexts = new java.util.ArrayList<>();
        try (MockedConstruction<AttestationMechanism> constructedAttestationMechanism = mockConstruction(AttestationMechanism.class, (created, context) -> constructedAttestationMechanismContexts.add(context)))
        {

        // act
        individualEnrollment.setAttestation(mockedTpmAttestation);

        // assert

        assertEquals(1L, constructedAttestationMechanismContexts.stream().filter(context -> context.arguments().size() == 1 && java.util.Objects.deepEquals(context.arguments().get(0), mockedTpmAttestation)).count());

        }
}

    /* SRS_INDIVIDUAL_ENROLLMENT_21_030: [The setIotHubHostName shall store the provided iotHubHostName.] */
    @Test
    public void setIotHubHostNameSucceed() throws Exception
    {
        // arrange
        IndividualEnrollment individualEnrollment = makeStandardEnrollment();
        final String newHostName = "NewHostName.azureDevice.net";
        assertNotEquals(newHostName, TestReflection.getField(individualEnrollment, "iotHubHostName"));

        // act
        individualEnrollment.setIotHubHostName(newHostName);

        // assert
        assertEquals(newHostName, TestReflection.getField(individualEnrollment, "iotHubHostName"));
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_033: [The setInitialTwin shall store the provided initialTwin.] */
    @Test
    public void setInitialTwinSucceed() throws Exception
    {
        final TwinState mockedTwinState = mock(TwinState.class);

        // arrange
        IndividualEnrollment individualEnrollment = makeStandardEnrollment();
        assertNotEquals(mockedTwinState, TestReflection.getField(individualEnrollment, "initialTwin"));

        // act
        individualEnrollment.setInitialTwin(mockedTwinState);

        // assert
        assertEquals(mockedTwinState, TestReflection.getField(individualEnrollment, "initialTwin"));
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_036: [The setProvisioningStatus shall store the provided provisioningStatus.] */
    @Test
    public void setProvisioningStatusSucceed() throws Exception
    {
        // arrange
        IndividualEnrollment individualEnrollment = makeStandardEnrollment();
        assertNotEquals(ProvisioningStatus.DISABLED, TestReflection.getField(individualEnrollment, "provisioningStatus"));

        // act
        individualEnrollment.setProvisioningStatus(ProvisioningStatus.DISABLED);

        // assert
        assertEquals(ProvisioningStatus.DISABLED, TestReflection.getField(individualEnrollment, "provisioningStatus"));
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_038: [The setCreatedDateTimeUtcString shall parse the provided String as a Data and Time UTC.] */
    @Test
    public void setCreatedDateTimeUtcStringSucceed() throws Exception
    {
        // arrange
        IndividualEnrollment individualEnrollment = makeStandardEnrollment();
        assertNull(TestReflection.getField(individualEnrollment, "createdDateTimeUtc"));

        // act
        TestReflection.invoke(individualEnrollment,"setCreatedDateTimeUtcString", new Class[] {String.class}, VALID_DATE_AS_STRING);

        // assert
        Helpers.assertDateWithError((Date)TestReflection.getField(individualEnrollment, "createdDateTimeUtc"), VALID_DATE_AS_STRING);
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_039: [The setCreatedDateTimeUtcString shall throw IllegalArgumentException if it cannot parse the provided createdDateTimeUtc] */
    @Test (expected = IllegalArgumentException.class)
    public void setCreatedDateTimeUtcStringThrowsOnNull() throws Exception
    {
        // arrange
        IndividualEnrollment individualEnrollment = makeStandardEnrollment();

        // act
        TestReflection.invoke(individualEnrollment,"setCreatedDateTimeUtcString", new Class[] {String.class}, (String)null);

        // assert
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_039: [The setCreatedDateTimeUtcString shall throw IllegalArgumentException if it cannot parse the provided createdDateTimeUtc] */
    @Test (expected = IllegalArgumentException.class)
    public void setCreatedDateTimeUtcStringThrowsOnEmpty() throws Exception
    {
        // arrange
        IndividualEnrollment individualEnrollment = makeStandardEnrollment();

        // act
        TestReflection.invoke(individualEnrollment,"setCreatedDateTimeUtcString", new Class[] {String.class}, (String)"");

        // assert
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_039: [The setCreatedDateTimeUtcString shall throw IllegalArgumentException if it cannot parse the provided createdDateTimeUtc] */
    @Test (expected = IllegalArgumentException.class)
    public void setCreatedDateTimeUtcStringThrowsOnInvalid() throws Exception
    {
        // arrange
        IndividualEnrollment individualEnrollment = makeStandardEnrollment();

        // act
        TestReflection.invoke(individualEnrollment,"setCreatedDateTimeUtcString", new Class[] {String.class}, (String)"0000-00-00 00:00:00");

        // assert
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_041: [The setLastUpdatedDateTimeUtc shall parse the provided String as a Data and Time UTC.] */
    @Test
    public void setLastUpdatedDateTimeUtcSucceed() throws Exception
    {
        // arrange
        IndividualEnrollment individualEnrollment = makeStandardEnrollment();
        assertNull(TestReflection.getField(individualEnrollment, "lastUpdatedDateTimeUtc"));

        // act
        TestReflection.invoke(individualEnrollment,"setLastUpdatedDateTimeUtcString", new Class[] {String.class}, VALID_DATE_AS_STRING);

        // assert
        Helpers.assertDateWithError((Date)TestReflection.getField(individualEnrollment, "lastUpdatedDateTimeUtc"), VALID_DATE_AS_STRING);
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_042: [The setLastUpdatedDateTimeUtc shall throw IllegalArgumentException if it cannot parse the provided lastUpdatedDateTimeUtc] */
    @Test (expected = IllegalArgumentException.class)
    public void setLastUpdatedDateTimeUtcThrowsOnNull() throws Exception
    {
        // arrange
        IndividualEnrollment individualEnrollment = makeStandardEnrollment();

        // act
        TestReflection.invoke(individualEnrollment,"setLastUpdatedDateTimeUtcString", new Class[] {String.class}, (String)null);

        // assert
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_042: [The setLastUpdatedDateTimeUtc shall throw IllegalArgumentException if it cannot parse the provided lastUpdatedDateTimeUtc] */
    @Test (expected = IllegalArgumentException.class)
    public void setLastUpdatedDateTimeUtcThrowsOnEmpty() throws Exception
    {
        // arrange
        IndividualEnrollment individualEnrollment = makeStandardEnrollment();

        // act
        TestReflection.invoke(individualEnrollment,"setLastUpdatedDateTimeUtcString", new Class[] {String.class}, (String)"");

        // assert
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_042: [The setLastUpdatedDateTimeUtc shall throw IllegalArgumentException if it cannot parse the provided lastUpdatedDateTimeUtc] */
    @Test (expected = IllegalArgumentException.class)
    public void setLastUpdatedDateTimeUtcThrowsOnInvalid() throws Exception
    {
        // arrange
        IndividualEnrollment individualEnrollment = makeStandardEnrollment();

        // act
        TestReflection.invoke(individualEnrollment,"setLastUpdatedDateTimeUtcString", new Class[] {String.class}, (String)"0000-00-00 00:00:00");

        // assert
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_048: [The setEtag shall store the provided etag.] */
    @Test
    public void setEtagSucceed() throws Exception
    {
        // arrange
        IndividualEnrollment individualEnrollment = makeStandardEnrollment();
        final String newEtag = "NewEtag";
        assertNotEquals(newEtag, TestReflection.getField(individualEnrollment, "etag"));

        // act
        TestReflection.invoke(individualEnrollment, "setEtag", new Class[] {String.class}, newEtag);

        // assert
        assertEquals(newEtag, TestReflection.getField(individualEnrollment, "etag"));
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_34_054: [This function shall return the saved capabilities.] */
    @Test
    public void setDeviceCapabilitiesSucceed() throws Exception
    {
        // arrange
        IndividualEnrollment individualEnrollment = makeStandardEnrollment();
        final DeviceCapabilities capabilities = new DeviceCapabilities();
        assertNotEquals(capabilities, TestReflection.getField(individualEnrollment, "capabilities"));

        // act
        TestReflection.invoke(individualEnrollment, "setCapabilities", new Class[] {DeviceCapabilities.class}, capabilities);

        // assert
        assertEquals(capabilities, TestReflection.getField(individualEnrollment, "capabilities"));
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_21_049: [The IndividualEnrollment shall provide an empty constructor to make GSON happy.] */
    @Test
    public void constructorSucceed() throws Exception
    {
        // act
        IndividualEnrollment individualEnrollment = TestReflection.newInstance(IndividualEnrollment.class);

        // assert
        assertNotNull(individualEnrollment);
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_34_069: [This function shall set the reprovision policy to the value from the json.] */
    @Test
    public void constructorWithJsonSetsReprovisioningPolicy() throws Exception
    {
        // arrange
        final String json = "{\n" +
                "  \"registrationId\": \"" + VALID_REGISTRATION_ID + "\",\n" +
                "  \"reprovisionPolicy\": {\n" +
                "    \"updateHubAssignment\": \"true\",\n" +
                "    \"migrateDeviceData\": \"true\"\n" +
                "  },\n" +
                "  \"attestation\": {\n" +
                "    \"type\": \"tpm\",\n" +
                "    \"tpm\": {\n" +
                "      \"endorsementKey\": \"" + VALID_ENDORSEMENT_KEY + "\",\n" +
                "      \"storageRootKey\": \"" + VALID_STORAGE_ROOT_KEY + "\"\n" +
                "    }\n" +
                "  },\n" +
                "  \"iotHubHostName\": \"" + VALID_IOTHUB_HOST_NAME + "\",\n" +
                "  \"provisioningStatus\": \"enabled\",\n" +
                "  \"createdDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\",\n" +
                "  \"lastUpdatedDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\",\n" +
                "  \"etag\": \"" + VALID_ETAG + "\"\n" +
                "}";

        // act
        IndividualEnrollment individualEnrollment = new IndividualEnrollment(json);

        // assert
        assertNotNull(individualEnrollment.getReprovisionPolicy());
        assertTrue(individualEnrollment.getReprovisionPolicy().getMigrateDeviceData());
        assertTrue(individualEnrollment.getReprovisionPolicy().getUpdateHubAssignment());
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_34_068: [This function shall set the custom allocation definition to the value from the json.] */
    @Test
    public void constructorWithJsonSetsCustomAllocationDefinition() throws Exception
    {
        // arrange
        String expectedWebhookUrl = "https://www.microsoft.com";
        String expectedApiVersion = "2026-11-01";
        final String json = "{\n" +
                "  \"registrationId\": \"" + VALID_REGISTRATION_ID + "\",\n" +
                "  \"customAllocationDefinition\": {\n" +
                "    \"webhookUrl\": \"" + expectedWebhookUrl + "\",\n" +
                "    \"apiVersion\": \"" + expectedApiVersion + "\"\n" +
                "  },\n" +
                "  \"attestation\": {\n" +
                "    \"type\": \"tpm\",\n" +
                "    \"tpm\": {\n" +
                "      \"endorsementKey\": \"" + VALID_ENDORSEMENT_KEY + "\",\n" +
                "      \"storageRootKey\": \"" + VALID_STORAGE_ROOT_KEY + "\"\n" +
                "    }\n" +
                "  },\n" +
                "  \"iotHubHostName\": \"" + VALID_IOTHUB_HOST_NAME + "\",\n" +
                "  \"provisioningStatus\": \"enabled\",\n" +
                "  \"createdDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\",\n" +
                "  \"lastUpdatedDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\",\n" +
                "  \"etag\": \"" + VALID_ETAG + "\"\n" +
                "}";

        // act
        IndividualEnrollment individualEnrollment = new IndividualEnrollment(json);

        // assert
        assertNotNull(individualEnrollment.getCustomAllocationDefinition());
        assertEquals(expectedApiVersion, individualEnrollment.getCustomAllocationDefinition().getApiVersion());
        assertEquals(expectedWebhookUrl, individualEnrollment.getCustomAllocationDefinition().getWebhookUrl());
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_34_067: [This function shall set the allocation policy to the value from the json.] */
    @Test
    public void constructorWithJsonSetsAllocationPolicyGeoLatency() throws Exception
    {
        // arrange
        AllocationPolicy expectedAllocationPolicy = AllocationPolicy.GEOLATENCY;
        String expectedAllocationPolicyString = "geoLatency";
        final String json = "{\n" +
                "  \"registrationId\": \"" + VALID_REGISTRATION_ID + "\",\n" +
                "  \"allocationPolicy\": \"" + expectedAllocationPolicyString + "\",\n" +
                "  \"attestation\": {\n" +
                "    \"type\": \"tpm\",\n" +
                "    \"tpm\": {\n" +
                "      \"endorsementKey\": \"" + VALID_ENDORSEMENT_KEY + "\",\n" +
                "      \"storageRootKey\": \"" + VALID_STORAGE_ROOT_KEY + "\"\n" +
                "    }\n" +
                "  },\n" +
                "  \"iotHubHostName\": \"" + VALID_IOTHUB_HOST_NAME + "\",\n" +
                "  \"provisioningStatus\": \"enabled\",\n" +
                "  \"createdDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\",\n" +
                "  \"lastUpdatedDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\",\n" +
                "  \"etag\": \"" + VALID_ETAG + "\"\n" +
                "}";

        // act
        IndividualEnrollment individualEnrollment = new IndividualEnrollment(json);

        // assert
        assertNotNull(individualEnrollment.getAllocationPolicy());
        assertEquals(expectedAllocationPolicy, individualEnrollment.getAllocationPolicy());
    }

    @Test
    public void constructorWithJsonSetsAllocationPolicyStatic() throws Exception
    {
        // arrange
        AllocationPolicy expectedAllocationPolicy = AllocationPolicy.STATIC;
        String expectedAllocationPolicyString = "static";
        final String json = "{\n" +
                "  \"registrationId\": \"" + VALID_REGISTRATION_ID + "\",\n" +
                "  \"allocationPolicy\": \"" + expectedAllocationPolicyString + "\",\n" +
                "  \"attestation\": {\n" +
                "    \"type\": \"tpm\",\n" +
                "    \"tpm\": {\n" +
                "      \"endorsementKey\": \"" + VALID_ENDORSEMENT_KEY + "\",\n" +
                "      \"storageRootKey\": \"" + VALID_STORAGE_ROOT_KEY + "\"\n" +
                "    }\n" +
                "  },\n" +
                "  \"iotHubHostName\": \"" + VALID_IOTHUB_HOST_NAME + "\",\n" +
                "  \"provisioningStatus\": \"enabled\",\n" +
                "  \"createdDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\",\n" +
                "  \"lastUpdatedDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\",\n" +
                "  \"etag\": \"" + VALID_ETAG + "\"\n" +
                "}";

        // act
        IndividualEnrollment individualEnrollment = new IndividualEnrollment(json);

        // assert
        assertNotNull(individualEnrollment.getAllocationPolicy());
        assertEquals(expectedAllocationPolicy, individualEnrollment.getAllocationPolicy());
    }

    @Test
    public void constructorWithJsonSetsAllocationPolicyCustom() throws Exception
    {
        // arrange
        AllocationPolicy expectedAllocationPolicy = AllocationPolicy.CUSTOM;
        String expectedAllocationPolicyString = "custom";
        final String json = "{\n" +
                "  \"registrationId\": \"" + VALID_REGISTRATION_ID + "\",\n" +
                "  \"allocationPolicy\": \"" + expectedAllocationPolicyString + "\",\n" +
                "  \"attestation\": {\n" +
                "    \"type\": \"tpm\",\n" +
                "    \"tpm\": {\n" +
                "      \"endorsementKey\": \"" + VALID_ENDORSEMENT_KEY + "\",\n" +
                "      \"storageRootKey\": \"" + VALID_STORAGE_ROOT_KEY + "\"\n" +
                "    }\n" +
                "  },\n" +
                "  \"iotHubHostName\": \"" + VALID_IOTHUB_HOST_NAME + "\",\n" +
                "  \"provisioningStatus\": \"enabled\",\n" +
                "  \"createdDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\",\n" +
                "  \"lastUpdatedDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\",\n" +
                "  \"etag\": \"" + VALID_ETAG + "\"\n" +
                "}";

        // act
        IndividualEnrollment individualEnrollment = new IndividualEnrollment(json);

        // assert
        assertNotNull(individualEnrollment.getAllocationPolicy());
        assertEquals(expectedAllocationPolicy, individualEnrollment.getAllocationPolicy());
    }

    @Test
    public void constructorWithJsonSetsAllocationPolicyHashed() throws Exception
    {
        // arrange
        AllocationPolicy expectedAllocationPolicy = AllocationPolicy.HASHED;
        String expectedAllocationPolicyString = "hashed";
        final String json = "{\n" +
                "  \"registrationId\": \"" + VALID_REGISTRATION_ID + "\",\n" +
                "  \"allocationPolicy\": \"" + expectedAllocationPolicyString + "\",\n" +
                "  \"attestation\": {\n" +
                "    \"type\": \"tpm\",\n" +
                "    \"tpm\": {\n" +
                "      \"endorsementKey\": \"" + VALID_ENDORSEMENT_KEY + "\",\n" +
                "      \"storageRootKey\": \"" + VALID_STORAGE_ROOT_KEY + "\"\n" +
                "    }\n" +
                "  },\n" +
                "  \"iotHubHostName\": \"" + VALID_IOTHUB_HOST_NAME + "\",\n" +
                "  \"provisioningStatus\": \"enabled\",\n" +
                "  \"createdDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\",\n" +
                "  \"lastUpdatedDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\",\n" +
                "  \"etag\": \"" + VALID_ETAG + "\"\n" +
                "}";

        // act
        IndividualEnrollment individualEnrollment = new IndividualEnrollment(json);

        // assert
        assertNotNull(individualEnrollment.getAllocationPolicy());
        assertEquals(expectedAllocationPolicy, individualEnrollment.getAllocationPolicy());
    }


    /* SRS_INDIVIDUAL_ENROLLMENT_34_066: [This function shall set the iothubs list to the value from the json.] */
    @Test
    public void constructorWithJsonSetsIotHubs() throws Exception
    {
        // arrange
        final String expectedIotHub1 = "some-iot-hub.azure-devices.net";
        final String expectedIotHub2 = "some-other-iot-hub.azure-devices.net";
        final String json = "{\n" +
                "  \"registrationId\": \"" + VALID_REGISTRATION_ID + "\",\n" +
                "  \"attestation\": {\n" +
                "    \"type\": \"tpm\",\n" +
                "    \"tpm\": {\n" +
                "      \"endorsementKey\": \"" + VALID_ENDORSEMENT_KEY + "\",\n" +
                "      \"storageRootKey\": \"" + VALID_STORAGE_ROOT_KEY + "\"\n" +
                "    }\n" +
                "  },\n" +
                "  \"iotHubHostName\": \"" + VALID_IOTHUB_HOST_NAME + "\",\n" +
                "  \"provisioningStatus\": \"enabled\",\n" +
                "  \"createdDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\",\n" +
                "  \"lastUpdatedDateTimeUtc\": \"" + VALID_DATE_AS_STRING + "\",\n" +
                "  \"iotHubs\": [\"" + expectedIotHub1 + "\", \"" + expectedIotHub2 + "\"],\n" +
                "  \"etag\": \"" + VALID_ETAG + "\"\n" +
                "}";

        // act
        IndividualEnrollment individualEnrollment = new IndividualEnrollment(json);

        // assert
        assertNotNull(individualEnrollment.getIotHubs());
        assertTrue(individualEnrollment.getIotHubs().contains(expectedIotHub1));
        assertTrue(individualEnrollment.getIotHubs().contains(expectedIotHub2));
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_34_060: [This function shall set the allocation policy.] */
    @Test
    public void setAllocationPolicyWorks() throws Exception
    {
        final SymmetricKeyAttestation mockedAttestation = mock(SymmetricKeyAttestation.class);

        //arrange
        AllocationPolicy expectedAllocationPolicy = AllocationPolicy.CUSTOM;
        IndividualEnrollment individualEnrollment = new IndividualEnrollment("1234", mockedAttestation);

        //act
        individualEnrollment.setAllocationPolicy(expectedAllocationPolicy);

        //assert
        assertEquals(expectedAllocationPolicy, individualEnrollment.getAllocationPolicy());
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_34_059: [This function shall get the allocation policy.] */
    @Test
    public void getAllocationPolicyWorks() throws Exception
    {
        final SymmetricKeyAttestation mockedAttestation = mock(SymmetricKeyAttestation.class);

        //arrange
        AllocationPolicy expectedAllocationPolicy = AllocationPolicy.CUSTOM;
        IndividualEnrollment individualEnrollment = new IndividualEnrollment("1234", mockedAttestation);
        TestReflection.setField(individualEnrollment, "allocationPolicy", expectedAllocationPolicy);

        //act
        AllocationPolicy actualAllocationPolicy = individualEnrollment.getAllocationPolicy();

        //assert
        assertEquals(expectedAllocationPolicy, actualAllocationPolicy);
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_34_064: [This function shall set the custom allocation definition.] */
    @Test
    public void setCustomAllocationDefinitionWorks() throws Exception
    {
        final SymmetricKeyAttestation mockedAttestation = mock(SymmetricKeyAttestation.class);

        //arrange
        CustomAllocationDefinition expectedCustomAllocationDefinition = new CustomAllocationDefinition();
        IndividualEnrollment individualEnrollment = new IndividualEnrollment("1234", mockedAttestation);

        //act
        individualEnrollment.setCustomAllocationDefinition(expectedCustomAllocationDefinition);

        //assert
        assertEquals(expectedCustomAllocationDefinition, individualEnrollment.getCustomAllocationDefinition());
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_34_063: [This function shall get the custom allocation definition.] */
    @Test
    public void getCustomAllocationDefinitionWorks() throws Exception
    {
        final SymmetricKeyAttestation mockedAttestation = mock(SymmetricKeyAttestation.class);

        //arrange
        CustomAllocationDefinition expectedCustomAllocationDefinition = new CustomAllocationDefinition();
        IndividualEnrollment individualEnrollment = new IndividualEnrollment("1234", mockedAttestation);
        TestReflection.setField(individualEnrollment, "customAllocationDefinition", expectedCustomAllocationDefinition);

        //act
        CustomAllocationDefinition actualCustomAllocationDefinition = individualEnrollment.getCustomAllocationDefinition();

        //assert
        assertEquals(expectedCustomAllocationDefinition, actualCustomAllocationDefinition);
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_34_058: [This function shall set the reprovision policy.] */
    @Test
    public void setReprovisionPolicyWorks() throws Exception
    {
        final SymmetricKeyAttestation mockedAttestation = mock(SymmetricKeyAttestation.class);

        //arrange
        ReprovisionPolicy expectedReprovisionPolicy = new ReprovisionPolicy();
        IndividualEnrollment individualEnrollment = new IndividualEnrollment("1234", mockedAttestation);

        //act
        individualEnrollment.setReprovisionPolicy(expectedReprovisionPolicy);

        //assert
        assertEquals(expectedReprovisionPolicy, individualEnrollment.getReprovisionPolicy());
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_34_057: [This function shall get the reprovision policy.] */
    @Test
    public void getReprovisionPolicyWorks() throws Exception
    {
        final SymmetricKeyAttestation mockedAttestation = mock(SymmetricKeyAttestation.class);

        //arrange
        ReprovisionPolicy expectedReprovisionPolicy = new ReprovisionPolicy();
        IndividualEnrollment individualEnrollment = new IndividualEnrollment("1234", mockedAttestation);
        TestReflection.setField(individualEnrollment, "reprovisionPolicy", expectedReprovisionPolicy);

        //act
        ReprovisionPolicy actualReprovisionPolicy = individualEnrollment.getReprovisionPolicy();

        //assert
        assertEquals(expectedReprovisionPolicy, actualReprovisionPolicy);
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_34_062: [This function shall set the iothubs list.] */
    @Test
    public void setIotHubsWorks() throws Exception
    {
        final SymmetricKeyAttestation mockedAttestation = mock(SymmetricKeyAttestation.class);

        //arrange
        List<String> expectedIotHubs = new ArrayList<>();
        IndividualEnrollment individualEnrollment = new IndividualEnrollment("1234", mockedAttestation);

        //act
        individualEnrollment.setIotHubs(expectedIotHubs);

        //assert
        assertEquals(expectedIotHubs, individualEnrollment.getIotHubs());
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_34_061: [This function shall get the iothubs list.] */
    @Test
    public void getIotHubsWorks() throws Exception
    {
        final SymmetricKeyAttestation mockedAttestation = mock(SymmetricKeyAttestation.class);

        //arrange
        List<String> expectedIotHubs = new ArrayList<>();
        IndividualEnrollment individualEnrollment = new IndividualEnrollment("1234", mockedAttestation);
        TestReflection.setField(individualEnrollment, "iotHubs", expectedIotHubs);

        //act
        Collection<String> actualIotHubs = individualEnrollment.getIotHubs();

        //assert
        assertEquals(expectedIotHubs, actualIotHubs);
    }
}
