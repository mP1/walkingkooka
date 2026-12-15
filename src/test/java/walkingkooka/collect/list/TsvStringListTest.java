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

import java.util.List;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertSame;

public final class TsvStringListTest extends DelimiterStringListImplTestCase<TsvStringList> {

    public TsvStringList empty() {
        return TsvStringList.EMPTY;
    }

    @Override
    TsvStringList createList(final List<DelimiterStringListImplElement> strings) {
        return new TsvStringList(strings);
    }


    @Override
    <E> TsvStringList makeXXXStringList(final List<E> list,
                                        final Function<E, String> mapper) {
        return TsvStringList.makeTsvStringList(
            list,
            mapper
        );
    }

    @Test
    public void testMediaTypeStringConstant() {
        this.checkEquals(
            "text/tsv",
            TsvStringList.MEDIA_TYPE
        );
    }

    // HasDelimiterSeparatedValuesKind..................................................................................

    @Test
    public void testDelimiterSeparatedValuesKind() {
        this.delimiterSeparatedValuesKindAndCheck(
            this.createList(),
            DelimiterSeparatedValuesKind.TAB
        );
    }

    // ParseString......................................................................................................

    @Test
    public void testParseUnescapedAndEmptyToken() {
        this.parseStringAndCheck(
            "A\t",
            TsvStringList.EMPTY.concat("A")
                .concat("")
        );
    }

    @Test
    public void testParseEmptyTokenEmptyToken() {
        this.parseStringAndCheck(
            "\t",
            TsvStringList.EMPTY.concat("")
                .concat("")
        );
    }

    @Test
    public void testParseEmptyTokenEmptyTokenEmptyToken() {
        this.parseStringAndCheck(
            "\t\t",
            TsvStringList.EMPTY.concat("")
                .concat("")
                .concat("")
        );
    }

    @Test
    public void testParseUnescapedTokenUnescapedToken() {
        this.parseStringAndCheck(
            "abc\tdef",
            TsvStringList.EMPTY.concat("abc")
                .concat("def")
        );
    }

    @Test
    public void testParseUnescapedTokenUnescapedTokenUnescapedToken() {
        this.parseStringAndCheck(
            "abc\tdef\tghi",
            TsvStringList.EMPTY.concat("abc")
                .concat("def")
                .concat("ghi")
        );
    }

    @Test
    public void testParseUnescapedTokenUnescapedTokenUnescapedTokenWithSpacesBeforeAndAfter() {
        this.parseStringAndCheck(
            " abc\tdef \t ghi ",
            TsvStringList.EMPTY.concat(" abc")
                .concat("def ")
                .concat(" ghi ")
        );
    }

    @Test
    public void testParseQuotedTokenWithoutSeparatorFails() {
        this.parseStringInvalidCharacterFails(
            "\"\" \tabc",
            ' '
        );
    }

    @Test
    public void testParseQuotedTokenWithoutSeparatorFails2() {
        this.parseStringInvalidCharacterFails(
            "\"a\" \tbc",
            ' '
        );
    }

    @Test
    public void testParseQuotedTokenQuotedToken() {
        this.parseStringAndCheck(
            "\"abc\"\t\"def\"",
            TsvStringList.EMPTY.concat("abc")
                .concat("def")
        );
    }

    @Test
    public void testParseQuotedTokenQuotedTokenQuotedToken() {
        this.parseStringAndCheck(
            "\"abc\"\t\"def\"\t\"ghi\"",
            TsvStringList.EMPTY.concat("abc")
                .concat("def")
                .concat("ghi")
        );
    }

    @Test
    public void testParseMissingTerminateQuote2() {
        this.parseStringFails(
            "\"abc\"\t\"def",
            new EndOfTextException("Missing terminating '\"'")
        );
    }

    @Test
    public void testParseQuotedWithTab() {
        this.parseStringAndCheck(
            "\"abc\t\"",
            TsvStringList.EMPTY.concat("abc\t")
        );
    }

    @Test
    public void testParseQuotedSeparatorUnquoted() {
        this.parseStringAndCheck(
            "\"abc\"\tdef",
            TsvStringList.EMPTY.concat("abc")
                .concat("def")
        );
    }

    @Test
    public void testParseQuotedSeparatorUnquoted2() {
        this.parseStringAndCheck(
            "\"abc\"\t\"def\"\"ghi\"\tjkl",
            TsvStringList.EMPTY.concat("abc")
                .concat("def\"ghi")
                .concat("jkl")
        );
    }

    @Test
    public void testParseQuotedSeparatorUnquoted3() {
        this.parseStringAndCheck(
            "\"abc\"\tdef\t\"ghi\"\"jkl\"\tmno",
            TsvStringList.EMPTY.concat("abc")
                .concat("def")
                .concat("ghi\"jkl")
                .concat("mno")
        );
    }

    @Test
    public void testParseQuotedSeparatorAndCr() {
        this.parseStringAndCheck(
            "\"abc\"\t\"def\"\r",
            TsvStringList.EMPTY.concat("abc")
                .concat("def")
                .lastLineBreak()
        );
    }

