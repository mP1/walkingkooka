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

package walkingkooka.collect.list;

import walkingkooka.Cast;
import walkingkooka.build.BuilderException;

import java.util.List;
import java.util.function.Function;

final class DelimiterStringListBuilderImpl<T extends DelimiterStringList> implements DelimiterStringListBuilder<T> {

    static <T extends DelimiterStringList> DelimiterStringListBuilderImpl<T> empty(final DelimiterSeparatedValuesKind<?> delimiterSeparatedValuesKind) {
        return new DelimiterStringListBuilderImpl<>(delimiterSeparatedValuesKind);
    }

    private DelimiterStringListBuilderImpl(final DelimiterSeparatedValuesKind<?> delimiterSeparatedValuesKind) {
        super();

        this.delimiterSeparatedValuesKind = delimiterSeparatedValuesKind;

        this.strings = Lists.array();
    }

    // DelimiterStringListBuilder.......................................................................................

    @Override
    public void token(final String string) {
        this.strings.add(
            DelimiterStringListImplElement.string(string)
        );
    }

    @Override
    public void separator() {
        this.setLastString(
            DelimiterStringListImplElement::removeLineBreak
        );
    }

    @Override
    public void endOfLine() {
        this.setLastString(
            DelimiterStringListImplElement::setLineBreak
        );
    }

    /**
     * Function used to flip/set/clear the line ending or separator for the last {@link String}
     */
    private void setLastString(final Function<DelimiterStringListImplElement, DelimiterStringListImplElement> mapper) {
        final List<DelimiterStringListImplElement> strings = this.strings;
        if (strings.isEmpty()) {
            throw new IllegalStateException("Missing token");
        } else {
            final int index = strings.size() - 1;

            strings.set(
                index,
                mapper.apply(
                    strings.get(index)
                )
            );
        }
    }

    // Buildable........................................................................................................

    @Override
    public T build() throws BuilderException {
        return Cast.to(
            this.delimiterSeparatedValuesKind()
                .newInstance.apply(this.strings)
        );
    }

    private final List<DelimiterStringListImplElement> strings;

    // HasDelimiterSeparatedValuesKind..................................................................................

    @Override
    public DelimiterSeparatedValuesKind<?> delimiterSeparatedValuesKind() {
        return this.delimiterSeparatedValuesKind;
    }

    private final DelimiterSeparatedValuesKind<?> delimiterSeparatedValuesKind;
}
