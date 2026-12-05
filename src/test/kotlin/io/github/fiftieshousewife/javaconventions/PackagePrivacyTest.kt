package io.github.fiftieshousewife.javaconventions

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import javax.tools.ToolProvider

class PackagePrivacyTest {

    private val sources = mapOf(
        "com/example/shop/Basket.java" to """
            package com.example.shop;

            public class Basket {
                public static final int MOST = 3;

                public int total() {
                    return count() * 2;
                }

                public int count() {
                    return MOST;
                }

                @Override
                public String toString() {
                    return "basket";
                }
            }
        """,
        "com/example/shop/Till.java" to """
            package com.example.shop;

            public class Till {
                public int ring(final Basket basket) {
                    return basket.count();
                }
            }
        """,
        "com/example/shop/Pricing.java" to """
            package com.example.shop;

            public interface Pricing {
                int price();
            }
        """,
        "com/example/shop/Fixed.java" to """
            package com.example.shop;

            public class Fixed implements Pricing {
                @Override
                public int price() {
                    return 1;
                }
            }
        """,
        "com/example/app/Main.java" to """
            package com.example.app;

            import com.example.shop.Basket;
            import com.example.shop.Pricing;

            public class Main {
                public static void main(final String[] args) {
                    final Pricing pricing = () -> Basket.MOST;
                    System.exit(new Basket().total() + pricing.price());
                }
            }
        """,
    )

    @Test
    fun `what only its own package uses could be package-private, and nothing that must stay public is reported`(
        @TempDir dir: File,
    ) {
        val sourceDir = dir.resolve("src")
        val files = sources.map { (path, text) ->
            sourceDir.resolve(path).apply { parentFile.mkdirs(); writeText(text.trimIndent()) }
        }
        val classesDir = dir.resolve("classes")
        val arguments = listOf("-d", classesDir.path) + files.map { it.path }
        ToolProvider.getSystemJavaCompiler().run(null, null, null, *arguments.toTypedArray())
        val classes = classesDir.walkTopDown().filter { it.extension == "class" }.toList()
        assertThat(PackagePrivacy.find(classes, classes, emptyList())).containsExactly(
            "com.example.shop.Basket.count() could be package-private",
            "com.example.shop.Fixed could be package-private",
            "com.example.shop.Till could be package-private",
        )
    }
}
