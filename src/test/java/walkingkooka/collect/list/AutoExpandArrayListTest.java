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
import walkingkooka.collect.iterator.IteratorTesting;
import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.reflect.ThrowableTesting;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;

public final class AutoExpandArrayListTest implements ListTesting2<AutoExpandArrayList<String>, String>, 
    IteratorTesting,
    ThrowableTesting,
    PublicClassTesting<AutoExpandArrayList<String>> {

    // setSize..........................................................................................................

    @Test
    public void testSetSizeWithNegativeSizeFails() {
        this.getMessageAndCheck(
            assertThrows(
                IllegalArgumentException.class,
                () -> AutoExpandArrayList.empty()
                    .setSize(-12)
            ),
            "Invalid size -12 < 0"
        );
    }

    @Test
    public void testSetSizeWithSame() {
        final AutoExpandArrayList<String> list = AutoExpandArrayList.empty();

        this.setSizeAndCheck(
            list,
            0
        );
    }

    @Test
    public void testSetSizeWithSame2() {
        final AutoExpandArrayList<String> list = AutoExpandArrayList.empty();
        list.add("AAA");
        list.add("BBB");

        this.setSizeAndCheck(
            list,
            2,
            "AAA",
            "BBB"
        );
    }

    @Test
    public void testSetSizeWithLess() {
        final AutoExpandArrayList<String> list = AutoExpandArrayList.empty();
        list.add("AAA");
        list.add("BBB");

        this.setSizeAndCheck(
            list,
            1,
            "AAA"
        );
    }

    @Test
    public void testSetSizeWithLess2() {
        final AutoExpandArrayList<String> list = AutoExpandArrayList.empty();
        list.add("AAA");
        list.add("BBB");
        list.add("CCC");

        this.setSizeAndCheck(
            list,
            1,
            "AAA"
        );
    }

    @Test
    public void testSetSizeWithMore() {
        final AutoExpandArrayList<String> list = AutoExpandArrayList.empty();
        list.add("AAA");
        list.add("BBB");

        this.setSizeAndCheck(
            list,
            3,
            "AAA",
            "BBB",
            null
        );
    }

    @Test
    public void testSetSizeWithMore2() {
        final AutoExpandArrayList<String> list = AutoExpandArrayList.empty();
        list.add("AAA");
        list.add("BBB");
        list.add("CCC");

        this.setSizeAndCheck(
            list,
            4,
            "AAA",
            "BBB",
            "CCC",
            null // inserted null
        );
    }

    @Test
    public void testSetSizeWithMore3() {
        final AutoExpandArrayList<String> list = AutoExpandArrayList.empty();
        list.add("AAA");
        list.add("BBB");
        list.add("CCC");

        this.setSizeAndCheck(
            list,
            5,
            "AAA",
            "BBB",
            "CCC",
            null, // inserted null
            null // inserted null
        );
    }

    private void setSizeAndCheck(final AutoExpandArrayList<String> list,
                                 final int size,
                                 final String... expected) {
        this.setSizeAndCheck(
            list,
            size,
            Lists.of(expected)
        );
    }

    private void setSizeAndCheck(final AutoExpandArrayList<String> list,
                                 final int size,
                                 final List<String> expected) {
        list.setSize(size);

        this.checkEquals(
            expected,
            list
        );
    }

    // removeTrailingNulls..............................................................................................

    @Test
    public void testRemoveTrailingNullsWhenEmpty() {
        this.removeTrailingNullsAndCheck(
            AutoExpandArrayList.empty()
        );
    }

    @Test
    public void testRemoveTrailingNullsWhenAllNulls() {
        final AutoExpandArrayList<String> list = AutoExpandArrayList.empty();
        list.setSize(1);

        this.sizeAndCheck(
            list,
            1
        );

        this.removeTrailingNullsAndCheck(
            list,
            0
        );
    }

    @Test
    public void testRemoveTrailingNullsWhenAllNulls2() {
        final AutoExpandArrayList<String> list = AutoExpandArrayList.empty();
        list.setSize(2);

        this.sizeAndCheck(
            list,
            2
        );

        this.removeTrailingNullsAndCheck(
            list,
            0
        );
    }

    @Test
    public void testRemoveTrailingNullsWhenNone() {
        final AutoExpandArrayList<String> list = AutoExpandArrayList.empty();
        list.add("AAA");

        this.removeTrailingNullsAndCheck(
            list
        );
    }

    @Test
    public void testRemoveTrailingNullsWhenNone2() {
        final AutoExpandArrayList<String> list = AutoExpandArrayList.empty();
        list.add("AAA");
        list.add("BBB");

        this.removeTrailingNullsAndCheck(
            list
        );
    }

    @Test
    public void testRemoveTrailingNullsWhenNoneIgnoresEarlierNull() {
        final AutoExpandArrayList<String> list = AutoExpandArrayList.empty();
        list.add("AAA");
        list.add(null);
        list.add("CCC");

        this.removeTrailingNullsAndCheck(
            list
        );
    }

    @Test
    public void testRemoveTrailingNullsWhenSomeRemoved() {
        final AutoExpandArrayList<String> list = AutoExpandArrayList.empty();
        list.add("AAA");
        list.add("BBB");
        list.add(null);

        this.removeTrailingNullsAndCheck(
            list,
            2
        );
    }

    @Test
    public void testRemoveTrailingNullsWhenSomeRemoved2() {
        final AutoExpandArrayList<String> list = AutoExpandArrayList.empty();
        list.add("AAA");
        list.add("BBB");
        list.add(null);
        list.add(null);

        this.removeTrailingNullsAndCheck(
            list,
            2
        );
    }

    private void removeTrailingNullsAndCheck(final AutoExpandArrayList<String> list) {
        this.removeTrailingNullsAndCheck(
            list,
            list.size()
        );
    }

    private void removeTrailingNullsAndCheck(final AutoExpandArrayList<String> list,
                                             final int newSize) {
        list.removeTrailingNulls();

        this.sizeAndCheck(
            list,
            newSize
        );
    }

    // List.............................................................................................................
    
    @Test
    public void testGetSize() {
        final AutoExpandArrayList<String> list = AutoExpandArrayList.empty();
        this.getAndCheck(list, 0, null);
    }

    @Test
    public void testGetGreaterThanSize() {
        final AutoExpandArrayList<String> list = AutoExpandArrayList.empty();
        this.getAndCheck(list, 10, null);
        this.sizeAndCheck(list, 0);
    }

    @Test
    public void testSetAndGet() {
        final AutoExpandArrayList<String> list = AutoExpandArrayList.empty();
        list.set(10, "!");

        this.getAndCheck(list, 10, "!");
        this.sizeAndCheck(list, 11);
    }

    @Test
    public void testIterator() {
        final AutoExpandArrayList<String> list = AutoExpandArrayList.empty();
        list.add("A");
        list.add("B");
        list.add("C");

        this.iterateAndCheck(
            list.iterator(),
            "A", "B", "C"
        );
    }

    @Test
    public void testSetExpandsWhenEmpty() {
        final AutoExpandArrayList<String> list = AutoExpandArrayList.empty();
        list.set(0, "A");

        this.getAndCheck(list, 0, "A");
        this.sizeAndCheck(list, 1);

        this.checkEquals(
            Lists.of("A"),
            list
        );
    }

    @Test
    public void testSetExpandsWhenEmpty2() {
        final AutoExpandArrayList<String> list = AutoExpandArrayList.empty();
        list.set(1, "B");

        this.getAndCheck(list, 1, "B");
        this.sizeAndCheck(list, 2);

        this.checkEquals(
            Lists.of(null, "B"),
            list
        );
    }

    @Test
    public void testSetExpandsWhenEmpty3() {
        final AutoExpandArrayList<String> list = AutoExpandArrayList.empty();
        list.set(10, "X");

        this.getAndCheck(list, 10, "X");
        this.sizeAndCheck(list, 11);

        this.checkEquals(
            Arrays.asList(null, null, null, null, null, null, null, null, null, null, "X"),
            list
        );
    }

    @Test
    public void testSetMany() {
        final AutoExpandArrayList<String> list = AutoExpandArrayList.empty();
        list.set(1, "B");
        list.set(2, "C");
        list.set(0, "A");

        this.sizeAndCheck(list, 3);

        this.checkEquals(
            Lists.of("A", "B", "C"),
            list
        );
    }

    @Test
    public void testAddAndSet() {
        final AutoExpandArrayList<String> list = AutoExpandArrayList.empty();
        list.add("A");
        list.add("B");
        list.set(0, "!");

        this.sizeAndCheck(list, 2);

        this.checkEquals(
            Lists.of("!", "B"),
            list
        );
    }

    @Test
    public void testAddAndSet2() {
        final AutoExpandArrayList<String> list = AutoExpandArrayList.empty();
        list.add("A");
        list.add("B");
        list.set(0, "!");
        list.set(3, "!!");

        this.sizeAndCheck(list, 4);

        this.checkEquals(
            Lists.of("!", "B", null, "!!"),
            list
        );
    }

    @Test
    public void testRemoveInvalidFails() {
        final AutoExpandArrayList<String> list = AutoExpandArrayList.empty();
        list.add("A");
        list.add("B");

        assertThrows(
            IndexOutOfBoundsException.class,
            () -> list.remove(2)
        );
    }

    @Override
    public AutoExpandArrayList<String> createList() {
        return AutoExpandArrayList.empty();
    }

    @Override
    public Class<AutoExpandArrayList<String>> type() {
        return Cast.to(AutoExpandArrayList.class);
    }
}
