// Copyright (c) Microsoft. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

package com.microsoft.azure.sdk.iot.provisioning.service.configs;

import org.junit.Test;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import org.mockito.MockedStatic;
import org.mockito.MockedConstruction;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.AdditionalAnswers.delegatesTo;
import com.microsoft.azure.sdk.iot.provisioning.service.Helpers;

import java.util.Date;
import java.util.HashMap;

import static org.junit.Assert.*;

/**
 * Unit tests for Device Provisioning Service TwinMetadata
 * 100% methods, 100% lines covered
 */
public class TwinMetadataTest
{
    /* SRS_TWIN_METADATA_21_001: [The constructor shall parse the provided `lastUpdated` String to the Date and store it as the TwinMetadata lastUpdated.] */
    @Test
    public void constructorParseLastUpdatedSucceed() throws Exception
    {
        // arrange
        String lastUpdated = "2017-09-21T02:07:44.238Z";

        // act
        TwinMetadata twinMetadata = TestReflection.newInstance(TwinMetadata.class, new Class[] {String.class, Integer.class}, lastUpdated, 5);

        // assert
        assertNotNull(twinMetadata);
        Helpers.assertDateWithError((Date)TestReflection.getField(twinMetadata, "lastUpdated"), lastUpdated);
    }

    /* SRS_TWIN_METADATA_21_001: [The constructor shall parse the provided `lastUpdated` String to the Date and store it as the TwinMetadata lastUpdated.] */
    @Test
    public void constructorLastUpdatedNullSucceed() throws Exception
    {
        // arrange
        String lastUpdated = null;

        // act
        TwinMetadata twinMetadata = TestReflection.newInstance(TwinMetadata.class, new Class[] {String.class, Integer.class}, lastUpdated, 5);

        // assert
        assertNotNull(twinMetadata);
        assertNull(TestReflection.getField(twinMetadata, "lastUpdated"));
    }

    /* SRS_TWIN_METADATA_21_001: [The constructor shall parse the provided `lastUpdated` String to the Date and store it as the TwinMetadata lastUpdated.] */
    @Test
    public void constructorLastUpdatedEmptySucceed() throws Exception
    {
        // arrange
        String lastUpdated = "";

        // act
        TwinMetadata twinMetadata = TestReflection.newInstance(TwinMetadata.class, new Class[] {String.class, Integer.class}, lastUpdated, 5);

        // assert
        assertNotNull(twinMetadata);
        assertNull(TestReflection.getField(twinMetadata, "lastUpdated"));
    }

    /* SRS_TWIN_METADATA_21_002: [The constructor shall throw IllegalArgumentException if it cannot convert the provided `lastUpdated` String to Date.] */
    @Test (expected = IllegalArgumentException.class)
    public void constructorLastUpdatedInvalidSucceed() throws Exception
    {
        // arrange
        String lastUpdated = "This is a invalid date";

        // act
        TestReflection.newInstance(TwinMetadata.class, new Class[] {String.class, Integer.class}, lastUpdated, 5);

        // assert
    }

    /* SRS_TWIN_METADATA_21_003: [The constructor shall store the provided lastUpdatedVersion as is.] */
    @Test
    public void constructorPositiveLastUpdatedVersionSucceed() throws Exception
    {
        // arrange
        Integer lastUpdatedVersion = 5;

        // act
        TwinMetadata twinMetadata = TestReflection.newInstance(TwinMetadata.class, new Class[] {String.class, Integer.class}, "2017-09-21T02:07:44.238Z", lastUpdatedVersion);

        // assert
        assertNotNull(twinMetadata);
        assertEquals(lastUpdatedVersion, TestReflection.getField(twinMetadata, "lastUpdatedVersion"));
    }

    /* SRS_TWIN_METADATA_21_003: [The constructor shall store the provided lastUpdatedVersion as is.] */
    @Test
    public void constructorNegativeLastUpdatedVersionSucceed() throws Exception
    {
        // arrange
        Integer lastUpdatedVersion = -5;

        // act
        TwinMetadata twinMetadata = TestReflection.newInstance(TwinMetadata.class, new Class[] {String.class, Integer.class}, "2017-09-21T02:07:44.238Z", lastUpdatedVersion);

        // assert
        assertNotNull(twinMetadata);
        assertEquals(lastUpdatedVersion, TestReflection.getField(twinMetadata, "lastUpdatedVersion"));
    }

