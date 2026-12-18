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

import walkingkooka.build.Builder;

/**
 * A {@link Builder} that may be used to build a {@link DelimiterStringList}
 */
public interface DelimiterStringListBuilder<T extends DelimiterStringList> extends HasDelimiterSeparatedValuesKind,
    Builder<T> {

    /**
     * Adds a new {@link String} token, terminating the previous token with a separator if a {@link #newLine()},
     * {@link #carriageReturn()} or {@link #carriageReturnNewLine()} was not added.
     */
    void token(final String string);

    /**
     * Equivalent to adding an empty {@link #token(String)}.
     */
    void separator();

    void newLine();

    void carriageReturn();

    default void carriageReturnNewLine() {
        this.carriageReturn();
        this.newLine();
    }
}
