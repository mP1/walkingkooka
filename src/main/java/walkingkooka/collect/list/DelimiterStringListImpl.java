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

import walkingkooka.text.CharacterConstant;
import walkingkooka.text.HasMultiLineText;
import walkingkooka.text.HasTextWithSeparator;
import walkingkooka.text.LineEnding;
import walkingkooka.text.MultiLineText;
import walkingkooka.text.SupportsLineBreakDelimiter;
import walkingkooka.text.TextContext;

import java.util.AbstractList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Base class for both {@link CsvStringList} and {@link TsvStringList}.
 */
abstract class DelimiterStringListImpl<T extends DelimiterStringListImpl<T>> extends AbstractList<String>
    implements CanRemoveTrailingNullOrEmptyStrings,
    DelimiterStringList,
    ImmutableListDefaults<T, String>,
    HasCsvStringList,
    HasPipeStringList,
    HasSemiColonStringList,
    HasTsvStringList,
    HasMultiLineText,
    HasTextWithSeparator,
    SupportsLineBreakDelimiter<T> {

    /**
     * Package private ctor use #parse or any would be mutator methods.
     */
    DelimiterStringListImpl(final List<DelimiterStringListImplElement> strings) {
        super();
        this.strings = strings;
    }

    /**
     * Returns a {@link List} containing all the lines.
     */
    public final List<T> lines() {
        if (null == this.lines) {
            final List<DelimiterStringListImplElement> strings = this.strings;
            final List<T> lines = Lists.array();

            int first = 0;
            int last = 0;

            for (final DelimiterStringListImplElement string : strings) {
                if (string.isLineBreak()) {
                    last++;

                    lines.add(
                        this.subList(
                            first,
                            last
                        )
                    );

                    first = last;
                    continue;
                }

                last++;
            }

            // last line might not have a trailing EOL
            if (first != last) {
                lines.add(
                    this.subList(
                        first,
                        last
                    )
                );
            }

            this.lines = Lists.readOnly(lines);
        }
        return this.lines;
    }

    /**
     * Lazy cache of the list holding lines within this {@link DelimiterStringListImpl}.
     */
    private List<T> lines;

    // ImmutableList....................................................................................................

    @Override
    public final String get(final int index) {
        final DelimiterStringListImplElement string = this.strings.get(index);
        return null != string ?
            string.string :
            null;
    }

    @Override
    public final T deleteAtIndex(final int index) {
        final List<DelimiterStringListImplElement> strings = Lists.array();
        strings.addAll(this.strings);
        strings.remove(index);

        return this.replaceStrings(strings);
    }

    @Override
    public final T deleteAll(final Collection<String> strings) {
        Objects.requireNonNull(strings, "strings");

        return this.deleteStringsIf(
            (final DelimiterStringListImplElement element) -> strings.contains(element.string)
        );
    }

    @Override
    public final T deleteIf(final Predicate<? super String> predicate) {
        Objects.requireNonNull(predicate, "predicate");

        return this.deleteStringsIf(
            (final DelimiterStringListImplElement element) -> predicate.test(element.string)
        );
    }

    private T deleteStringsIf(final Predicate<DelimiterStringListImplElement> predicate) {
        final List<DelimiterStringListImplElement> deleteAll = Lists.array();
        deleteAll.addAll(this.strings);
        deleteAll.removeIf(predicate);

        return this.replaceStrings(deleteAll);
    }

    @Override
    public final T swap(final int left,
                        final int right) {
        T swapped = (T) this;

        if (left != right) {
            final List<DelimiterStringListImplElement> before = this.strings;

            final DelimiterStringListImplElement leftString = before.get(left);
            final DelimiterStringListImplElement rightString = before.get(right);
            if (false == leftString.equals(rightString)) {

                // different need to return a new DelimiterStringListImpl
                final List<DelimiterStringListImplElement> after = Lists.array();
                after.addAll(before);

                after.set(
                    right,
                    leftString
                );
                after.set(
                    left,
                    rightString
                );

                swapped = this.replaceStrings(after);
            }
        }

        return swapped;
    }

    @Override
    public final T setElements(final Collection<String> strings) {
        final T list;

        if (strings instanceof CsvStringList) {
            list = this.setCsvStringList((CsvStringList) strings);
        } else {
            if (strings instanceof PipeStringList) {
                list = this.setPipeStringList(
                    ((PipeStringList) strings)
                );
            } else {
                if (strings instanceof SemiColonStringList) {
                    list = this.setSemiColonStringList(
                        ((SemiColonStringList) strings)
                    );
                } else {
                    if (strings instanceof TsvStringList) {
                        list = this.setTsvStringList(
                            ((TsvStringList) strings)
                        );
                    } else {
                        Objects.requireNonNull(strings, "strings");

                        final List<DelimiterStringListImplElement> previous = this.strings;
                        final List<DelimiterStringListImplElement> next = Lists.array();
                        int i = 0;

                        for (final String string : strings) {
                            Objects.requireNonNull(strings, "includes null string");

                            next.add(
                                i < previous.size() ?
                                    previous.get(i)
                                        .setString(string) :
                                    DelimiterStringListImplElement.string(string)
                            );

                            i++;
                        }

                        list = previous.equals(next) ?
                            (T) this :
                            this.setStrings(next);
                    }
                }
            }
        }

        return list;
    }

    @Override
    public final T subList(final int from,
                           final int to) {
        return (T) this.subListMaybeSame(
            from,
            to,
            () -> this.replaceStrings(
                this.strings.subList(
                    from,
                    to
                )
            )
        );
    }

    abstract T setCsvStringList(final CsvStringList csvStringList);

    abstract T setPipeStringList(final PipeStringList pipeStringList);

    abstract T setSemiColonStringList(final SemiColonStringList semiColonStringList);

    abstract T setTsvStringList(final TsvStringList tsvStringList);

    private T setStrings(final List<DelimiterStringListImplElement> strings) {
        return this.strings.equals(strings) ?
            (T) this :
            this.replaceStrings(strings);
    }

    abstract T replaceStrings(final List<DelimiterStringListImplElement> strings);

    @Override
    public final int size() {
        return this.strings.size();
    }

    @Override
    public final void elementCheck(final String string) {
        Objects.requireNonNull(string, "string");
    }

    final List<DelimiterStringListImplElement> strings;

    // HasCsvStringList.................................................................................................

    @Override
    public final CsvStringList csvStringList() {
        return CsvStringList.EMPTY.setElements(this);
    }

    // HasPipeStringList................................................................................................

    @Override
    public final PipeStringList pipeStringList() {
        return PipeStringList.EMPTY.setElements(this);
    }

    // HasSemiColonStringList...........................................................................................

    @Override
    public final SemiColonStringList semiColonStringList() {
        return SemiColonStringList.EMPTY.setElements(this);
    }

    // HasMultiLineText.................................................................................................

    /**
     * Returns this value as text with the given {@link TextContext}.
     */
    @Override
    public final MultiLineText multiLineText(final TextContext context) {

        Objects.requireNonNull(context, "context");

        final StringBuilder b = new StringBuilder();

        int i = -1;
        for (String string : this) {
            if (i >= 0) {
                b.append(
                    this.multiLineTextSeparator(
                        i,
                        context
                    )
                );
            }
            i++;

            // escape eols.
            b.append(
                string.replace("\r", "\\r")
                    .replace("\n", "\\n")
            );
        }

        if (i >= 0) {
            final CharSequence next = this.multiLineTextSeparator(
                i,
                context
            );
            if (next instanceof LineEnding) {
                b.append(next);
            }
        }

        return MultiLineText.EMPTY.setText(
            b.toString()
        );
    }

    private CharSequence multiLineTextSeparator(final int i,
                                                final TextContext context) {
        return this.lineBreak(i) ?
            context.lineEnding() :
            this.defaultTextSeparator();
    }

    // HasTextWithSeparator.............................................................................................

    @Override
    public final CharSequence defaultTextSeparator() {
        return this.characterConstant();
    }

    @Override
    public final CharSequence textSeparator(final int index) {
        return this.characterConstant();
    }

    abstract CharacterConstant characterConstant();

    /**
     * Note strings with quotes, commas, CR or NL will be quoted and double quotes escaped.
     */
    @Override
    public final String textWithSeparator(final CharSequence separator) {
        final String stringSeparator = String.valueOf(separator);

        return this.characterConstant()
            .toDelimiteredString(
                this,
                (int position) -> stringSeparator
            );
    }

    // HasTsvStringList.................................................................................................

    @Override
    public final TsvStringList tsvStringList() {
        return TsvStringList.EMPTY.setElements(this);
    }

    // SupportsLineBreakDelimiter.......................................................................................

    @Override
    public final boolean lineBreak(final int index) {
        return this.strings.get(index) instanceof DelimiterStringListImplElementStringLineBreak;
    }

    @Override
    public final T setLineBreak(final int index) {
        final T after;

        if (this.lineBreak(index)) {
            after = (T) this;
        } else {
            final List<DelimiterStringListImplElement> copy = Lists.array();
            copy.addAll(this.strings);
            copy.set(
                index,
                copy.get(index)
                    .setLineBreak()
            );

            after = this.replaceStrings(copy);
        }

        return after;
    }

    @Override
    public final T removeLineBreak(final int index) {
        final T after;

        if (this.lineBreak(index)) {
            final List<DelimiterStringListImplElement> copy = Lists.array();
            copy.addAll(this.strings);
            copy.set(
                index,
                copy.get(index)
                    .removeLineBreak()
            );

            after = this.replaceStrings(copy);
        } else {
            after = (T) this;
        }

        return after;
    }

    @Override
    public final T clearAllLineBreaks() {
        return this.setStrings(
            this.strings.stream()
                .map(DelimiterStringListImplElement::removeLineBreak)
                .collect(Collectors.toList())
        );
    }

    @Override
    public final T setAllLineBreaks() {
        return this.setStrings(
            this.strings.stream()
                .map(DelimiterStringListImplElement::setLineBreak)
                .collect(Collectors.toList())
        );
    }

    // CanRemoveTrailingNullOrEmptyStrings..............................................................................

    /**
     * Process each line, removing trailing empty {@link String} except the first,
     * returning a new instance if any empties were removed.
     * <pre>
     * A,B,C,,
     * D,,E
     *
     * F
     *
     * A,B,C
     * D,,E
     *
     * F
     * /pre>
     */
    @Override
    public final T removeTrailingNullOrEmptyStrings() {
        final int newSize = this.size();

        final List<DelimiterStringListImplElement> before = this.strings;
        final List<DelimiterStringListImplElement> after = Lists.array();

        int i = 0;

        while (i < newSize) {
            final int startOfLine = i;
            int lastNonEmpty = i;
            int endOfLine = i;

            while (endOfLine < newSize) {
                final DelimiterStringListImplElement string = before.get(endOfLine);

                if (false == string.string.isEmpty()) {
                    // copy the empty strings between $startOfLine and  $endOfLine
                    for (int j = lastNonEmpty; j < endOfLine; j++) {
                        after.add(
                            before.get(j)
                        );
                    }
                    after.add(string);
                    lastNonEmpty = endOfLine + 1;

                    endOfLine++;

                    if (string.isLineBreak()) {
                        break;
                    }
                } else {

                    if (string.isLineBreak()) {
                        // special case so empty lines are empty as an empty string with a line-break
                        if (startOfLine == endOfLine) {
                            after.add(string);

                            endOfLine++; // next
                            break;
                        }

                        final int last = after.size() - 1;

                        after.set(
                            last,
                            after.get(last)
                                .setLineBreak()
                        );

                        endOfLine++; // next
                        break;
                    }

                    endOfLine++; // next
                }
            }

            i = endOfLine;
        }

        return after.size() == newSize ?
            (T) this :
            this.replaceStrings(after);
    }

    // HasDelimiterSeparatedValuesKind..................................................................................

    @Override
    public abstract DelimiterSeparatedValuesKind<T> delimiterSeparatedValuesKind();

    // equals...........................................................................................................

    @Override
    public final boolean equals(final Object other) {
        return this == other ||
            null != other &&
                this.getClass() == other.getClass() &&
                this.equals0(
                    (DelimiterStringListImpl<?>) other
                );
    }

    private boolean equals0(final DelimiterStringListImpl<?> other) {
        return this.strings.equals(other.strings);
    }
}
