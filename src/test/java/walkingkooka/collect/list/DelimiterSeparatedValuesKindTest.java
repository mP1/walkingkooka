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
import walkingkooka.InvalidCharacterException;
import walkingkooka.ToStringTesting;
import walkingkooka.io.FileExtension;
import walkingkooka.io.HasFileExtensionTesting;
import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.reflect.ThrowableTesting;
import walkingkooka.text.CharSequenceTesting2;

import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertThrows;

public final class DelimiterSeparatedValuesKindTest implements PublicClassTesting<DelimiterSeparatedValuesKind<?>>,
    ThrowableTesting,
    CharSequenceTesting2<DelimiterSeparatedValuesKind<?>>,
    HasDelimiterSeparatedValuesKindTesting,
    HasFileExtensionTesting,
    ToStringTesting {

    // builder..........................................................................................................

    @Test
    public void testBuilderWhenComma() {
        final DelimiterStringListBuilder<CsvStringList> builder = DelimiterSeparatedValuesKind.COMMA.builder();
        builder.token("AAA");
        builder.token("");
        builder.token("BBB");
        builder.separator();

        this.checkEquals(
            CsvStringList.parse("AAA,,BBB"),
            builder.build()
        );
    }

    @Test
    public void testBuilderWhenPipe() {
        final DelimiterStringListBuilder<PipeStringList> builder = DelimiterSeparatedValuesKind.PIPE.builder();
        builder.token("AAA");
        builder.token("");
        builder.token("BBB");
        builder.separator();

        this.checkEquals(
            PipeStringList.parse("AAA||BBB"),
            builder.build()
        );
    }

    @Test
    public void testBuilderWhenSemiColon() {
        final DelimiterStringListBuilder<SemiColonStringList> builder = DelimiterSeparatedValuesKind.SEMI_COLON.builder();
        builder.token("AAA");
        builder.token("");
        builder.token("BBB");
        builder.separator();

        this.checkEquals(
            SemiColonStringList.parse("AAA;;BBB"),
            builder.build()
        );
    }

    @Test
    public void testBuilderWhenTab() {
        final DelimiterStringListBuilder<TsvStringList> builder = DelimiterSeparatedValuesKind.TAB.builder();
        builder.token("AAA");
        builder.token("");
        builder.token("BBB");
        builder.separator();

        this.checkEquals(
            TsvStringList.parse("AAA\t\tBBB"),
            builder.build()
        );
    }

    // character........................................................................................................

    @Test
    public void testCharacterWithComma() {
        this.characterAndCheck(
            DelimiterSeparatedValuesKind.COMMA,
            ','
        );
    }

    @Test
    public void testCharacterWithPipe() {
        this.characterAndCheck(
            DelimiterSeparatedValuesKind.PIPE,
            '|'
        );
    }

    @Test
    public void testCharacterWithSemiColon() {
        this.characterAndCheck(
            DelimiterSeparatedValuesKind.SEMI_COLON,
            ';'
        );
    }

    @Test
    public void testCharacterWithTab() {
        this.characterAndCheck(
            DelimiterSeparatedValuesKind.TAB,
            '\t'
        );
    }

    private void characterAndCheck(final DelimiterSeparatedValuesKind<?> values,
                                   final char expected) {
        this.checkEquals(
            expected,
            values.character()
        );
    }

    // newInstance......................................................................................................

    private final static List<String> STRINGS = Lists.of(
        "AA",
        "BB",
        "CC"
    );

    private final static List<DelimiterStringListImplElement> ELEMENTS = STRINGS.stream()
        .map(DelimiterStringListImplElement::string)
        .collect(Collectors.toList());

    @Test
    public void testNewInstanceWithComma() {
        this.newInstanceAndCheck(
            DelimiterSeparatedValuesKind.COMMA,
            ELEMENTS,
            CsvStringList.EMPTY.setElements(STRINGS)
        );
    }

    @Test
    public void testNewInstanceWithTab() {
        this.newInstanceAndCheck(
            DelimiterSeparatedValuesKind.TAB,
            ELEMENTS,
            TsvStringList.EMPTY.setElements(STRINGS)
        );
    }

    private <T extends DelimiterStringListImpl<T>> void newInstanceAndCheck(final DelimiterSeparatedValuesKind<T> values,
                                                                            final List<DelimiterStringListImplElement> elements,
                                                                            final T expected) {
        this.checkEquals(
            expected,
            values.newInstance.apply(elements)
        );
    }

    // empty............................................................................................................

    @Test
    public void testEmptyWithComma() {
        this.emptyAndCheck(
            DelimiterSeparatedValuesKind.COMMA,
            CsvStringList.EMPTY
        );
    }

    @Test
    public void testEmptyWithTab() {
        this.emptyAndCheck(
            DelimiterSeparatedValuesKind.TAB,
            TsvStringList.EMPTY
        );
    }

    private <T extends DelimiterStringListImpl<T>> void emptyAndCheck(final DelimiterSeparatedValuesKind<T> values,
                                                                      final T expected) {
        this.checkEquals(
            expected,
            values.empty()
        );
    }

    // escape...........................................................................................................

    @Test
    public void testEscapeWithNullFails() {
        assertThrows(
            NullPointerException.class,
            () -> DelimiterSeparatedValuesKind.COMMA.escape(null)
        );
    }

    @Test
    public void testEscapeWithEmptyString() {
        this.escapeAndCheck(
            DelimiterSeparatedValuesKind.COMMA,
            "",
            ""
        );
    }

    @Test
    public void testEscapeWithCharactersNotRequiringEscaping() {
        this.escapeAndCheck(
            DelimiterSeparatedValuesKind.COMMA,
            "abc",
            "abc"
        );
    }

    @Test
    public void testEscapeWithCommaWithCharactersRequiringQuotes() {
        this.escapeAndCheck(
            DelimiterSeparatedValuesKind.COMMA,
            "ab,c\t",
            "\"ab,c\t\""
        );
    }

    @Test
    public void testEscapeWithTabWithCharactersNotRequiringQuotes() {
        this.escapeAndCheck(
            DelimiterSeparatedValuesKind.TAB,
            "ab,c",
            "ab,c"
        );
    }

    @Test
    public void testEscapeWithTabWithCharactersRequiringQuotes() {
        this.escapeAndCheck(
            DelimiterSeparatedValuesKind.TAB,
            "ab,c\t",
            "\"ab,c\t\""
        );
    }

    @Test
    public void testEscapeWithCharactersRequiringEscaping() {
        this.escapeAndCheck(
            DelimiterSeparatedValuesKind.COMMA,
            "ab\"c",
            "\"ab\"\"c\""
        );
    }

    private void escapeAndCheck(final DelimiterSeparatedValuesKind<?> kind,
                                final String string,
                                final String expected) {
        this.checkEquals(
            expected,
            kind.escape(string),
            () -> string
        );
    }

    // unescape.........................................................................................................

    @Test
    public void testUnescapeWithNullFails() {
        assertThrows(
            NullPointerException.class,
            () -> DelimiterSeparatedValuesKind.COMMA.unescape(null)
        );
    }

    @Test
    public void testUnescapeWithOnlyDoubleQuoteFails() {
        assertThrows(
            InvalidCharacterException.class,
            () -> DelimiterSeparatedValuesKind.COMMA.unescape("\"")
        );
    }

    @Test
    public void testUnescapeWithMissingTerminatingDoubleQuoteFails() {
        this.getMessageAndCheck(
            assertThrows(
                InvalidCharacterException.class,
                () -> DelimiterSeparatedValuesKind.COMMA.unescape("\"missing")
            ),
            "Invalid character 'g' at 7"
        );
    }

    @Test
    public void testUnescapeWithEmptyString() {
        this.unescapeAndCheck(
            DelimiterSeparatedValuesKind.COMMA,
            "",
            ""
        );
    }

    @Test
    public void testUnescapeWithCharactersNotRequiringEscaping() {
        this.unescapeAndCheck(
            DelimiterSeparatedValuesKind.COMMA,
            "abc",
            "abc"
        );
    }

    @Test
    public void testUnescapeWithCommaWithTab() {
        this.unescapeAndCheck(
            DelimiterSeparatedValuesKind.COMMA,
            "abc\t",
            "abc\t"
        );
    }

    @Test
    public void testUnescapeWithTabWithComma() {
        this.unescapeAndCheck(
            DelimiterSeparatedValuesKind.TAB,
            "ab,c",
            "ab,c"
        );
    }

    @Test
    public void testUnescapeWithTabWithCharactersRequiringQuotes() {
        this.unescapeAndCheck(
            DelimiterSeparatedValuesKind.TAB,
            "\"ab,c\t\"",
            "ab,c\t"
        );
    }

    @Test
    public void testUnescapeWithDoubleQuoted() {
        this.unescapeAndCheck(
            DelimiterSeparatedValuesKind.COMMA,
            "\"Hello\"",
            "Hello"
        );
    }

    @Test
    public void testUnescapeWithDoubleQuotedAndEscapedQuotes() {
        this.unescapeAndCheck(
            DelimiterSeparatedValuesKind.COMMA,
            "\"Hel\"\"lo\"",
            "Hel\"lo"
        );
    }

    @Test
    public void testUnescapeWithDoubleQuotedEmptyQuotedString() {
        this.unescapeAndCheck(
            DelimiterSeparatedValuesKind.COMMA,
            "\"\"\"\"\"\"",
            "\"\""
        );
    }

    private void unescapeAndCheck(final DelimiterSeparatedValuesKind<?> kind,
                                  final String string,
                                  final String expected) {
        this.checkEquals(
            expected,
            kind.unescape(string),
            () -> string
        );
    }

    @Test
    public void testEscapeAndUnescapeWithEmptyString() {
        this.escapeAndUnescapeAndCheck(
            DelimiterSeparatedValuesKind.COMMA,
            ""
        );
    }

    @Test
    public void testEscapeAndUnescapeWithLetters() {
        this.escapeAndUnescapeAndCheck(
            DelimiterSeparatedValuesKind.COMMA,
            "abc"
        );
    }

    @Test
    public void testEscapeAndUnescapeWithDoubleQuote() {
        this.escapeAndUnescapeAndCheck(
            DelimiterSeparatedValuesKind.COMMA,
            "\""
        );
    }

    @Test
    public void testEscapeAndUnescapeWithDoubleQuoteSpace() {
        this.escapeAndUnescapeAndCheck(
            DelimiterSeparatedValuesKind.COMMA,
            "\" "
        );
    }

    @Test
    public void testEscapeAndUnescapeWithDoubleQuoteDoubleQuote() {
        this.escapeAndUnescapeAndCheck(
            DelimiterSeparatedValuesKind.COMMA,
            "\"\""
        );
    }

    private void escapeAndUnescapeAndCheck(final DelimiterSeparatedValuesKind<?> kind,
                                           final String string) {
        this.unescapeAndCheck(
            kind,
            kind.escape(string),
            string
        );
    }

    // HasDelimiterSeparatedValuesKind..................................................................................

    @Test
    public void testDelimiterSeparatedValuesKindWhenComma() {
        this.delimiterSeparatedValuesKindAndCheck(
            DelimiterSeparatedValuesKind.COMMA,
            DelimiterSeparatedValuesKind.COMMA
        );
    }

    @Test
    public void testDelimiterSeparatedValuesKindWhenTab() {
        this.delimiterSeparatedValuesKindAndCheck(
            DelimiterSeparatedValuesKind.TAB,
            DelimiterSeparatedValuesKind.TAB
        );
    }

    // HasFileExtension.................................................................................................

    @Test
    public void testFileExtensionWhenCsv() {
        this.fileExtensionAndCheck(
            DelimiterSeparatedValuesKind.COMMA,
            FileExtension.CSV
        );
    }

    @Test
    public void testFileExtensionWhenPipe() {
        this.fileExtensionAndCheck(
            DelimiterSeparatedValuesKind.PIPE,
            FileExtension.PIPE
        );
    }

    @Test
    public void testFileExtensionWhenSemiColon() {
        this.fileExtensionAndCheck(
            DelimiterSeparatedValuesKind.SEMI_COLON,
            FileExtension.SEMI_COLON
        );
    }

    @Test
    public void testFileExtensionWhenTsv() {
        this.fileExtensionAndCheck(
            DelimiterSeparatedValuesKind.TAB,
            FileExtension.TSV
        );
    }

    // toString.........................................................................................................

    @Test
    public void testToStringWhenComma() {
        this.toStringAndCheck(
            DelimiterSeparatedValuesKind.COMMA,
            ","
        );
    }

    @Test
    public void testToStringWhenTab() {
        this.toStringAndCheck(
            DelimiterSeparatedValuesKind.TAB,
            "\t"
        );
    }

    // CharSequence.....................................................................................................

    @Test
    public void testLength() {
        this.lengthAndCheck(
            this.createCharSequence(),
            1
        );
    }

    @Test
    public void testSubSequence() {
        this.subSequenceAndCheck(
            DelimiterSeparatedValuesKind.COMMA,
            0,
            1,
            DelimiterSeparatedValuesKind.COMMA
        );
    }

    @Override
    public void testSubSequenceEmpty() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void testSubSequenceEmpty2() {
        throw new UnsupportedOperationException();
    }

    @Override
    public DelimiterSeparatedValuesKind<?> createCharSequence() {
        return DelimiterSeparatedValuesKind.COMMA;
    }

    // hashCode/equals..................................................................................................

    @Test
    public void testEqualsDifferent() {
        this.checkNotEquals(
            DelimiterSeparatedValuesKind.PIPE
        );
    }

    @Override
    public DelimiterSeparatedValuesKind<?> createObject() {
        return DelimiterSeparatedValuesKind.COMMA;
    }

    // class............................................................................................................

    @Override
    public Class<DelimiterSeparatedValuesKind<?>> type() {
        return Cast.to(DelimiterSeparatedValuesKind.class);
    }

    @Override
    public void testTypeNaming() {
        throw new UnsupportedOperationException();
    }
}
