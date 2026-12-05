package io.github.fiftieshousewife.javaconventions

import org.assertj.core.api.Assertions.assertThat
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class CoverageTest {

    // Its test runs two of its three lines: 67%.
    private fun halfTested(project: SampleProject) = project.main(
        "com/example/Halves.java",
        """
        package com.example;

        public class Halves {
            public int first() {
                return 1;
            }

            public int second() {
                return 2;
            }
        }
        """,
    ).test(
        "com/example/HalvesTest.java",
        """
        package com.example;

        import static org.assertj.core.api.Assertions.assertThat;

        import org.junit.jupiter.api.Test;

        class HalvesTest {
            @Test
            void firstIsOne() {
                assertThat(new Halves().first()).isEqualTo(1);
            }
        }
        """,
    )

    @Test
    fun `line coverage under 80 percent fails the build`(@TempDir dir: File) {
        val result = halfTested(SampleProject(dir)).buildAndFail("jacocoTestCoverageVerification")
        assertThat(result.output).contains("lines covered ratio is 0.66, but expected minimum is 0.80")
    }

    @Test
    fun `an organisation can change the coverage floor`(@TempDir dir: File) {
        val result = halfTested(SampleProject(dir))
            .build("jacocoTestCoverageVerification", "-PunderTest.minLineCoverage=0.6")
        assertThat(result.task(":jacocoTestCoverageVerification")?.outcome).isEqualTo(TaskOutcome.SUCCESS)
    }

    // grade has three paths, none of them tested; name has one, tested. Coverage floor off, to see the method rule.
    private fun complexUntested(project: SampleProject) = project.main(
        "com/example/Grades.java",
        """
        package com.example;

        public class Grades {
            public String name() {
                return "grades";
            }

            public String grade(final int score) {
                if (score > 70) {
                    return "first";
                } else if (score > 60) {
                    return "upper second";
                }
                return "other";
            }
        }
        """,
    ).test(
        "com/example/GradesTest.java",
        """
        package com.example;

        import static org.assertj.core.api.Assertions.assertThat;

        import org.junit.jupiter.api.Test;

        class GradesTest {
            @Test
            void isNamed() {
                assertThat(new Grades().name()).isEqualTo("grades");
            }
        }
        """,
    )

    @Test
    fun `a method with more than two untested paths fails, however much else is covered`(@TempDir dir: File) {
        val result = complexUntested(SampleProject(dir))
            .buildAndFail("jacocoTestCoverageVerification", "-PunderTest.minLineCoverage=0")
        assertThat(result.output).contains("com.example.Grades.grade(int): complexity missed count is 3")
    }

    @Test
    fun `an organisation can change how many paths a method may leave untested`(@TempDir dir: File) {
        val result = complexUntested(SampleProject(dir)).build(
            "jacocoTestCoverageVerification", "-PunderTest.minLineCoverage=0", "-PunderTest.maxUntestedPaths=3",
        )
        assertThat(result.task(":jacocoTestCoverageVerification")?.outcome).isEqualTo(TaskOutcome.SUCCESS)
    }

    @Test
    fun `methods Lombok generates are not counted`(@TempDir dir: File) {
        val result = SampleProject(dir).main(
            "com/example/Point.java",
            """
            package com.example;

            import lombok.Value;

            @Value
            public class Point {
                int x;
                int y;
            }
            """,
        ).test(
            "com/example/PointTest.java",
            """
            package com.example;

            import static org.assertj.core.api.Assertions.assertThat;

            import org.junit.jupiter.api.Test;

            class PointTest {
                @Test
                void keepsX() {
                    assertThat(new Point(1, 2).getX()).isEqualTo(1);
                }
            }
            """,
        ).build("jacocoTestCoverageVerification", "-PunderTest.minLineCoverage=0")
        assertThat(result.task(":jacocoTestCoverageVerification")?.outcome).isEqualTo(TaskOutcome.SUCCESS)
    }
}
