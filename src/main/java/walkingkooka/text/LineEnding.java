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

import java.util.Arrays;
import java.util.Objects;

/**
 * A possible line ending. Note it is not possible to create instances only the available constants
 * or singletons may be used. Identity checking is always safe.
 */
public enum LineEnding implements CharSequence,
    HasLineEnding,
    HasText {

    /**
     * Carriage return
     */
    CR("\r"),

    /**
     * Carriage return new line
     */
    CRNL("\r\n"),

    /**
     * New line
     */
    NL("\n"),

    /**
     * None
     */
    NONE("");

    /**
     * The actual system line ending.
     */
    //public final static LineEnding SYSTEM = from(SystemProperty.LINE_SEPARATOR.requiredPropertyValue());
    // j2cl SystemProperty is not supported due to AccessController usage. https://github.com/mP1/walkingkooka/issues/2438
    // default required because property will be absent https://github.com/mP1/walkingkooka/issues/2445
    public final static LineEnding SYSTEM = parse(System.getProperty("line.separator", "\n"));

    /**
     * THe default terminal {@link LineEnding} for TTYs etc.
     */
    public final static LineEnding TERMINAL = CRNL;

    /**
     * Returns the {@link LineEnding} matching the Enum name, or the value or an alias, such as LF being equivalent to {@link #NL}.
     */
    public static LineEnding parse(final String text) {
        Objects.requireNonNull(text, "text");

        final LineEnding lineEnding;

        if ("cr".equalsIgnoreCase(text)) {
            lineEnding = LineEnding.CR;
        } else {
            if ("crlf".equalsIgnoreCase(text)) {
                lineEnding = LineEnding.CRNL;
            } else {
                if ("lf".equalsIgnoreCase(text)) {
                    lineEnding = LineEnding.NL;
                } else {
                    lineEnding = Arrays.stream(values())
                        .filter(le -> le.name().equalsIgnoreCase(text) || le.value.equals(text))
                        .findFirst()
                        .orElseThrow(() -> new IllegalArgumentException("Unknown line ending " + CharSequences.quoteAndEscape(text)));
                }
            }
        }

        return lineEnding;
    }

    /**
     * Private constructor
     */
    LineEnding(final String value) {
        this.value = value;
    }

    /**
     * Replaces all line endings in the text with this.
     */
    public String replace(final String text) {
        Objects.requireNonNull(text, "text");

        return text.replaceAll(
            "\\r\\n?|\\n",
            this.value
        );
    }

    // HasLineEnding....................................................................................................

    @Override
    public LineEnding lineEnding() {
        return this;
    }

    // HasText..........................................................................................................

    @Override
    public String text() {
        return this.value;
    }

    // CharSequences....................................................................................................

    @Override
    public int length() {
        return this.value.length();
    }

    @Override
    public char charAt(final int index) {
        return this.value.charAt(index);
    }

    @Override
    public CharSequence subSequence(final int start, final int end) {
        final String value = this.value;
        return (start == 0) && (end == value.length()) ? this : this.value.subSequence(start, end);
    }

    private final String value;

    // Object...........................................................................................................

    /**
     * Dumps the actual {@link String} holding the line ending characters.
     */
    @Override
    public String toString() {
        return this.value;
    }
}
