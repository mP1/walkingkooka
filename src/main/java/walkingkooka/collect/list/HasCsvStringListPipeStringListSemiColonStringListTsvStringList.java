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

/**
 * Uses {@link HasCsvStringList} to create a {@link PipeStringList} or {@link SemiColonStringList} or {@link TsvStringList}.
 */
public interface HasCsvStringListPipeStringListSemiColonStringListTsvStringList extends HasCsvStringList,
    HasPipeStringList,
    HasSemiColonStringList,
    HasTsvStringList {

    @Override
    default CsvStringList csvStringList() {
        return this.toDelimiterStringList(DelimiterSeparatedValuesKind.COMMA);
    }

    @Override
    default PipeStringList pipeStringList() {
        return this.toDelimiterStringList(DelimiterSeparatedValuesKind.PIPE);
    }
    
    @Override
    default SemiColonStringList semiColonStringList() {
        return this.toDelimiterStringList(DelimiterSeparatedValuesKind.SEMI_COLON);
    }
    
    @Override
    default TsvStringList tsvStringList() {
        return this.toDelimiterStringList(DelimiterSeparatedValuesKind.TAB);
    }

    /**
     * Create a {@link DelimiterStringList} using the given {@link DelimiterSeparatedValuesKind} helpers.
     */
    <T extends DelimiterStringList<T>> T toDelimiterStringList(final DelimiterSeparatedValuesKind<T> kind);
}
