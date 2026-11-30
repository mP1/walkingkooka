/*
 * Copyright 2019 Miroslav Pokorny (github.com/mP1)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package walkingkooka;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;

public final class ToStringBuilderAppenderScalarBooleanTest extends ToStringBuilderAppenderScalarTestCase<ToStringBuilderAppenderScalarBoolean, Boolean> {

    @Test
    public void testWithTrueSingleton() {
        assertSame(
            ToStringBuilderAppenderScalarBoolean.with(true),
            ToStringBuilderAppenderScalarBoolean.with(true)
        );
    }

    @Test
    public void testWithFalseSingleton() {
        assertSame(
            ToStringBuilderAppenderScalarBoolean.with(false),
            ToStringBuilderAppenderScalarBoolean.with(false)
        );
    }
    
    @Override
    void append(final ToStringBuilder builder,
                final Boolean value) {
        builder.append((boolean) value);
    }

    @Override
    void value(final ToStringBuilder builder,
               final Boolean value) {
        builder.value((boolean) value);
    }

    @Override
    Boolean defaultValue() {
        return false;
    }

    @Override
    Boolean value1() {
        return true;
    }

    @Override
    Boolean value2() {
        return true;
    }

    @Override
    String defaultAppendToString(final Boolean value) {
        return this.defaultValueToString(value);
    }

    @Override
    String defaultValueToString(final Boolean value) {
        return "false";
    }

    @Override
    String value1ToString() {
        return "true";
    }

    @Override
    String value2ToString() {
        return "true";
    }

    @Test
    public void testDisabledSkipIfDefaultsFalseValue() {
        this.buildAndCheck(
            this.builder()
                .disable(ToStringBuilderOption.SKIP_IF_DEFAULT_VALUE)
                .value(false),
            "false"
        );
    }

    @Test
    public void testDisabledSkipIfDefaultsTrueValue() {
        this.buildAndCheck(
            this.builder()
                .disable(ToStringBuilderOption.SKIP_IF_DEFAULT_VALUE)
                .value(true),
            "true"
        );
    }

    @Test
    public void testDisabledSkipIfDefaultsLabelFalseValue() {
        this.buildAndCheck(
            this.builder()
                .disable(ToStringBuilderOption.SKIP_IF_DEFAULT_VALUE)
                .label(LABEL1)
                .value(false),
            "Label1< LABEL1-SEPARATOR >false"
        );
    }

    @Test
    public void testDisabledSkipIfDefaultsLabelTrueValue() {
        this.buildAndCheck(
            this.builder()
                .disable(ToStringBuilderOption.SKIP_IF_DEFAULT_VALUE)
                .label(LABEL1)
                .value(true),
            "Label1< LABEL1-SEPARATOR >true"
        );
    }

    @Test
    public void testEnabledSkipIfDefaultsLabelTrueFalse() {
        this.buildAndCheck(
            this.builder()
                .label(LABEL1) // only includes label because SKIP_IF_DEFAULT_VALUE
                .value(true)
                .value(false), // not included because SKIP_IF_DEFAULT_VALUE
            "Label1"
        );
    }

    @Test
    public void testEnabledSkipIfDefaultsLabelTrueFalseTrue() {
        this.buildAndCheck(
            this.builder()
                .label(LABEL1)
                .value(true)
                .value(false)
                .value(true),
            "Label1< SEPARATOR >true"
        );
    }

    @Test
    public void testEnabledSkipIfDefaultsLabelTrueLabelTrue() {
        this.buildAndCheck(
            this.builder()
                .label(LABEL1)
                .value(true)
                .label(LABEL2)
                .value(true),
            "Label1< SEPARATOR >label2"
        );
    }

    // ClassTesting......................................................................................................

    @Override
    public Class<ToStringBuilderAppenderScalarBoolean> type() {
        return ToStringBuilderAppenderScalarBoolean.class;
    }
}