    /* SRS_TWIN_METADATA_21_003: [The constructor shall store the provided lastUpdatedVersion as is.] */
    @Test
    public void constructorLastUpdatedVersionNullSucceed() throws Exception
    {
        // arrange
        Integer lastUpdatedVersion = null;

        // act
        TwinMetadata twinMetadata = TestReflection.newInstance(TwinMetadata.class, new Class[] {String.class, Integer.class}, "2017-09-21T02:07:44.238Z", lastUpdatedVersion);

        // assert
        assertNotNull(twinMetadata);
        assertNull(TestReflection.getField(twinMetadata, "lastUpdatedVersion"));
    }

    /* SRS_TWIN_METADATA_21_004: [The tryExtractFromMap shall return null if the provided metadata is not a Map.] */
    @Test
    public void tryExtractFromMapNotMapSucceed() throws Exception
    {
        // arrange
        Object metadata = "This is not a Map";

        // act
        TwinMetadata twinMetadata = TestReflection.invoke(TwinMetadata.class, "tryExtractFromMap", new Class[] {Object.class}, metadata);

        // assert
        assertNull(twinMetadata);
    }

    /* SRS_TWIN_METADATA_21_005: [If the provide metadata contains date or version, the tryExtractFromMap shall return a new instance of TwinMetadata with this information.] */
    @Test
    public void tryExtractFromMapDateSucceed() throws Exception
    {
        // arrange
        String lastUpdated = "2017-09-21T02:07:44.238Z";
        Object metadata = new HashMap<String, Object>()
        {
            {
                put("key1", "value1");
                put("$lastUpdated", lastUpdated);
                put("key2", "value2");
            }
        };

        // act
        TwinMetadata twinMetadata = TestReflection.invoke(TwinMetadata.class, "tryExtractFromMap", new Class[] {Object.class}, metadata);

        // assert
        assertNotNull(twinMetadata);
        Helpers.assertDateWithError((Date)TestReflection.getField(twinMetadata, "lastUpdated"), lastUpdated);
    }

    /* SRS_TWIN_METADATA_21_005: [If the provide metadata contains date or version, the tryExtractFromMap shall return a new instance of TwinMetadata with this information.] */
    @Test
    public void tryExtractFromMapVersionSucceed() throws Exception
    {
        // arrange
        Integer lastUpdatedVersion = 10;
        Object metadata = new HashMap<String, Object>()
        {
            {
                put("key1", "value1");
                put("$lastUpdatedVersion", lastUpdatedVersion);
                put("key2", "value2");
            }
        };

        // act
        TwinMetadata twinMetadata = TestReflection.invoke(TwinMetadata.class, "tryExtractFromMap", new Class[] {Object.class}, metadata);

        // assert
        assertNotNull(twinMetadata);
        assertEquals(lastUpdatedVersion, TestReflection.getField(twinMetadata, "lastUpdatedVersion"));
    }

    /* SRS_TWIN_METADATA_21_005: [If the provide metadata contains date or version, the tryExtractFromMap shall return a new instance of TwinMetadata with this information.] */
    @Test
    public void tryExtractFromMapDateAndVersionSucceed() throws Exception
    {
        // arrange
        String lastUpdated = "2017-09-21T02:07:44.238Z";
        Integer lastUpdatedVersion = 10;
        Object metadata = new HashMap<String, Object>()
        {
            {
                put("key1", "value1");
                put("$lastUpdated", lastUpdated);
                put("key2", "value2");
                put("$lastUpdatedVersion", lastUpdatedVersion);
            }
        };

        // act
        TwinMetadata twinMetadata = TestReflection.invoke(TwinMetadata.class, "tryExtractFromMap", new Class[] {Object.class}, metadata);

        // assert
        assertNotNull(twinMetadata);
        Helpers.assertDateWithError((Date)TestReflection.getField(twinMetadata, "lastUpdated"), lastUpdated);
        assertEquals(lastUpdatedVersion, TestReflection.getField(twinMetadata, "lastUpdatedVersion"));
    }

