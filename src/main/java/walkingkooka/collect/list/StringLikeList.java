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

import walkingkooka.EmptyTextException;
import walkingkooka.text.CharSequences;

import java.util.List;
import java.util.Optional;
import java.util.function.IntFunction;

/**
 * A {@link List} containing only {@link String} elements which may or may not be null.<br>
 * Various helpers are available.
 */
public interface StringLikeList extends List<String> {

    /**
     * Helper that gets the {@link String} and verifies it is a single character and returns {@link Character}.
     * Any {@link String strings} that are empty or have more than one character will throw a {@link IllegalArgumentException}.
     */
    default Character getCharacter(final int index) {
        try {
            return CharSequences.toCharacter(
                this.get(index)
            );
        } catch (final EmptyTextException rethrow) {
            throw rethrow.setLabel(
                Optional.of(
                    String.valueOf(index)
                )
            );
        }
    }

    /**
     * Getter that returns null if the index is after the end of this list. Negative indices are passed to {@link #get(int)}.
     * This never throws {@link IndexOutOfBoundsException}.
     */
    default Character getCharacterOrNull(final int index) {
        return this.getOrNull(
            index,
            this::getCharacter
        );
    }

    /**
     * Getter that returns {@link String empty String} if the index is after the end of this list or the existing null
     * is null.
     * <br>
     * Negative indices are passed to {@link #get(int)}. This never throws {@link IndexOutOfBoundsException}.
     */
    default String getStringOrEmpty(final int index) {
        return CharSequences.nullToEmpty(
            this.getStringOrNull(index)
        ).toString();
    }

    /**
     * Getter that returns null if the index is after the end of this list. Negative indices are passed to {@link #get(int)}.
     * This never throws {@link IndexOutOfBoundsException}.
     */
    default String getStringOrNull(final int index) {
        return this.getOrNull(
            index,
            this::get
        );
    }

    private <T> T getOrNull(final int index,
                            final IntFunction<T> getter) {
        return index < this.size() ?
            getter.apply(index) :
            null;
    }
}
