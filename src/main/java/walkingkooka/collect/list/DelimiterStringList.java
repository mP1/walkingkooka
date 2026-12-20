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

import walkingkooka.text.HasLines;
import walkingkooka.text.HasMultiLineText;
import walkingkooka.text.HasTextWithSeparator;

/**
 * An {@link ImmutableList} of {@link String string values} with a delimiter such as CSV
 */
public interface DelimiterStringList<T extends DelimiterStringList<T>> extends StringLikeList,
    ImmutableList<String>,
    CanRemoveTrailingNullOrEmptyStrings,
    HasDelimiterSeparatedValuesKind,
    HasLines<T>,
    HasMultiLineText,
    HasTextWithSeparator {
}