    /* SRS_TWIN_METADATA_21_005: [If the provide metadata contains date or version, the tryExtractFromMap shall return a new instance of TwinMetadata with this information.] */
    @Test
    public void tryExtractFromMapMinDateAndVersionSucceed() throws Exception
    {
        // arrange
        String lastUpdated = "0000-00-00T00:00:00.000Z";
        Integer lastUpdatedVersion = 10;
        Object metadata = new HashMap<String, Object>()
        {
            {
                put("key1", "value1");
                put("$lastUpdated", lastUpdated);
                put("key2", "value2");
                put("$lastUpdatedVersion", lastUpdatedVersion);
            }
        };

        // act
        TwinMetadata twinMetadata = TestReflection.invoke(TwinMetadata.class, "tryExtractFromMap", new Class[] {Object.class}, metadata);

        // assert
        assertNotNull(twinMetadata);
        Helpers.assertDateWithError((Date)TestReflection.getField(twinMetadata, "lastUpdated"), lastUpdated);
        assertEquals(lastUpdatedVersion, TestReflection.getField(twinMetadata, "lastUpdatedVersion"));
    }

    /* SRS_TWIN_METADATA_21_005: [If the provide metadata contains date or version, the tryExtractFromMap shall return a new instance of TwinMetadata with this information.] */
    @Test
    public void tryExtractFromMapNoMetadataSucceed() throws Exception
    {
        // arrange
        Object metadata = new HashMap<String, Object>()
        {
            {
                put("key1", "value1");
                put("key2", "value2");
            }
        };

        // act
        TwinMetadata twinMetadata = TestReflection.invoke(TwinMetadata.class, "tryExtractFromMap", new Class[] {Object.class}, metadata);

        // assert
        assertNull(twinMetadata);
    }

    /* SRS_TWIN_METADATA_21_006: [The tryExtractFromMap shall throw IllegalArgumentException if it cannot convert the provided `lastUpdated` String to Date or the version in a Number.] */
    @Test (expected = IllegalArgumentException.class)
    public void tryExtractFromMapValidDateAndInvalidVersionSucceed() throws Exception
    {
        // arrange
        String lastUpdated = "2017-09-21T02:07:44.238Z";
        String lastUpdatedVersion = "This is not a Number";
        Object metadata = new HashMap<String, Object>()
        {
            {
                put("key1", "value1");
                put("$lastUpdated", lastUpdated);
                put("key2", "value2");
                put("$lastUpdatedVersion", lastUpdatedVersion);
            }
        };

        // act
        TwinMetadata twinMetadata = TestReflection.invoke(TwinMetadata.class, "tryExtractFromMap", new Class[] {Object.class}, metadata);

        // assert
        assertNotNull(twinMetadata);
        Helpers.assertDateWithError((Date)TestReflection.getField(twinMetadata, "lastUpdated"), lastUpdated);
        assertNull(TestReflection.getField(twinMetadata, "lastUpdatedVersion"));
    }

    /* SRS_TWIN_METADATA_21_006: [The tryExtractFromMap shall throw IllegalArgumentException if it cannot convert the provided `lastUpdated` String to Date or the version in a Number.] */
    @Test (expected = IllegalArgumentException.class)
    public void tryExtractFromMapThrowsOnInvalidDateAndValidVersion() throws Exception
    {
        // arrange
        String lastUpdated = "This is not a valid date";
        Integer lastUpdatedVersion = 10;
        Object metadata = new HashMap<String, Object>()
        {
            {
                put("key1", "value1");
                put("$lastUpdated", lastUpdated);
                put("key2", "value2");
                put("$lastUpdatedVersion", lastUpdatedVersion);
            }
        };

        // act
        TestReflection.invoke(TwinMetadata.class, "tryExtractFromMap", new Class[] {Object.class}, metadata);

        // assert
    }

    /* SRS_TWIN_METADATA_21_006: [The tryExtractFromMap shall throw IllegalArgumentException if it cannot convert the provided `lastUpdated` String to Date or the version in a Number.] */
    @Test (expected = IllegalArgumentException.class)
    public void tryExtractFromMapInvalidDateAndInvalidVersionSucceed() throws Exception
    {
        // arrange
        String lastUpdated = "This is not a date";
        String lastUpdatedVersion = "This is not a Number";
        Object metadata = new HashMap<String, Object>()
        {
            {
                put("key1", "value1");
                put("$lastUpdated", lastUpdated);
                put("key2", "value2");
                put("$lastUpdatedVersion", lastUpdatedVersion);
            }
        };

        // act
        TestReflection.invoke(TwinMetadata.class, "tryExtractFromMap", new Class[] {Object.class}, metadata);

        // assert
    }

