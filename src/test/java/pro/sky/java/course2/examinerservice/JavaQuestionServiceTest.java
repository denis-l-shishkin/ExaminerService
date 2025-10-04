package pro.sky.java.course2.examinerservice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import pro.sky.java.course2.examinerservice.domain.Question;
import pro.sky.java.course2.examinerservice.service.JavaQuestionService;

import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class JavaQuestionServiceTest {

    private JavaQuestionService javaQuestionService;
    private Question question1;
    private Question question2;
    private Question question3;
    private Question question4;

    @BeforeEach
    void setUp() {
        javaQuestionService = new JavaQuestionService();

        question1 = new Question("Вопрос1", "Ответ1");
        question2 = new Question("Вопрос2", "Ответ2");
        question3 = new Question("Вопрос3", "Ответ3");
        question4 = new Question("Вопрос21", "Ответ2");
    }

    @Test
    void whenAddQuestionObject_thenCorrectAddQuestion() {
        Question result = javaQuestionService.add(question1);

        assertEquals(question1, result);
        assertTrue(javaQuestionService.getAll().contains(question1));
    }

    @ParameterizedTest
    @MethodSource("sourceInvalidQuestionObjects")
    void whenAddQuestionObjectIsNullOrIsBlank_thenThrowException(Question question, Class<? extends Exception> exceptionClass) {
        assertThrows(exceptionClass, () -> javaQuestionService.add(question));
    }

    private static Stream<Arguments> sourceInvalidQuestionObjects() {
        return Stream.of(
                Arguments.of(null, IllegalArgumentException.class),
                Arguments.of(new Question(null, "answer"), IllegalArgumentException.class),
                Arguments.of(new Question("", "answer"), IllegalArgumentException.class),
                Arguments.of(new Question("   ", "answer"), IllegalArgumentException.class),
                Arguments.of(new Question("question", null), IllegalArgumentException.class),
                Arguments.of(new Question("question", ""), IllegalArgumentException.class),
                Arguments.of(new Question("question", "   "), IllegalArgumentException.class)
        );
    }

    @Test
    void whenAddQuestionWithStrings_thenAddQuestion() {
        Question result = javaQuestionService.add("Вопрос1", "Ответ1");

        assertNotNull(result);
        assertEquals("Вопрос1", result.getQuestion());
        assertEquals("Ответ1", result.getAnswer());
        assertTrue(javaQuestionService.getAll().contains(result));
    }

    @ParameterizedTest
    @MethodSource("sourceInvalidStrings")
    void whenAddQuestionWithStringsIsNullOrIsBlank_thenThrowException(String question, String answer) {
        assertThrows(IllegalArgumentException.class, () -> javaQuestionService.add(question, answer));
    }

    private static Stream<Arguments> sourceInvalidStrings() {
        return Stream.of(
                Arguments.of(null, "answer"),
                Arguments.of("", "answer"),
                Arguments.of("   ", "answer"),
                Arguments.of("question", null),
                Arguments.of("question", ""),
                Arguments.of("question", "   ")
        );
    }

    @Test
    void whenRemoveQuestion_thenRemoveExistingQuestion() {
        javaQuestionService.add(question1);
        javaQuestionService.add(question2);
        javaQuestionService.add(question3);

        Question result = javaQuestionService.remove(question1);

        assertEquals(question1, result);
        assertFalse(javaQuestionService.getAll().contains(question1));
        assertTrue(javaQuestionService.getAll().contains(question2));
        assertTrue(javaQuestionService.getAll().contains(question3));
    }

    @Test
    void whenRemoveQuestionNotFound_thenReturnNull() {
        javaQuestionService.add(question1);

        Question result = javaQuestionService.remove(question2);

        assertNull(result);
        assertEquals(1, javaQuestionService.getAll().size());
    }

    @Test
    void whenRemoveQuestionIsNull_thenThrowException() {
        assertThrows(IllegalArgumentException.class, () -> javaQuestionService.remove(null));
    }

    @Test
    void whenGetAll_thenReturnAllQuestions() {
        javaQuestionService.add(question1);
        javaQuestionService.add(question2);
        javaQuestionService.add(question3);

        Collection<Question> result = javaQuestionService.getAll();

        assertEquals(3, result.size());
        assertTrue(result.containsAll(List.of(question1, question2, question3)));
    }

    @Test
    void whenGetAllWithNoQuestions_thenReturnEmptyCollection() {
        Collection<Question> result = javaQuestionService.getAll();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void whenGetRandomQuestion_thenReturnRandomQuestion() {
        javaQuestionService.add(question1);
        javaQuestionService.add(question2);
        javaQuestionService.add(question3);

        Question result = javaQuestionService.getRandomQuestion();

        assertNotNull(result);
        assertTrue(List.of(question1, question2, question3).contains(result));
    }

    @Test
    void whenGetRandomQuestionNoQuestions_thenThrowException() {
        assertThrows(IllegalStateException.class, () -> javaQuestionService.getRandomQuestion());
    }

    @Test
    void whenFindFirst_thenReturnFirstMatchingQuestion() {
        javaQuestionService.add(question1);
        javaQuestionService.add(question2);
        javaQuestionService.add(question3);

        Question result = javaQuestionService.findFirst("Вопрос2");

        assertNotNull(result);
        assertEquals(question2, result);
    }

    @Test
    void whenFindFirstNoMatchFound_thenReturnNull() {
        javaQuestionService.add(question1);
        javaQuestionService.add(question2);

        Question result = javaQuestionService.findFirst("Java");

        assertNull(result);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"", " ", "   "})
    void whenFindFirstIsNullOrIsBlank_thenThrowException(String pattern) {
        assertThrows(IllegalArgumentException.class, () -> javaQuestionService.findFirst(pattern));
    }

    @Test
    void whenFindAll_thenReturnAllMatchingQuestions() {
        javaQuestionService.add(question1);
        javaQuestionService.add(question2);
        javaQuestionService.add(question3);
        javaQuestionService.add(question4);

        Collection<Question> result = javaQuestionService.findAll("Вопрос2");

        assertEquals(2, result.size());
        assertTrue(result.containsAll(List.of(question2, question4)));
    }

    @Test
    void whenFindAllNoMatchesFound_thenReturnEmptyCollection() {
        javaQuestionService.add(question1);
        javaQuestionService.add(question2);
        javaQuestionService.add(question3);
        javaQuestionService.add(question4);

        Collection<Question> result = javaQuestionService.findAll("Java");

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"", " ", "   "})
    void whenFindAllIsNullOrIsBlank_thenThrowException(String pattern) {
        assertThrows(IllegalArgumentException.class, () -> javaQuestionService.findAll(pattern));
    }

}