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
import walkingkooka.Cast;
import walkingkooka.reflect.PackagePrivateClassTesting;

public final class DelimiterStringListBuilderImplTest implements DelimiterStringListBuilderTesting2<DelimiterStringListBuilderImpl<CsvStringList>, CsvStringList>,
    PackagePrivateClassTesting<DelimiterStringListBuilderImpl<CsvStringList>> {

    private final static String aaa = "AAA";
    private final static String bbb = "BBB";

    @Test
    public void testEmpty() {
        this.buildAndCheck(
            DelimiterSeparatedValuesKind.COMMA.builder(),
            CsvStringList.EMPTY
        );
    }

    @Test
    public void testToken() {
        final DelimiterStringListBuilder<CsvStringList> builder = DelimiterSeparatedValuesKind.COMMA.builder();
        builder.token(aaa);
        builder.token(bbb);

        this.buildAndCheck(
            builder,
            CsvStringList.EMPTY.concat(aaa)
                .concat(bbb)
        );
    }

    @Test
    public void testTokenAndEndOfLine() {
        final DelimiterStringListBuilder<CsvStringList> builder = DelimiterSeparatedValuesKind.COMMA.builder();
        builder.token(aaa);
        builder.endOfLine();
        builder.token(bbb);

        this.buildAndCheck(
            builder,
            CsvStringList.EMPTY.concat(aaa)
                .setAllLineBreaks()
                .concat(bbb)
        );
    }

    @Override
    public DelimiterStringListBuilderImpl<CsvStringList> createBuilder() {
        return Cast.to(
            DelimiterSeparatedValuesKind.COMMA.builder()
        );
    }

    @Override
    public Class<CsvStringList> builderProductType() {
        return CsvStringList.class;
    }

    // HasDelimiterSeparatedValuesKind..................................................................................

    @Test
    public void testDelimiterSeparatedValuesKindWhenComma() {
        this.delimiterSeparatedValuesKindAndCheck(
            DelimiterSeparatedValuesKind.COMMA.builder(),
            DelimiterSeparatedValuesKind.COMMA
        );
    }

    @Test
    public void testDelimiterSeparatedValuesKindWhenPipe() {
        this.delimiterSeparatedValuesKindAndCheck(
            DelimiterSeparatedValuesKind.PIPE.builder(),
            DelimiterSeparatedValuesKind.PIPE
        );
    }

    @Test
    public void testDelimiterSeparatedValuesKindWhenSemiColon() {
        this.delimiterSeparatedValuesKindAndCheck(
            DelimiterSeparatedValuesKind.SEMI_COLON.builder(),
            DelimiterSeparatedValuesKind.SEMI_COLON
        );
    }

    @Test
    public void testDelimiterSeparatedValuesKindWhenTsv() {
        this.delimiterSeparatedValuesKindAndCheck(
            DelimiterSeparatedValuesKind.TAB.builder(),
            DelimiterSeparatedValuesKind.TAB
        );
    }

    // class............................................................................................................

    @Override
    public Class<DelimiterStringListBuilderImpl<CsvStringList>> type() {
        return Cast.to(DelimiterStringListBuilderImpl.class);
    }

    @Override
    public void testTypeNaming() {
        throw new UnsupportedOperationException();
    }
}
