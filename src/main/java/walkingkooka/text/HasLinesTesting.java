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

import walkingkooka.Cast;
import walkingkooka.test.Testing;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;

public interface HasLinesTesting extends Testing {

    default <T extends HasLines<T>> void linesAndCheck(final T has,
                                                       final List<T> expected) {
        this.checkEquals(
            expected,
            has.lines(),
            has::toString
        );
    }

    default void lineBreakAndCheck(final HasLines<?> has,
                                   final int index,
                                   final boolean expected) {
        this.checkEquals(
            expected,
            has.lineBreak(index),
            () -> "index " + index
        );
    }

    default void lastLineBreakAndCheck(final HasLines<?> has) {
        this.setLineBreakAndCheck(
            Cast.to(has),
            has.size(),
            Cast.to(
                has.setLineBreak(
                    has.size()
                )
            )
        );
    }

    default <T extends HasLines<T>> void setLineBreakAndCheck(final T has,
                                                              final int index,
                                                              final T expected) {
        final T after = has.setLineBreak(index);

        if (has.equals(expected)) {
            assertSame(
                expected,
                after,
                () -> "setLineBreak " + index
            );
        } else {
            this.checkEquals(
                expected,
                after,
                () -> "setLineBreak " + index
            );
        }

        this.lineBreakAndCheck(
            after,
            index,
            true
        );
    }

    default <T extends HasLines<T>> void setOrRemoveLineBreakAndCheck(final T has,
                                                                      final int index,
                                                                      final boolean lineBreak,
                                                                      final T expected) {
        final T after = has.setOrRemoveLineBreak(
            index,
            lineBreak
        );

        if (has.equals(expected)) {
            assertSame(
                expected,
                after,
                () -> "setLineBreak " + index + " " + lineBreak
            );
        } else {
            this.checkEquals(
                expected,
                after,
                () -> "setLineBreak " + index + " " + lineBreak
            );
        }

        this.lineBreakAndCheck(
            after,
            index,
            lineBreak
        );
    }

    default <T extends HasLines<T>> void removeLineBreakAndCheck(final T has,
                                                                 final int index,
                                                                 final T expected) {
        final T after = has.removeLineBreak(
            index
        );

        if (has.equals(expected)) {
            assertSame(
                expected,
                after,
                () -> "removeLineBreak " + index
            );
        } else {
            this.checkEquals(
                expected,
                after,
                () -> "removeLineBreak " + index
            );
        }

        this.lineBreakAndCheck(
            after,
            index,
            false
        );
    }
}
