package io.github.fiftieshousewife.javaconventions.pmd

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class CommentWordsTest {

    @Test
    fun `a comment's words leave out filler, and lose plural and verb endings`() {
        assertThat(CommentWords.ofComment("Returns the {@code JNDI} hooks, counting <b>each</b> of them"))
            .containsExactlyInAnyOrder("jndi", "hook", "count", "each", "them")
    }

    @Test
    fun `code's words are the camel-case parts of its names, and its operators', not its strings'`() {
        assertThat(CommentWords.ofCode("""totalCount++; log("a message");"""))
            .containsExactlyInAnyOrder("total", "count", "increment", "log")
    }

    @Test
    fun `a comment says no more than the code when the code has every one of its words`() {
        assertThat(
            listOf("the port", "how often to try again", "its ports").map {
                CommentWords.saysNoMore(CommentWords.ofComment(it), CommentWords.ofNames("port", "int"))
            },
        ).containsExactly(true, false, true)
    }
}
