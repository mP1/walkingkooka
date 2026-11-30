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

import walkingkooka.text.CharSequences;

final class ToStringBuilderAppenderScalarBoolean extends ToStringBuilderAppenderScalar<Boolean> {

    static ToStringBuilderAppenderScalarBoolean with(final boolean value) {
        return value ?
            TRUE :
            FALSE;
    }

    private final static ToStringBuilderAppenderScalarBoolean TRUE = new ToStringBuilderAppenderScalarBoolean(true);

    private final static ToStringBuilderAppenderScalarBoolean FALSE = new ToStringBuilderAppenderScalarBoolean(false);

    private ToStringBuilderAppenderScalarBoolean(final boolean value) {
        super(value);
    }

    @Override //
    void append0(final ToStringBuilder builder) {
        // if value=true & SKIP_IF_DEFAULT_VALUE & LABEL is present append only label
        // https://github.com/mP1/walkingkooka/issues/2525
        if (this.value && CharSequences.isNotNullOrEmpty(builder.label) && builder.option(ToStringBuilderOption.SKIP_IF_DEFAULT_VALUE)) {
            final StringBuilder buffer = builder.buffer;

            final int beforeLabelLength = buffer.length();

            builder.mode.beforeLabel(builder);
            builder.append(builder.label);

            final String after = this.beforeValue(builder);

            // skip this.value
            builder.mode = builder.mode.value();

            this.afterValue(after, builder);

            builder.trimBufferIfNecessary(beforeLabelLength);
        } else {

            // normal handling of label and value
            this.appendLabelAndValue(builder);
        }
    }

    @Override
    boolean isDefaultValue() {
        return this.value == false;
    }

    @SuppressWarnings("UnnecessaryUnboxing")
    @Override
    void value(final ToStringBuilder builder) {
        builder.buffer.append(
            this.value.booleanValue() ?
                ToStringBuilder.DEFAULT_TRUE_VALUE :
                ToStringBuilder.DEFAULT_FALSE_VALUE
        );
        builder.mode = builder.mode.value();
    }
}