    @Test
    public void testParseQuotedSeparatorAndCrNl() {
        this.parseStringAndCheck(
            "\"abc\"\t\"def\"\r\n",
            TsvStringList.EMPTY.concat("abc")
                .concat("def")
                .lastLineBreak()
        );
    }

    @Test
    public void testParseQuotedSeparatorAndNl() {
        this.parseStringAndCheck(
            "\"abc\"\t\"def\"\n",
            TsvStringList.EMPTY.concat("abc")
                .concat("def")
                .lastLineBreak()
        );
    }

    @Override
    public TsvStringList parseString(final String text) {
        return TsvStringList.parse(text);
    }

    // HasText..........................................................................................................

    @Test
    public void testTextWithEscapingUnnecessary() {
        final String text = "\tabc\tdef\t\tg";

        this.textAndCheckAndParseCheck(
            TsvStringList.parse(text),
            text
        );
    }

    @Test
    public void testTextWithDoubleQuotes() {
        this.textAndCheckAndParseCheck(
            TsvStringList.EMPTY
                .concat("a1")
                .concat("\"Hello\""),
            "a1\t\"\"\"Hello\"\"\""
        );
    }

    @Test
    public void testTextWithTab() {
        this.textAndCheckAndParseCheck(
            TsvStringList.EMPTY
                .concat("a1")
                .concat("tab\t"),
            "a1\t\"tab\t\""
        );
    }

    @Test
    public void testTextWithCr() {
        this.textAndCheckAndParseCheck(
            TsvStringList.EMPTY
                .concat("a1")
                .concat("cr\r"),
            "a1\t\"cr\r" +
                "\""
        );
    }

    @Test
    public void testTextWithNl() {
        this.textAndCheckAndParseCheck(
            TsvStringList.EMPTY
                .concat("a1")
                .concat("nl\n"),
            "a1\t\"nl\n" +
                "\""
        );
    }

    @Test
    public void testTextMixed() {
        this.textAndCheckAndParseCheck(
            TsvStringList.EMPTY
                .concat("a1")
                .concat("Hello\"\r\n\tHello2")
                .concat("nl\n"),
            "a1\t\"Hello\"\"\r\n\tHello2\"\t\"nl\n" +
                "\""
        );
    }

    private void textAndCheckAndParseCheck(final TsvStringList list,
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

    // CanRemoveTrailingNullOrEmptyStrings..............................................................................

    @Test
    public void testCanRemoveTrailingNullOrEmptyStringsWhenNone() {
        this.removeTrailingNullOrEmptyStringsAndCheck(
            this.parseString("aaa\tbbb\tccc")
        );
    }

    @Test
    public void testCanRemoveTrailingNullOrEmptyStringsWhenSome() {
        this.removeTrailingNullOrEmptyStringsAndCheck(
            this.parseString("aaa\tbbb\tccc\t"),
            this.parseString("aaa\tbbb\tccc")
        );
    }

    @Test
    public void testCanRemoveTrailingNullOrEmptyStringsWhenSome2() {
        this.removeTrailingNullOrEmptyStringsAndCheck(
            this.parseString("aaa\tbbb\tccc\t\t\t"),
            this.parseString("aaa\tbbb\tccc")
        );
    }

    // HasCsvStringList..................................................................................................

    @Test
    public void testCsvStringList() {
        final String csv = "111\taaa\tbbb";

        this.csvStringListAndCheck(
            TsvStringList.parse(csv),
            csv.replace('\t', ',')
        );
    }

    // HasTextWithSeparator.............................................................................................

    @Test
    public void testHasTextWithSeparatorDifferentSeparator() {
        this.textWithSeparatorAndCheck(
            TsvStringList.parse("aaa\tbb\tcc"),
            ";",
            "aaa;bb;cc"
        );
    }

    // CanFirstOrEmpty..................................................................................................

    @Test
    public void testFirstOrEmptyWhenEmpty() {
        this.firstOrEmptyAndCheck(
            TsvStringList.EMPTY
        );
    }

    @Test
    public void testFirstOrEmptyWhenNotEmpty() {
        final String first = "111";

        this.firstOrEmptyAndCheck(
            TsvStringList.EMPTY.concat(
                first
            ).concat("222"),
            first
        );
    }

    // HasTsvStringList.................................................................................................

    @Test
    public void testTsvStringList() {
        final TsvStringList list = TsvStringList.parse("111\t222\taaa\tbbb");

        assertSame(
            list.tsvStringList(),
            list
        );
    }

    // HasMultiLineText.................................................................................................

    @Test
    public void testMultiLineTextWithLineBreaks() {
        this.multiLineTextAndCheck(
            this.parseString("a\tb\tc\td")
                .setLineBreak(0)
                .setLineBreak(2),
            TEXT_CONTEXT,
            "a\nb\tc\nd"
        );
    }

    @Test
    public void testMultiLineTextWithLineBreaks2() {
        final String text = "a\nb\tc\nd";

        this.multiLineTextAndCheck(
            this.parseString(text),
            TEXT_CONTEXT,
            text
        );
    }

    // class............................................................................................................

    @Override
    public Class<TsvStringList> type() {
        return TsvStringList.class;
    }
}
