// Copyright (c) Microsoft. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

package com.microsoft.azure.sdk.iot.test;

import org.junit.Test;
import java.io.IOException;
import static org.junit.Assert.*;

public class TestReflectionTest
{
    private static class Parent
    {
        private String inherited = "initial";
        private String describe(Number number) { return inherited + number; }
    }

    private static class Subject extends Parent
    {
        private static String staticField = "static";
        private final String value;
        private Subject(String value) { this.value = value; }
        private Subject(Integer value) { this.value = "integer"; }
        private String fail() throws IOException { throw new IOException("original"); }
        private class Inner
        {
            private String value() { return value; }
        }
    }

    @Test
    public void accessesInheritedAndStaticFields()
    {
        Subject subject = TestReflection.newInstance(Subject.class, "value");
        TestReflection.setField(subject, "inherited", "changed");
        assertEquals("changed", TestReflection.getField(subject, "inherited"));
        assertEquals("static", TestReflection.getField(Subject.class, "staticField"));
        assertEquals("changed7", TestReflection.invoke(subject, "describe", 7));
    }

    @Test
    public void resolvesExplicitAndTypedNullConstructors()
    {
        Subject explicit = TestReflection.newInstance(Subject.class, new Class<?>[] {String.class}, (Object) null);
        Subject inferred = TestReflection.newInstance(Subject.class, String.class);
        assertNull(TestReflection.getField(explicit, "value"));
        assertNull(TestReflection.getField(inferred, "value"));
    }

    @Test
    public void constructsNonPublicInnerClass()
    {
        Subject subject = TestReflection.newInstance(Subject.class, "inner");
        Object inner = TestReflection.newInnerInstance("Inner", subject);
        assertEquals("inner", TestReflection.invoke(inner, "value"));
    }

    @Test
    public void preservesInvocationExceptionType()
    {
        Subject subject = TestReflection.newInstance(Subject.class, "value");
        IOException error = assertThrows(IOException.class, () -> TestReflection.invoke(subject, "fail"));
        assertEquals("original", error.getMessage());
    }

    @Test
    public void rejectsMissingMembers()
    {
        Subject subject = TestReflection.newInstance(Subject.class, "value");
        assertThrows(IllegalArgumentException.class, () -> TestReflection.getField(subject, "missing"));
        assertThrows(IllegalArgumentException.class, () -> TestReflection.invoke(subject, "missing"));
    }
}
