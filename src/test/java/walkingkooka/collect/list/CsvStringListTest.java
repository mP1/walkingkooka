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
import walkingkooka.EndOfTextException;
import walkingkooka.reflect.ThrowableTesting;

import java.util.List;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertThrows;

public final class CsvStringListTest extends DelimiterStringListImplTestCase<CsvStringList>
    implements ThrowableTesting {

    @Override
    public CsvStringList empty() {
        return CsvStringList.EMPTY;
    }

    @Override
    CsvStringList createList(final List<DelimiterStringListImplElement> strings) {
        return new CsvStringList(strings);
    }

    @Override
    <E> CsvStringList makeXXXStringList(final List<E> list,
                                        final Function<E, String> mapper) {
        return CsvStringList.makeCsvStringList(
            list,
            mapper
        );
    }

    @Test
    public void testMediaTypeStringConstant() {
        this.checkEquals(
            "text/csv",
            CsvStringList.MEDIA_TYPE
        );
    }

    // HasDelimiterSeparatedValuesKind..................................................................................

    @Test
    public void testDelimiterSeparatedValuesKind() {
        this.delimiterSeparatedValuesKindAndCheck(
            this.createList(),
            DelimiterSeparatedValuesKind.COMMA
        );
    }

    // ParseString......................................................................................................

    @Test
    public void testParseUnescapedAndEmptyToken() {
        this.parseStringAndCheck(
            "A,",
            CsvStringList.EMPTY.concat("A")
                .concat("")
        );
    }

    @Test
    public void testParseEmptyTokenEmptyToken() {
        this.parseStringAndCheck(
            ",",
            CsvStringList.EMPTY.concat("")
                .concat("")
        );
    }

    @Test
    public void testParseEmptyTokenEmptyTokenEmptyToken() {
        this.parseStringAndCheck(
            ",,",
            CsvStringList.EMPTY.concat("")
                .concat("")
                .concat("")
        );
    }

    @Test
    public void testParseUnescapedTokenUnescapedToken() {
        this.parseStringAndCheck(
            "abc,def",
            CsvStringList.EMPTY.concat("abc")
                .concat("def")
        );
    }

    @Test
    public void testParseUnescapedTokenUnescapedTokenUnescapedToken() {
        this.parseStringAndCheck(
            "abc,def,ghi",
            CsvStringList.EMPTY.concat("abc")
                .concat("def")
                .concat("ghi")
        );
    }

    @Test
    public void testParseUnescapedTokenUnescapedTokenUnescapedTokenWithSpacesBeforeAndAfter() {
        this.parseStringAndCheck(
            " abc,def , ghi ",
            CsvStringList.EMPTY.concat(" abc")
                .concat("def ")
                .concat(" ghi ")
        );
    }

    @Test
    public void testParseQuotedTokenWithoutSeparatorFails() {
        this.parseStringInvalidCharacterFails(
            "\"\" ,abc",
            ' '
        );
    }

    @Test
    public void testParseQuotedTokenWithoutSeparatorFails2() {
        this.parseStringInvalidCharacterFails(
            "\"a\" ,bc",
            ' '
        );
    }

    @Test
    public void testParseQuotedTokenQuotedToken() {
        this.parseStringAndCheck(
            "\"abc\",\"def\"",
            CsvStringList.EMPTY.concat("abc")
                .concat("def")
        );
    }

    @Test
    public void testParseQuotedTokenQuotedTokenQuotedToken() {
        this.parseStringAndCheck(
            "\"abc\",\"def\",\"ghi\"",
            CsvStringList.EMPTY.concat("abc")
                .concat("def")
                .concat("ghi")
        );
    }

    @Test
    public void testParseMissingTerminateQuote2() {
        this.parseStringFails(
            "\"abc\",\"def",
            new EndOfTextException("Missing terminating '\"'")
        );
    }

    @Test
    public void testParseQuotedWithComma() {
        this.parseStringAndCheck(
            "\"abc,\"",
            CsvStringList.EMPTY.concat("abc,")
        );
    }

    @Test
    public void testParseQuotedSeparatorUnquoted() {
        this.parseStringAndCheck(
            "\"abc\",def",
            CsvStringList.EMPTY.concat("abc")
                .concat("def")
        );
    }

    @Test
    public void testParseQuotedSeparatorUnquoted2() {
        this.parseStringAndCheck(
            "\"abc\",\"def\"\"ghi\",jkl",
            CsvStringList.EMPTY.concat("abc")
                .concat("def\"ghi")
                .concat("jkl")
        );
    }

    @Test
    public void testParseQuotedSeparatorUnquoted3() {
        this.parseStringAndCheck(
            "\"abc\",def,\"ghi\"\"jkl\",mno",
            CsvStringList.EMPTY.concat("abc")
                .concat("def")
                .concat("ghi\"jkl")
                .concat("mno")
        );
    }

    @Test
    public void testParseQuotedSeparatorAndCr() {
        this.parseStringAndCheck(
            "\"abc\",\"def\"\r",
            CsvStringList.EMPTY.concat("abc")
                .concat("def")
                .lastLineBreak()
        );
    }

    @Test
    public void testParseQuotedSeparatorAndCrNl() {
        this.parseStringAndCheck(
            "\"abc\",\"def\"\r\n",
            CsvStringList.EMPTY.concat("abc")
                .concat("def")
                .lastLineBreak()
        );
    }

    @Test
    public void testParseQuotedSeparatorAndNl() {
        this.parseStringAndCheck(
            "\"abc\",\"def\"\n",
            CsvStringList.EMPTY.concat("abc")
                .concat("def")
                .lastLineBreak()
        );
    }

    @Override
    public CsvStringList parseString(final String text) {
        return CsvStringList.parse(text);
    }

    // HasText..........................................................................................................

    @Test
    public void testTextWithEscapingUnnecessary() {
        final String text = ",abc,def,,g";

        this.textAndCheckAndParseCheck(
            CsvStringList.parse(text),
            text
        );
    }

    @Test
    public void testTextWithDoubleQuotes() {
        this.textAndCheckAndParseCheck(
            CsvStringList.EMPTY
                .concat("a1")
                .concat("\"Hello\""),
            "a1,\"\"\"Hello\"\"\""
        );
    }

    @Test
    public void testTextWithComma() {
        this.textAndCheckAndParseCheck(
            CsvStringList.EMPTY
                .concat("a1")
                .concat("comma,"),
            "a1,\"comma,\""
        );
    }

    @Test
    public void testTextWithCr() {
        this.textAndCheckAndParseCheck(
            CsvStringList.EMPTY
                .concat("a1")
                .concat("cr\r"),
            "a1,\"cr\r" +
                "\""
        );
    }

    @Test
    public void testTextWithNl() {
        this.textAndCheckAndParseCheck(
            CsvStringList.EMPTY
                .concat("a1")
                .concat("nl\n"),
            "a1,\"nl\n" +
                "\""
        );
    }

    @Test
    public void testTextMixed() {
        this.textAndCheckAndParseCheck(
            CsvStringList.EMPTY
                .concat("a1")
                .concat("Hello\"\r\n,Hello2")
                .concat("nl\n"),
            "a1,\"Hello\"\"\r\n,Hello2\",\"nl\n" +
                "\""
        );
    }

    private void textAndCheckAndParseCheck(final CsvStringList list,
                                           final String expected) {
        this.textAndCheck(
            list,
            expected
        );

        // should roundtrip
        this.parseStringAndCheck(
            expected,
            list
        );
    }

    // HasTextWithSeparator.............................................................................................

    @Test
    public void testHasTextWithSeparatorDifferentSeparator() {
        this.textWithSeparatorAndCheck(
            CsvStringList.parse("aaa,bb,cc"),
            ";",
            "aaa;bb;cc"
        );
    }

    // CanFirstOrEmpty..................................................................................................

    @Test
    public void testFirstOrEmptyWhenEmpty() {
        this.firstOrEmptyAndCheck(
            CsvStringList.EMPTY
        );
    }

    @Test
    public void testFirstOrEmptyWhenNotEmpty() {
        final String first = "111";

        this.firstOrEmptyAndCheck(
            CsvStringList.EMPTY.concat(
                first
            ).concat("222"),
            first
        );
    }

    // CanRemoveTrailingNullOrEmptyStrings..............................................................................

    @Test
    public void testCanRemoveTrailingEmptyStringsWhenNone() {
        this.removeTrailingNullOrEmptyStringsAndCheck(
            this.parseString("aaa,bbb,ccc")
        );
    }

    @Test
    public void testCanRemoveTrailingEmptyStringsWhenSome() {
        this.removeTrailingNullOrEmptyStringsAndCheck(
            this.parseString("aaa,bbb,ccc,"),
            this.parseString("aaa,bbb,ccc")
        );
    }

    @Test
    public void testCanRemoveTrailingEmptyStringsWhenSome2() {
        this.removeTrailingNullOrEmptyStringsAndCheck(
            this.parseString("aaa,bbb,ccc,,,"),
            this.parseString("aaa,bbb,ccc")
        );
    }

    // HasCsvStringList.................................................................................................

    @Test
    public void testCsvStringList() {
        final CsvStringList list = this.createList();

        this.csvStringListAndCheck(
            list,
            list
        );
    }

    // HasTsvStringList.................................................................................................

    @Test
    public void testTsvStringList() {
        final String csv = "a,b,1";

        this.tsvStringListAndCheck(
            this.parseString(csv),
            csv.replace(',', '\t')
        );
    }

    // HasMultiLineText.................................................................................................

    @Test
    public void testMultiLineTextWithLineBreaks() {
        this.multiLineTextAndCheck(
            this.parseString("a,b,c,d")
                .setLineBreak(0)
                .setLineBreak(2),
            TEXT_CONTEXT,
            "a\nb,c\nd"
        );
    }

    @Test
    public void testMultiLineTextWithLineBreaks2() {
        final String text = "a\nb,c\nd";

        this.multiLineTextAndCheck(
            this.parseString(text),
            TEXT_CONTEXT,
            text
        );
    }

    // makeCsvStringList................................................................................................

    @Test
    public void testMakeCsvStringListWithNullListFails() {
        assertThrows(
            NullPointerException.class,
            () -> CsvStringList.makeCsvStringList(
                null,
                Function.identity()
            )
        );
    }

    @Test
    public void testMakeCsvStringListWithNullMapperFails() {
        assertThrows(
            NullPointerException.class,
            () -> CsvStringList.makeCsvStringList(
                Lists.empty(),
                null
            )
        );
    }

    @Test
    public void testMakeCsvStringListWithMapperReturnsNullFails() {
        this.getMessageAndCheck(
            assertThrows(
                NullPointerException.class,
                () -> CsvStringList.makeCsvStringList(
                    Lists.of(0),
                    (final Integer integer) -> null
                )
            ),
            "Mapper returned null"
        );
    }

    @Test
    public void testMakeCsvStringListWithEmptyList() {
        this.makeCsvStringListAndCheck(
            Lists.empty(),
            (final Object object) -> {
                throw new UnsupportedOperationException();
            },
            CsvStringList.EMPTY
        );
    }

    @Test
    public void testMakeCsvStringListWithNonEmptyList() {
        this.makeCsvStringListAndCheck(
            Lists.of(123),
            (final Integer value) -> value.toString(),
            CsvStringList.EMPTY.concat("123")
        );
    }

    private <T> void makeCsvStringListAndCheck(final List<T> list,
                                               final Function<T, String> mapper,
                                               final CsvStringList expected) {
        this.checkEquals(
            expected,
            CsvStringList.makeCsvStringList(
                list,
                mapper
            ),
            list::toString
        );
    }

    // class............................................................................................................

    @Override
    public Class<CsvStringList> type() {
        return CsvStringList.class;
    }
}
