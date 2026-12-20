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

package walkingkooka.text;

import java.util.List;

/**
 * Supports a collection of values to also support {@link LineEnding} as the separator rather than the normal separator.
 */
public interface SupportsLineBreakDelimiter<T extends SupportsLineBreakDelimiter<T>>
    extends HasLineBreakDelimiter {

    /**
     * Mark the last value as terminated by a line break rather than the default separator.
     */
    default T lastLineBreak() {
        final int position = this.size() - 1;
        if (position < 0) {
            throw new IllegalStateException("Missing last value, cannot mark LineBreak");
        }

        return this.setLineBreak(position);
    }

    /**
     * Returns a {@link SupportsLineBreakDelimiter} without a link break set to the true at the given position.
     */
    T setLineBreak(final int index);

    /**
     * Returns a {@link SupportsLineBreakDelimiter} without a link break at the given position.
     */
    T removeLineBreak(final int index);

    default T setOrRemoveLineBreak(final int index,
                                   final boolean lineBreak) {
        return lineBreak ?
            this.removeLineBreak(index) :
            this.setLineBreak(index);
    }

    /**
     * Returns a {@link SupportsLineBreakDelimiter} with all line breaks cleared.
     */
    T clearAllLineBreaks();

    /**
     * Returns a {@link SupportsLineBreakDelimiter} with all line breaks set. Line endings will be appended to each
     * {@link String} when producing text.
     */
    T setAllLineBreaks();

    /**
     * Returns a {@link List} containing all the lines.
     */
    List<T> lines();
}
