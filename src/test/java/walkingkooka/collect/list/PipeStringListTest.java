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

public final class PipeStringListTest extends DelimiterStringListImplTestCase<PipeStringList>
    implements ThrowableTesting {

    @Override
    public PipeStringList empty() {
        return PipeStringList.EMPTY;
    }

    @Override
    PipeStringList createList(final List<DelimiterStringListImplElement> strings) {
        return new PipeStringList(strings);
    }

    @Override
    <E> PipeStringList makeXXXStringList(final List<E> list,
                                         final Function<E, String> mapper) {
        return PipeStringList.makePipeStringList(
            list,
            mapper
        );
    }

    @Test
    public void testMediaTypeStringConstant() {
        this.checkEquals(
            "text/psv",
            PipeStringList.MEDIA_TYPE
        );
    }

    // HasDelimiterSeparatedValuesKind..................................................................................

    @Test
    public void testDelimiterSeparatedValuesKind() {
        this.delimiterSeparatedValuesKindAndCheck(
            this.createList(),
            DelimiterSeparatedValuesKind.PIPE
        );
    }

    // ParseString......................................................................................................

    @Test
    public void testParseUnescapedAndEmptyToken() {
        this.parseStringAndCheck(
            "A|",
            PipeStringList.EMPTY.concat("A")
                .concat("")
        );
    }

    @Test
    public void testParseEmptyTokenEmptyToken() {
        this.parseStringAndCheck(
            "|",
            PipeStringList.EMPTY.concat("")
                .concat("")
        );
    }

    @Test
    public void testParseEmptyTokenEmptyTokenEmptyToken() {
        this.parseStringAndCheck(
            "||",
            PipeStringList.EMPTY.concat("")
                .concat("")
                .concat("")
        );
    }

    @Test
    public void testParseUnescapedTokenUnescapedToken() {
        this.parseStringAndCheck(
            "abc|def",
            PipeStringList.EMPTY.concat("abc")
                .concat("def")
        );
    }

    @Test
    public void testParseUnescapedTokenUnescapedTokenUnescapedToken() {
        this.parseStringAndCheck(
            "abc|def|ghi",
            PipeStringList.EMPTY.concat("abc")
                .concat("def")
                .concat("ghi")
        );
    }

    @Test
    public void testParseUnescapedTokenUnescapedTokenUnescapedTokenWithSpacesBeforeAndAfter() {
        this.parseStringAndCheck(
            " abc|def | ghi ",
            PipeStringList.EMPTY.concat(" abc")
                .concat("def ")
                .concat(" ghi ")
        );
    }

    @Test
    public void testParseQuotedTokenWithoutSeparatorFails() {
        this.parseStringInvalidCharacterFails(
            "\"\" |abc",
            ' '
        );
    }

    @Test
    public void testParseQuotedTokenWithoutSeparatorFails2() {
        this.parseStringInvalidCharacterFails(
            "\"a\" |bc",
            ' '
        );
    }

    @Test
    public void testParseQuotedTokenQuotedToken() {
        this.parseStringAndCheck(
            "\"abc\"|\"def\"",
            PipeStringList.EMPTY.concat("abc")
                .concat("def")
        );
    }

    @Test
    public void testParseQuotedTokenQuotedTokenQuotedToken() {
        this.parseStringAndCheck(
            "\"abc\"|\"def\"|\"ghi\"",
            PipeStringList.EMPTY.concat("abc")
                .concat("def")
                .concat("ghi")
        );
    }

    @Test
    public void testParseMissingTerminateQuote2() {
        this.parseStringFails(
            "\"abc\"|\"def",
            new EndOfTextException("Missing terminating '\"'")
        );
    }

    @Test
    public void testParseQuotedWithComma() {
        this.parseStringAndCheck(
            "\"abc|\"",
            PipeStringList.EMPTY.concat("abc|")
        );
    }

    @Test
    public void testParseQuotedSeparatorUnquoted() {
        this.parseStringAndCheck(
            "\"abc\"|def",
            PipeStringList.EMPTY.concat("abc")
                .concat("def")
        );
    }

    @Test
    public void testParseQuotedSeparatorUnquoted2() {
        this.parseStringAndCheck(
            "\"abc\"|\"def\"\"ghi\"|jkl",
            PipeStringList.EMPTY.concat("abc")
                .concat("def\"ghi")
                .concat("jkl")
        );
    }

    @Test
    public void testParseQuotedSeparatorUnquoted3() {
        this.parseStringAndCheck(
            "\"abc\"|def|\"ghi\"\"jkl\"|mno",
            PipeStringList.EMPTY.concat("abc")
                .concat("def")
                .concat("ghi\"jkl")
                .concat("mno")
        );
    }

    @Test
    public void testParseQuotedSeparatorAndCr() {
        this.parseStringAndCheck(
            "\"abc\"|\"def\"\r",
            PipeStringList.EMPTY.concat("abc")
                .concat("def")
                .lastLineBreak()
        );
    }

    @Test
    public void testParseQuotedSeparatorAndCrNl() {
        this.parseStringAndCheck(
            "\"abc\"|\"def\"\r\n",
            PipeStringList.EMPTY.concat("abc")
                .concat("def")
                .lastLineBreak()
        );
    }

    @Test
    public void testParseQuotedSeparatorAndNl() {
        this.parseStringAndCheck(
            "\"abc\"|\"def\"\n",
            PipeStringList.EMPTY.concat("abc")
                .concat("def")
                .lastLineBreak()
        );
    }

    @Override
    public PipeStringList parseString(final String text) {
        return PipeStringList.parse(text);
    }

    // HasText..........................................................................................................

    @Test
    public void testTextWithEscapingUnnecessary() {
        final String text = "|abc|def||g";

        this.textAndCheckAndParseCheck(
            PipeStringList.parse(text),
            text
        );
    }

    @Test
    public void testTextWithDoubleQuotes() {
        this.textAndCheckAndParseCheck(
            PipeStringList.EMPTY
                .concat("a1")
                .concat("\"Hello\""),
            "a1|\"\"\"Hello\"\"\""
        );
    }

    @Test
    public void testTextWithComma() {
        this.textAndCheckAndParseCheck(
            PipeStringList.EMPTY
                .concat("a1")
                .concat("comma|"),
            "a1|\"comma|\""
        );
    }

    @Test
    public void testTextWithCr() {
        this.textAndCheckAndParseCheck(
            PipeStringList.EMPTY
                .concat("a1")
                .concat("cr\r"),
            "a1|\"cr\r" +
                "\""
        );
    }

    @Test
    public void testTextWithNl() {
        this.textAndCheckAndParseCheck(
            PipeStringList.EMPTY
                .concat("a1")
                .concat("nl\n"),
            "a1|\"nl\n" +
                "\""
        );
    }

    @Test
    public void testTextMixed() {
        this.textAndCheckAndParseCheck(
            PipeStringList.EMPTY
                .concat("a1")
                .concat("Hello\"\r\n|Hello2")
                .concat("nl\n"),
            "a1|\"Hello\"\"\r\n|Hello2\"|\"nl\n" +
                "\""
        );
    }

    private void textAndCheckAndParseCheck(final PipeStringList list,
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
            PipeStringList.parse("aaa|bb|cc"),
            ";",
            "aaa;bb;cc"
        );
    }

    // CanFirstOrEmpty..................................................................................................

    @Test
    public void testFirstOrEmptyWhenEmpty() {
        this.firstOrEmptyAndCheck(
            PipeStringList.EMPTY
        );
    }

    @Test
    public void testFirstOrEmptyWhenNotEmpty() {
        final String first = "111";

        this.firstOrEmptyAndCheck(
            PipeStringList.EMPTY.concat(
                first
            ).concat("222"),
            first
        );
    }

    // CanRemoveTrailingNullOrEmptyStrings..............................................................................

    @Test
    public void testCanRemoveTrailingEmptyStringsWhenNone() {
        this.removeTrailingNullOrEmptyStringsAndCheck(
            this.parseString("aaa|bbb|ccc")
        );
    }

    @Test
    public void testCanRemoveTrailingEmptyStringsWhenSome() {
        this.removeTrailingNullOrEmptyStringsAndCheck(
            this.parseString("aaa|bbb|ccc|"),
            this.parseString("aaa|bbb|ccc")
        );
    }

    @Test
    public void testCanRemoveTrailingEmptyStringsWhenSome2() {
        this.removeTrailingNullOrEmptyStringsAndCheck(
            this.parseString("aaa|bbb|ccc|||"),
            this.parseString("aaa|bbb|ccc")
        );
    }

    // HasCsvStringList.................................................................................................

    @Test
    public void testCsvStringList() {
        this.csvStringListAndCheck(
            PipeStringList.EMPTY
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
        final String psv = "a|b|1";

        this.tsvStringListAndCheck(
            this.parseString(psv),
            psv.replace('|', '\t')
        );
    }

    // HasMultiLineText.................................................................................................

    @Test
    public void testMultiLineTextWithLineBreaks() {
        this.multiLineTextAndCheck(
            this.parseString("a|b|c|d")
                .setLineBreak(0)
                .setLineBreak(2),
            TEXT_CONTEXT,
            "a\nb|c\nd"
        );
    }

    @Test
    public void testMultiLineTextWithLineBreaks2() {
        final String text = "a\nb|c\nd";

        this.multiLineTextAndCheck(
            this.parseString(text),
            TEXT_CONTEXT,
            text
        );
    }

    // makePipeStringList................................................................................................

    @Test
    public void testMakePipeStringListWithNullListFails() {
        assertThrows(
            NullPointerException.class,
            () -> PipeStringList.makePipeStringList(
                null,
                Function.identity()
            )
        );
    }

    @Test
    public void testMakePipeStringListWithNullMapperFails() {
        assertThrows(
            NullPointerException.class,
            () -> PipeStringList.makePipeStringList(
                Lists.empty(),
                null
            )
        );
    }

    @Test
    public void testMakePipeStringListWithMapperReturnsNullFails() {
        this.getMessageAndCheck(
            assertThrows(
                NullPointerException.class,
                () -> PipeStringList.makePipeStringList(
                    Lists.of(0),
                    (final Integer integer) -> null
                )
            ),
            "Mapper returned null"
        );
    }

    @Test
    public void testMakePipeStringListWithEmptyList() {
        this.makePipeStringListAndCheck(
            Lists.empty(),
            (final Object object) -> {
                throw new UnsupportedOperationException();
            },
            PipeStringList.EMPTY
        );
    }

    @Test
    public void testMakePipeStringListWithNonEmptyList() {
        this.makePipeStringListAndCheck(
            Lists.of(123),
            (final Integer value) -> value.toString(),
            PipeStringList.EMPTY.concat("123")
        );
    }

    private <T> void makePipeStringListAndCheck(final List<T> list,
                                               final Function<T, String> mapper,
                                               final PipeStringList expected) {
        this.checkEquals(
            expected,
            PipeStringList.makePipeStringList(
                list,
                mapper
            ),
            list::toString
        );
    }

    // class............................................................................................................

    @Override
    public Class<PipeStringList> type() {
        return PipeStringList.class;
    }
}
