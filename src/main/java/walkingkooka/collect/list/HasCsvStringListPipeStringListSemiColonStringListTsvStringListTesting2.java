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

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

public interface HasCsvStringListPipeStringListSemiColonStringListTsvStringListTesting2<T extends HasCsvStringListPipeStringListSemiColonStringListTsvStringList> extends HasCsvStringListPipeStringListSemiColonStringListTsvStringListTesting {

    @Test
    default void testToDelimiterStringListWithNullDelimiterSeparatedValuesKindFails() {
        assertThrows(
            NullPointerException.class,
            () -> this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList()
                .toDelimiterStringList(null)
        );
    }

    @Test
    default void testCsvStringListAndTsvStringListRoundtrip() {
        final T has = this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList();

        this.csvStringListAndCheck(
            has,
            has.tsvStringList()
                .csvStringList()
        );
    }

    @Test
    default void testPipeStringListAndTsvStringListRoundtrip() {
        final T has = this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList();

        this.pipeStringListAndCheck(
            has,
            has.csvStringList()
                .pipeStringList()
        );
    }

    @Test
    default void testSemiColonStringListAndTsvStringListRoundtrip() {
        final T has = this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList();

        this.semiColonStringListAndCheck(
            has,
            has.csvStringList()
                .semiColonStringList()
        );
    }

    @Test
    default void testTsvStringListAndCsvStringListRoundtrip() {
        final T has = this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList();

        this.tsvStringListAndCheck(
            has,
            has.csvStringList()
                .tsvStringList()
        );
    }

    T createHasCsvStringListPipeStringListSemiColonStringListTsvStringList();
}
