package bootcamp.ch01;

import static org.junit.jupiter.api.Assertions.assertEquals;

import bootcamp.check.Checker;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ch01-01 Hello World")
class Ch0101HelloTest {

    @Test
    @DisplayName("Hello, World! と表示される")
    void printsHello() {
        String output = Checker.runMain("bootcamp.ch01.Hello");
        assertEquals("Hello, World!", output, "表示が課題文の「完了条件」と違います");
    }
}