    /* SRS_TWIN_METADATA_21_007: [The getLastUpdatedVersion shall return the stored lastUpdatedVersion.] */
    /* SRS_TWIN_METADATA_21_008: [The getLastUpdated shall return the stored lastUpdated.] */
    @Test
    public void GettersSucceed() throws Exception
    {
        // arrange
        String lastUpdated = "2017-09-21T02:07:44.238Z";
        Integer lastUpdatedVersion = 10;
        Object metadata = new HashMap<String, Object>()
        {
            {
                put("key1", "value1");
                put("$lastUpdated", lastUpdated);
                put("key2", "value2");
                put("$lastUpdatedVersion", lastUpdatedVersion);
            }
        };
        TwinMetadata twinMetadata = TestReflection.invoke(TwinMetadata.class, "tryExtractFromMap", new Class[] {Object.class}, metadata);

        // act - assert
        Helpers.assertDateWithError(twinMetadata.getLastUpdated(), lastUpdated);
        assertEquals(lastUpdatedVersion, twinMetadata.getLastUpdatedVersion());
    }

    /* SRS_TWIN_METADATA_21_009: [The toJsonElement shall return a JsonElement with the information in this class in a JSON format.] */
    @Test
    public void toJsonElementSucceed() throws Exception
    {
        // arrange
        String lastUpdated = "2017-09-21T02:07:44.238Z";
        Integer lastUpdatedVersion = 10;
        Object metadata = new HashMap<String, Object>()
        {
            {
                put("key1", "value1");
                put("$lastUpdated", lastUpdated);
                put("key2", "value2");
                put("$lastUpdatedVersion", lastUpdatedVersion);
            }
        };
        String expectedJson = "{\"$lastUpdated\":\"" + lastUpdated + "\",\"$lastUpdatedVersion\":" + lastUpdatedVersion + "}";
        TwinMetadata twinMetadata = TestReflection.invoke(TwinMetadata.class, "tryExtractFromMap", new Class[] {Object.class}, metadata);

        // act - assert
        Helpers.assertJson(TestReflection.invoke(twinMetadata, "toJsonElement").toString(), expectedJson);
    }

    /* SRS_TWIN_METADATA_21_009: [The toJsonElement shall return a JsonElement with the information in this class in a JSON format.] */
    @Test
    public void toJsonElementNoDateSucceed() throws Exception
    {
        // arrange
        Integer lastUpdatedVersion = 10;
        Object metadata = new HashMap<String, Object>()
        {
            {
                put("key1", "value1");
                put("key2", "value2");
                put("$lastUpdatedVersion", lastUpdatedVersion);
            }
        };
        String expectedJson = "{\"$lastUpdatedVersion\":" + lastUpdatedVersion + "}";
        TwinMetadata twinMetadata = TestReflection.invoke(TwinMetadata.class, "tryExtractFromMap", new Class[] {Object.class}, metadata);

        // act - assert
        Helpers.assertJson(TestReflection.invoke(twinMetadata, "toJsonElement").toString(), expectedJson);
    }

    /* SRS_TWIN_METADATA_21_009: [The toJsonElement shall return a JsonElement with the information in this class in a JSON format.] */
    @Test
    public void toJsonElementNoVersionSucceed() throws Exception
    {
        // arrange
        String lastUpdated = "2017-09-21T02:07:44.238Z";
        Object metadata = new HashMap<String, Object>()
        {
            {
                put("key1", "value1");
                put("$lastUpdated", lastUpdated);
                put("key2", "value2");
            }
        };
        String expectedJson = "{\"$lastUpdated\":\"" + lastUpdated + "\"}";
        TwinMetadata twinMetadata = TestReflection.invoke(TwinMetadata.class, "tryExtractFromMap", new Class[] {Object.class}, metadata);

        // act - assert
        Helpers.assertJson(TestReflection.invoke(twinMetadata, "toJsonElement").toString(), expectedJson);
    }

}
