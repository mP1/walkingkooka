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

import walkingkooka.EndOfTextException;
import walkingkooka.InvalidCharacterException;
import walkingkooka.NeverError;
import walkingkooka.io.FileExtension;
import walkingkooka.io.HasFileExtension;
import walkingkooka.text.CharSequences;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * An enumeration with type safe methods to parse, fetch an empty instance and get the actual separator character.
 * Possible new entries include SEMI-COLON and PIPE.
 */
public final class DelimiterSeparatedValuesKind<T extends DelimiterStringList<T>>
    implements CharSequence,
    HasDelimiterSeparatedValuesKind,
    HasFileExtension {

    public final static DelimiterSeparatedValuesKind<CsvStringList> COMMA = new DelimiterSeparatedValuesKind<>(
        ',',
        (final List<DelimiterStringListImplElement> elements) -> elements.isEmpty() ?
            CsvStringList.EMPTY :
            new CsvStringList(elements),
        CsvStringList.EMPTY,
        FileExtension.CSV
    );

    public final static DelimiterSeparatedValuesKind<PipeStringList> PIPE = new DelimiterSeparatedValuesKind<>(
        '|',
        (final List<DelimiterStringListImplElement> elements) -> elements.isEmpty() ?
            PipeStringList.EMPTY :
            new PipeStringList(elements),
        PipeStringList.EMPTY,
        FileExtension.PIPE
    );

    public final static DelimiterSeparatedValuesKind<SemiColonStringList> SEMI_COLON = new DelimiterSeparatedValuesKind<>(
        ';',
        (final List<DelimiterStringListImplElement> elements) -> elements.isEmpty() ?
            SemiColonStringList.EMPTY :
            new SemiColonStringList(elements),
        SemiColonStringList.EMPTY,
        FileExtension.SEMI_COLON
    );
    
    public final static DelimiterSeparatedValuesKind<TsvStringList> TAB = new DelimiterSeparatedValuesKind<>(
        '\t',
        (final List<DelimiterStringListImplElement> elements) -> elements.isEmpty() ?
            TsvStringList.EMPTY :
            new TsvStringList(elements),
        TsvStringList.EMPTY,
        FileExtension.TSV
    );

    private DelimiterSeparatedValuesKind(final char character,
                                         final Function<List<DelimiterStringListImplElement>, T> newInstance,
                                         final T empty,
                                         final FileExtension fileExtension) {
        super();
        this.character = character;
        this.toString = String.valueOf(character);

        this.newInstance = newInstance;

        this.empty = empty;

        this.fileExtension = Optional.of(fileExtension);
    }

    public char character() {
        return this.character;
    }

    private final char character;

    /**
     * Parses the given {@link String}, adding each encountered element to the given {@link Consumer}.
     */
    public T parse(final String text) {
        Objects.requireNonNull(text, "text");

        final char separatorChar = this.character;
        final List<DelimiterStringListImplElement> strings = Lists.array();

        final int MODE_FIRST_CHAR_AFTER_DELIMITER = 1;
        final int MODE_FIRST_CHAR_AFTER_NL = 2;
        final int MODE_NL_OR_FIRST_CHAR = 3;
        final int MODE_INSIDE_QUOTED = 4;
        final int MODE_TERMINATING_QUOTE = 5;
        final int MODE_RAW_TEXT = 6;

        int mode = MODE_FIRST_CHAR_AFTER_DELIMITER;

        StringBuilder element = null;

        int i = 0;
        final int length = text.length();

        while (i < length) {
            final char c = text.charAt(i);

            switch (mode) {
                case MODE_NL_OR_FIRST_CHAR:
                    // skip the NL after a CR
                    if (NL_CHAR == c) {
                        mode = MODE_FIRST_CHAR_AFTER_NL;
                        break;
                    }
                case MODE_FIRST_CHAR_AFTER_DELIMITER:
                case MODE_FIRST_CHAR_AFTER_NL:
                    switch (c) {
                        case CR_CHAR:
                            strings.add(
                                DelimiterStringListImplElement.stringLineBreak("")
                            );

                            mode = MODE_NL_OR_FIRST_CHAR;
                            break;
                        case NL_CHAR:
                            mode = MODE_FIRST_CHAR_AFTER_NL;

                            strings.add(
                                DelimiterStringListImplElement.stringLineBreak("")
                            );
                            break;
                        case DOUBLE_QUOTE_CHAR:
                            element = new StringBuilder();
                            mode = MODE_INSIDE_QUOTED;
                            break;
                        default:
                            if (separatorChar == c) {
                                mode = MODE_FIRST_CHAR_AFTER_DELIMITER;

                                strings.add(
                                    DelimiterStringListImplElement.string("")
                                );
                            } else {
                                element = new StringBuilder()
                                    .append(c);
                                mode = MODE_RAW_TEXT;
                            }
                            break;
                    }
                    break;
                case MODE_INSIDE_QUOTED:
                    switch (c) {
                        // double quote could be end of quoted string or escaped double quote.
                        case DOUBLE_QUOTE_CHAR:
                            mode = MODE_TERMINATING_QUOTE;
                            break;
                        default:
                            element.append(c);
                            break;
                    }
                    break;
                case MODE_TERMINATING_QUOTE:
                    switch (c) {
                        case DOUBLE_QUOTE_CHAR:
                            element.append(DOUBLE_QUOTE_CHAR);
                            mode = MODE_INSIDE_QUOTED;
                            break;
                        case CR_CHAR:
                            strings.add(
                                DelimiterStringListImplElement.stringLineBreak(
                                    element.toString()
                                )
                            );

                            mode = MODE_NL_OR_FIRST_CHAR;
                            break;
                        case NL_CHAR:
                            strings.add(
                                DelimiterStringListImplElement.stringLineBreak(
                                    element.toString()
                                )
                            );

                            mode = MODE_FIRST_CHAR_AFTER_NL;
                            break;
                        default:
                            if (separatorChar == c) {
                                // quote was terminating
                                strings.add(
                                    DelimiterStringListImplElement.string(
                                        element.toString()
                                    )
                                );

                                mode = MODE_FIRST_CHAR_AFTER_DELIMITER;
                            } else {
                                // trailing quote must be followed by separator or EOF, trailing spaces etc are an ICE.
                                throw new InvalidCharacterException(
                                    text,
                                    i
                                );
                            }
                    }
                    break;
                case MODE_RAW_TEXT:
                    switch (c) {
                        case DOUBLE_QUOTE_CHAR:
                            throw new InvalidCharacterException(
                                text,
                                i
                            );
                        case CR_CHAR:
                            strings.add(
                                DelimiterStringListImplElement.stringLineBreak(
                                    element.toString()
                                )
                            );

                            mode = MODE_NL_OR_FIRST_CHAR;
                            break;
                        case NL_CHAR:
                            strings.add(
                                DelimiterStringListImplElement.stringLineBreak(
                                    element.toString()
                                )
                            );
                            mode = MODE_FIRST_CHAR_AFTER_DELIMITER;
                            break;
                        default:
                            if (separatorChar == c) {
                                strings.add(
                                    DelimiterStringListImplElement.string(
                                        element.toString()
                                    )
                                );
                                mode = MODE_FIRST_CHAR_AFTER_DELIMITER;
                            } else {
                                element.append(c);
                            }
                            break;
                    }
                    break;
                default:
                    NeverError.unhandledCase(
                        mode,
                        MODE_NL_OR_FIRST_CHAR,
                        MODE_FIRST_CHAR_AFTER_DELIMITER,
                        MODE_INSIDE_QUOTED,
                        MODE_TERMINATING_QUOTE,
                        MODE_RAW_TEXT
                    );
            }

            i++;
        }

        // EOT
        switch (mode) {
            case MODE_NL_OR_FIRST_CHAR:
            case MODE_FIRST_CHAR_AFTER_NL:
                // dont insert an empty record after last LineEnding
                break;
            case MODE_FIRST_CHAR_AFTER_DELIMITER:
                // last character was COMMA or TSV insert empty String
                if (0 != i) {
                    strings.add(
                        DelimiterStringListImplElement.string("")
                    );
                }
                break;
            case MODE_INSIDE_QUOTED:
                throw new EndOfTextException("Missing terminating '\"\'");
            case MODE_TERMINATING_QUOTE:
            case MODE_RAW_TEXT:
                strings.add(
                    DelimiterStringListImplElement.string(element.toString())
                );
                break;
            default:
                NeverError.unhandledCase(
                    mode,
                    MODE_NL_OR_FIRST_CHAR,
                    MODE_FIRST_CHAR_AFTER_DELIMITER,
                    MODE_FIRST_CHAR_AFTER_NL,
                    MODE_INSIDE_QUOTED,
                    MODE_TERMINATING_QUOTE,
                    MODE_RAW_TEXT
                );
        }

        return this.newInstance.apply(strings);
    }

    private final static char CR_CHAR = '\r';

    private final static char NL_CHAR = '\n';

    private final static char DOUBLE_QUOTE_CHAR = '"';

    final Function<List<DelimiterStringListImplElement>, T> newInstance;

    /**
     * Getter that returns the matching empty {@link DelimiterStringList} which also has this {@link DelimiterSeparatedValuesKind}.
     */
    public T empty() {
        return this.empty;
    }

    private final T empty;

    // escape...........................................................................................................

    /**
     * Escapes the given raw {@link String text} using CSV escaping rules, making it safe for the text representation.
     */
    public String escape(final String text) {
        String escaped = text;

        final int length = text.length();
        for (int i = 0; i < length; i++) {

            final char c = text.charAt(i);
            if(DOUBLE_QUOTE_CHAR == c || CR_CHAR == c || NL_CHAR == c || this.character == c) {
                escaped = DOUBLE_QUOTE_STRING.concat(
                    text.replace(
                        DOUBLE_QUOTE_STRING,
                        DOUBLE_DOUBLE_QUOTE_STRING
                    )
                ).concat(DOUBLE_QUOTE_STRING);

                i = length;
            }
        }

        return escaped;
    }

    // unescape.........................................................................................................

    /**
     * THe inverse of {@link #escape(String)}.
     */
    public String unescape(final String text) {
        Objects.requireNonNull(text, "text");

        final String unescaped;

        final int length = text.length();
        if (0 == length) {
            unescaped = text;
        } else {
            final char c = text.charAt(0);
            if (DOUBLE_QUOTE_CHAR == c) {
                final int last = length - 1;

                if (length == 1 || DOUBLE_QUOTE_CHAR != text.charAt(last)) {
                    throw new InvalidCharacterException(
                        text,
                        last
                    );
                }

                unescaped = CharSequences.subSequence(
                        text,
                        1,
                        -1
                    ).toString()
                    .replace(
                        DOUBLE_DOUBLE_QUOTE_STRING,
                        DOUBLE_QUOTE_STRING
                    );
            } else {
                unescaped = text;
            }
        }

        return unescaped;
    }

    private final static String DOUBLE_QUOTE_STRING = "\"";
    private final static String DOUBLE_DOUBLE_QUOTE_STRING = "\"\"";

    // DelimiterStringListBuilder.......................................................................................

    public DelimiterStringListBuilder<T> builder() {
        return DelimiterStringListBuilderImpl.empty(this);
    }

    // HasDelimiterSeparatedValuesKind..................................................................................

    @Override
    public DelimiterSeparatedValuesKind<?> delimiterSeparatedValuesKind() {
        return this;
    }

    // HasFileExtension.................................................................................................

    @Override
    public Optional<FileExtension> fileExtension() {
        return this.fileExtension;
    }

    private final Optional<FileExtension> fileExtension;

    // CharSequence.....................................................................................................

    @Override
    public int length() {
        return 1;
    }

    @Override
    public char charAt(final int index) {
        if(0 != index) {
            throw new StringIndexOutOfBoundsException("Invalid index " + index + " != 1");
        }
        return this.character;
    }

    @Override
    public CharSequence subSequence(final int start,
                                    final int end) {
        if (0 != start) {
            throw new StringIndexOutOfBoundsException("Invalid start index " + start + " != 0");
        }
        if (1 != end) {
            throw new StringIndexOutOfBoundsException("Invalid end index " + end + " != 1");
        }
        return this;
    }

    // Object...........................................................................................................

    @Override
    public String toString() {
        return this.toString;
    }

    private final String toString;
}
