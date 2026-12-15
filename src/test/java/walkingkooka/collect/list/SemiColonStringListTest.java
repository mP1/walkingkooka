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

public final class SemiColonStringListTest extends DelimiterStringListImplTestCase<SemiColonStringList>
    implements ThrowableTesting {

    @Override
    public SemiColonStringList empty() {
        return SemiColonStringList.EMPTY;
    }

    @Override
    SemiColonStringList createList(final List<DelimiterStringListImplElement> strings) {
        return new SemiColonStringList(strings);
    }

    @Override
    <E> SemiColonStringList makeXXXStringList(final List<E> list,
                                              final Function<E, String> mapper) {
        return SemiColonStringList.makeSemiColonStringList(
            list,
            mapper
        );
    }

    @Test
    public void testMediaTypeStringConstant() {
        this.checkEquals(
            "text/ssv",
            SemiColonStringList.MEDIA_TYPE
        );
    }

    // HasDelimiterSeparatedValuesKind..................................................................................

    @Test
    public void testDelimiterSeparatedValuesKind() {
        this.delimiterSeparatedValuesKindAndCheck(
            this.createList(),
            DelimiterSeparatedValuesKind.SEMI_COLON
        );
    }

    // ParseString......................................................................................................

    @Test
    public void testParseUnescapedAndEmptyToken() {
        this.parseStringAndCheck(
            "A;",
            SemiColonStringList.EMPTY.concat("A")
                .concat("")
        );
    }

    @Test
    public void testParseEmptyTokenEmptyToken() {
        this.parseStringAndCheck(
            ";",
            SemiColonStringList.EMPTY.concat("")
                .concat("")
        );
    }

    @Test
    public void testParseEmptyTokenEmptyTokenEmptyToken() {
        this.parseStringAndCheck(
            ";;",
            SemiColonStringList.EMPTY.concat("")
                .concat("")
                .concat("")
        );
    }

    @Test
    public void testParseUnescapedTokenUnescapedToken() {
        this.parseStringAndCheck(
            "abc;def",
            SemiColonStringList.EMPTY.concat("abc")
                .concat("def")
        );
    }

    @Test
    public void testParseUnescapedTokenUnescapedTokenUnescapedToken() {
        this.parseStringAndCheck(
            "abc;def;ghi",
            SemiColonStringList.EMPTY.concat("abc")
                .concat("def")
                .concat("ghi")
        );
    }

    @Test
    public void testParseUnescapedTokenUnescapedTokenUnescapedTokenWithSpacesBeforeAndAfter() {
        this.parseStringAndCheck(
            " abc;def ; ghi ",
            SemiColonStringList.EMPTY.concat(" abc")
                .concat("def ")
                .concat(" ghi ")
        );
    }

    @Test
    public void testParseQuotedTokenWithoutSeparatorFails() {
        this.parseStringInvalidCharacterFails(
            "\"\" ;abc",
            ' '
        );
    }

    @Test
    public void testParseQuotedTokenWithoutSeparatorFails2() {
        this.parseStringInvalidCharacterFails(
            "\"a\" ;bc",
            ' '
        );
    }

    @Test
    public void testParseQuotedTokenQuotedToken() {
        this.parseStringAndCheck(
            "\"abc\";\"def\"",
            SemiColonStringList.EMPTY.concat("abc")
                .concat("def")
        );
    }

    @Test
    public void testParseQuotedTokenQuotedTokenQuotedToken() {
        this.parseStringAndCheck(
            "\"abc\";\"def\";\"ghi\"",
            SemiColonStringList.EMPTY.concat("abc")
                .concat("def")
                .concat("ghi")
        );
    }

    @Test
    public void testParseMissingTerminateQuote2() {
        this.parseStringFails(
            "\"abc\";\"def",
            new EndOfTextException("Missing terminating '\"'")
        );
    }

    @Test
    public void testParseQuotedWithComma() {
        this.parseStringAndCheck(
            "\"abc;\"",
            SemiColonStringList.EMPTY.concat("abc;")
        );
    }

    @Test
    public void testParseQuotedSeparatorUnquoted() {
        this.parseStringAndCheck(
            "\"abc\";def",
            SemiColonStringList.EMPTY.concat("abc")
                .concat("def")
        );
    }

    @Test
    public void testParseQuotedSeparatorUnquoted2() {
        this.parseStringAndCheck(
            "\"abc\";\"def\"\"ghi\";jkl",
            SemiColonStringList.EMPTY.concat("abc")
                .concat("def\"ghi")
                .concat("jkl")
        );
    }

    @Test
    public void testParseQuotedSeparatorUnquoted3() {
        this.parseStringAndCheck(
            "\"abc\";def;\"ghi\"\"jkl\";mno",
            SemiColonStringList.EMPTY.concat("abc")
                .concat("def")
                .concat("ghi\"jkl")
                .concat("mno")
        );
    }

    @Test
    public void testParseQuotedSeparatorAndCr() {
        this.parseStringAndCheck(
            "\"abc\";\"def\"\r",
            SemiColonStringList.EMPTY.concat("abc")
                .concat("def")
                .lastLineBreak()
        );
    }

    @Test
    public void testParseQuotedSeparatorAndCrNl() {
        this.parseStringAndCheck(
            "\"abc\";\"def\"\r\n",
            SemiColonStringList.EMPTY.concat("abc")
                .concat("def")
                .lastLineBreak()
        );
    }

    @Test
    public void testParseQuotedSeparatorAndNl() {
        this.parseStringAndCheck(
            "\"abc\";\"def\"\n",
            SemiColonStringList.EMPTY.concat("abc")
                .concat("def")
                .lastLineBreak()
        );
    }

    @Override
    public SemiColonStringList parseString(final String text) {
        return SemiColonStringList.parse(text);
    }

    // HasText..........................................................................................................

    @Test
    public void testTextWithEscapingUnnecessary() {
        final String text = ";abc;def;;g";

        this.textAndCheckAndParseCheck(
            SemiColonStringList.parse(text),
            text
        );
    }

    @Test
    public void testTextWithDoubleQuotes() {
        this.textAndCheckAndParseCheck(
            SemiColonStringList.EMPTY
                .concat("a1")
                .concat("\"Hello\""),
            "a1;\"\"\"Hello\"\"\""
        );
    }

    @Test
    public void testTextWithComma() {
        this.textAndCheckAndParseCheck(
            SemiColonStringList.EMPTY
                .concat("a1")
                .concat("comma;"),
            "a1;\"comma;\""
        );
    }

    @Test
    public void testTextWithCr() {
        this.textAndCheckAndParseCheck(
            SemiColonStringList.EMPTY
                .concat("a1")
                .concat("cr\r"),
            "a1;\"cr\r" +
                "\""
        );
    }

    @Test
    public void testTextWithNl() {
        this.textAndCheckAndParseCheck(
            SemiColonStringList.EMPTY
                .concat("a1")
                .concat("nl\n"),
            "a1;\"nl\n" +
                "\""
        );
    }

    @Test
    public void testTextMixed() {
        this.textAndCheckAndParseCheck(
            SemiColonStringList.EMPTY
                .concat("a1")
                .concat("Hello\"\r\n;Hello2")
                .concat("nl\n"),
            "a1;\"Hello\"\"\r\n;Hello2\";\"nl\n" +
                "\""
        );
    }

    private void textAndCheckAndParseCheck(final SemiColonStringList list,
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
            SemiColonStringList.parse("aaa;bb;cc"),
            ";",
            "aaa;bb;cc"
        );
    }

    // CanFirstOrEmpty..................................................................................................

    @Test
    public void testFirstOrEmptyWhenEmpty() {
        this.firstOrEmptyAndCheck(
            SemiColonStringList.EMPTY
        );
    }

    @Test
    public void testFirstOrEmptyWhenNotEmpty() {
        final String first = "111";

        this.firstOrEmptyAndCheck(
            SemiColonStringList.EMPTY.concat(
                first
            ).concat("222"),
            first
        );
    }

    // CanRemoveTrailingNullOrEmptyStrings..............................................................................

    @Test
    public void testCanRemoveTrailingEmptyStringsWhenNone() {
        this.removeTrailingNullOrEmptyStringsAndCheck(
            this.parseString("aaa;bbb;ccc")
        );
    }

    @Test
    public void testCanRemoveTrailingEmptyStringsWhenSome() {
        this.removeTrailingNullOrEmptyStringsAndCheck(
            this.parseString("aaa;bbb;ccc;"),
            this.parseString("aaa;bbb;ccc")
        );
    }

    @Test
    public void testCanRemoveTrailingEmptyStringsWhenSome2() {
        this.removeTrailingNullOrEmptyStringsAndCheck(
            this.parseString("aaa;bbb;ccc;;;"),
            this.parseString("aaa;bbb;ccc")
        );
    }

    // HasCsvStringList.................................................................................................

    @Test
    public void testCsvStringList() {
        this.csvStringListAndCheck(
            SemiColonStringList.EMPTY
                .concat("A1")
                .concat("B2"),
            CsvStringList.EMPTY
                .concat("A1")
                .concat("B2")
        );
    }

    // HasTsvStringList.................................................................................................

    @Test
    public void testTsvStringList() {
        final String psv = "a;b;1";

        this.tsvStringListAndCheck(
            this.parseString(psv),
            psv.replace(';', '\t')
        );
    }

    // HasMultiLineText.................................................................................................

    @Test
    public void testMultiLineTextWithLineBreaks() {
        this.multiLineTextAndCheck(
            this.parseString("a;b;c;d")
                .setLineBreak(0)
                .setLineBreak(2),
            TEXT_CONTEXT,
            "a\nb;c\nd"
        );
    }

    @Test
    public void testMultiLineTextWithLineBreaks2() {
        final String text = "a\nb;c\nd";

        this.multiLineTextAndCheck(
            this.parseString(text),
            TEXT_CONTEXT,
            text
        );
    }

    // makeSemiColonStringList................................................................................................

    @Test
    public void testMakeSemiColonStringListWithNullListFails() {
        assertThrows(
            NullPointerException.class,
            () -> SemiColonStringList.makeSemiColonStringList(
                null,
                Function.identity()
            )
        );
    }

    @Test
    public void testMakeSemiColonStringListWithNullMapperFails() {
        assertThrows(
            NullPointerException.class,
            () -> SemiColonStringList.makeSemiColonStringList(
                Lists.empty(),
                null
            )
        );
    }

    @Test
    public void testMakeSemiColonStringListWithMapperReturnsNullFails() {
        this.getMessageAndCheck(
            assertThrows(
                NullPointerException.class,
                () -> SemiColonStringList.makeSemiColonStringList(
                    Lists.of(0),
                    (final Integer integer) -> null
                )
            ),
            "Mapper returned null"
        );
    }

    @Test
    public void testMakeSemiColonStringListWithEmptyList() {
        this.makeSemiColonStringListAndCheck(
            Lists.empty(),
            (final Object object) -> {
                throw new UnsupportedOperationException();
            },
            SemiColonStringList.EMPTY
        );
    }

    @Test
    public void testMakeSemiColonStringListWithNonEmptyList() {
        this.makeSemiColonStringListAndCheck(
            Lists.of(123),
            (final Integer value) -> value.toString(),
            SemiColonStringList.EMPTY.concat("123")
        );
    }

    private <T> void makeSemiColonStringListAndCheck(final List<T> list,
                                                     final Function<T, String> mapper,
                                                     final SemiColonStringList expected) {
        this.checkEquals(
            expected,
            SemiColonStringList.makeSemiColonStringList(
                list,
                mapper
            ),
            list::toString
        );
    }

    // class............................................................................................................

    @Override
    public Class<SemiColonStringList> type() {
        return SemiColonStringList.class;
    }
}
