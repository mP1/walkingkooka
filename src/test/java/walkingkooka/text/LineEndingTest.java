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

import org.junit.jupiter.api.Test;
import walkingkooka.ToStringTesting;
import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.test.ParseStringTesting;

import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

final public class LineEndingTest implements PublicClassTesting<LineEnding>,
    CharSequenceTesting2<LineEnding>,
    ParseStringTesting<LineEnding>,
    HasLineEndingTesting,
    HasTextTesting,
    ToStringTesting {

    // replace..........................................................................................................

    @Test
    public void testReplaceWithNullTextFails() {
        assertThrows(
            NullPointerException.class,
            () -> LineEnding.CR.replace(null)
        );
    }

    @Test
    public void testReplaceWithoutLineEndingsCr() {
        this.replaceAndCheck(
            LineEnding.CR,
            "Hello"
        );
    }

    @Test
    public void testReplaceWithoutLineEndingsCrNl() {
        this.replaceAndCheck(
            LineEnding.CRNL,
            "Hello"
        );
    }

    @Test
    public void testReplaceMixedLineEndingsCr() {
        this.replaceAndCheck(
            LineEnding.CR,
            "First\r" +
                "Second\n" +
                "Third\r\n" +
                "Fourth",
            "First\r" +
                "Second\r" +
                "Third\r" +
                "Fourth"
        );
    }

    @Test
    public void testReplaceMixedLineEndingsCrNl() {
        this.replaceAndCheck(
            LineEnding.CRNL,
            "First\r" +
                "Second\n" +
                "Third\r\n" +
                "Fourth",
            "First\r\n" +
                "Second\r\n" +
                "Third\r\n" +
                "Fourth"
        );
    }

    @Test
    public void testReplaceMixedLineEndingsNl() {
        this.replaceAndCheck(
            LineEnding.NL,
            "First\r" +
                "Second\n" +
                "Third\r\n" +
                "Fourth",
            "First\n" +
                "Second\n" +
                "Third\n" +
                "Fourth"
        );
    }

    @Test
    public void testReplaceMultipleBlankLinesCr() {
        this.replaceAndCheck(
            LineEnding.CR,
            "First\r" +
                "\r\n" +
                "\n" +
                "Fourth",
            "First\r" +
                "\r" +
                "\r" +
                "Fourth"
        );
    }

    @Test
    public void testReplaceMultipleBlankLinesCrNl() {
        this.replaceAndCheck(
            LineEnding.CRNL,
            "First\r" +
                "\r\n" +
                "\n" +
                "Fourth",
            "First\r\n" +
                "\r\n" +
                "\r\n" +
                "Fourth"
        );
    }

    @Test
    public void testReplaceMultipleBlankLinesNl() {
        this.replaceAndCheck(
            LineEnding.NL,
            "First\r" +
                "\r\n" +
                "\n" +
                "Fourth",
            "First\n" +
                "\n" +
                "\n" +
                "Fourth"
        );
    }

    @Test
    public void testReplaceMultipleBlankLinesNone() {
        this.replaceAndCheck(
            LineEnding.NONE,
            "First\r" +
                "\n" +
                "\r\n" +
                "Fourth",
            "First" +
                "Fourth"
        );
    }

    @Test
    public void testReplaceMixedLineEndingsNone() {
        this.replaceAndCheck(
            LineEnding.NONE,
            "First\r" +
                "Second\n" +
                "Third\r\n" +
                "Fourth",
            "First" +
                "Second" +
                "Third" +
                "Fourth"
        );
    }

    private void replaceAndCheck(final LineEnding lineEnding,
                                 final String text) {
        this.replaceAndCheck(
            lineEnding,
            text,
            text
        );
    }

    private void replaceAndCheck(final LineEnding lineEnding,
                                 final String text,
                                 final String expected) {
        this.checkEquals(
            expected,
            lineEnding.replace(text),
            text
        );
    }

    // HasLineEnding....................................................................................................

    @Test
    public void testHasLineEnding() {
        this.lineEndingAndCheck(
            LINE_ENDING,
            LINE_ENDING
        );
    }

    // parse............................................................................................................

    @Override
    public void testParseStringEmptyFails() {
        throw new UnsupportedOperationException();
    }

    @Test
    public void testParseUnknownFails() {
        assertThrows(
            IllegalArgumentException.class,
            () -> LineEnding.parse("UNKNOWN LINE ENDING")
        );
    }

    @Test
    public void testParseEmpty() {
        assertSame(
            LineEnding.NONE,
            LineEnding.parse("")
        );
    }

    @Test
    public void testParseCrLowercase() {
        this.parseStringAndCheck(
            "cr",
            LineEnding.CR
        );
    }

    @Test
    public void testParseCrUpperCase() {
        this.parseStringAndCheck(
            "CR",
            LineEnding.CR
        );
    }

    @Test
    public void testParseBackslashCr() {
        this.parseStringAndCheck(
            "\r",
            LineEnding.CR
        );
    }

    @Test
    public void testParseCrlfLowerCase() {
        this.parseStringAndCheck(
            "crlf",
            LineEnding.CRNL
        );
    }

    @Test
    public void testParseCrNlUpperCase() {
        this.parseStringAndCheck(
            "CRLF",
            LineEnding.CRNL
        );
    }

    @Test
    public void testParseBackslashCrBackslashNl() {
        this.parseStringAndCheck(
            "\r\n",
            LineEnding.CRNL
        );
    }

    @Test
    public void testParseLfLowerCase() {
        this.parseStringAndCheck(
            "lf",
            LineEnding.NL
        );
    }

    @Test
    public void testParseLfUpperCase() {
        this.parseStringAndCheck(
            "LF",
            LineEnding.NL
        );
    }

    @Test
    public void testParseNlLowerCase() {
        this.parseStringAndCheck(
            "nl",
            LineEnding.NL
        );
    }

    @Test
    public void testParseNlUpperCase() {
        this.parseStringAndCheck(
            "NL",
            LineEnding.NL
        );
    }

    @Test
    public void testParseBackslashN() {
        this.parseStringAndCheck(
            "\n",
            LineEnding.NL
        );
    }

    @Override
    public LineEnding parseString(final String text) {
        return LineEnding.parse(text);
    }

    @Override
    public LineEnding createCharSequence() {
        return LineEnding.CR;
    }

    @Test
    public void testSystem() {
        assertNotSame(LineEnding.SYSTEM, LineEnding.NONE);
    }

    // HasText..........................................................................................................

    @Test
    public void testText() {
        this.textAndCheck(
            LineEnding.CRNL,
            "\r\n"
        );
    }

    // toString.........................................................................................................

    @Test
    public void testToStringCr() {
        this.toStringAndCheck(
            LineEnding.CR,
            "\r"
        );
    }

    @Test
    public void testToStringCrNl() {
        this.toStringAndCheck(
            LineEnding.CRNL,
            "\r\n"
        );
    }

    @Test
    public void testToStringNl() {
        this.toStringAndCheck(
            LineEnding.NL,
            "\n"
        );
    }

    @Test
    public void testToStringNone() {
        this.toStringAndCheck(
            LineEnding.NONE,
            ""
        );
    }

    // Object...........................................................................................................

    @Test
    public void testEqualsDifferent() {
        this.checkNotEquals(LineEnding.NL);
    }

    @Override
    public LineEnding createObject() {
        return this.createCharSequence();
    }

    // class............................................................................................................

    @Override
    public Class<LineEnding> type() {
        return LineEnding.class;
    }

    @Override
    public void testTypeNaming() {
        throw new UnsupportedOperationException();
    }
}
