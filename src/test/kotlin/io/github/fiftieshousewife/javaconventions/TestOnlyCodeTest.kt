package io.github.fiftieshousewife.javaconventions

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class TestOnlyCodeTest {

    private val main = """
        package com.example;

        public class Store {
            private final Map<String, Integer> counts = new HashMap<>();

            public int count(final String name) {
                return counts.getOrDefault(name, 0);
            }

            public void add(final String name) {
                counts.merge(name, 1, Integer::sum);
            }

            int size() {
                return counts.size();
            }

            @Override
            public String toString() {
                return "Store of " + size();
            }

            public static Store of(final String... names) {
                final Store store = new Store();
                for (final String name : names) {
                    store.add(name);
                }
                return store;
            }
        }
    """.trimIndent()

    private val test = """
        class StoreTest {
            @Test
            void counts() {
                assertThat(Store.of("a", "a").count("a")).isEqualTo(2);
            }
        }
    """.trimIndent()

    @Test
    fun `the declared methods are those not private and not overriding another`() {
        assertThat(TestOnlyCode.declaredIn(main)).containsExactly("count", "add", "size", "of")
    }

    @Test
    fun `methods only a test calls are found, and those main code calls are not`(@TempDir dir: File) {
        val mainFile = dir.resolve("Store.java").apply { writeText(main) }
        val testFile = dir.resolve("StoreTest.java").apply { writeText(test) }
        assertThat(TestOnlyCode.find(listOf(mainFile), listOf(testFile)).map { it.method })
            .containsExactly("count", "of")
    }
}
