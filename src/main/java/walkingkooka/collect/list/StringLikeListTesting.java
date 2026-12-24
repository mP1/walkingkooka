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

public interface StringLikeListTesting extends ListTesting {

    default void getCharacterAndCheck(final StringLikeList list,
                                      final int index,
                                      final Character expected) {
        this.checkEquals(
            expected,
            list.getCharacter(index),
            () -> "getCharacter " + index
        );
    }

    default void getCharacterOrNullAndCheck(final StringLikeList list,
                                            final int index) {
        this.getCharacterOrNullAndCheck(
            list,
            index,
            null
        );
    }

    default void getCharacterOrNullAndCheck(final StringLikeList list,
                                            final int index,
                                            final Character expected) {
        this.checkEquals(
            expected,
            list.getCharacterOrNull(index),
            () -> "getCharacterOrNull " + index
        );
    }

    default void getStringOrEmptyAndCheck(final StringLikeList list,
                                          final int index) {
        this.getStringOrEmptyAndCheck(
            list,
            index,
            null
        );
    }

    default void getStringOrEmptyAndCheck(final StringLikeList list,
                                          final int index,
                                          final String expected) {
        this.checkEquals(
            expected,
            list.getStringOrEmpty(index),
            () -> "getStringOrEmpty " + index
        );
    }

    default void getStringOrNullAndCheck(final StringLikeList list,
                                         final int index) {
        this.getStringOrNullAndCheck(
            list,
            index,
            null
        );
    }

    default void getStringOrNullAndCheck(final StringLikeList list,
                                         final int index,
                                         final String expected) {
        this.checkEquals(
            expected,
            list.getStringOrNull(index),
            () -> "getStringOrNull " + index
        );
    }
}
