package pro.sky.java.course2.examinerservice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pro.sky.java.course2.examinerservice.domain.Question;
import pro.sky.java.course2.examinerservice.repository.JavaQuestionRepository;
import pro.sky.java.course2.examinerservice.repository.QuestionRepository;
import pro.sky.java.course2.examinerservice.service.JavaQuestionService;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class JavaQuestionServiceTest {

    @Mock
    private QuestionRepository questionRepository;

    @InjectMocks
    private JavaQuestionService javaQuestionService;

    private Question question1;
    private Question question2;
    private Question question3;
    private Question question4;

    @BeforeEach
    void setUp() {
        //javaQuestionService = new JavaQuestionService();

        question1 = new Question("QJava1", "AJava1");
        question2 = new Question("QJava2", "AJava2");
        question3 = new Question("QJava3", "AJava3");
        question4 = new Question("QJava21", "AJava2");
    }

    @Test
    void whenAddQuestionObject_thenCorrectAddQuestion() {
        when(questionRepository.add(question1)).thenReturn(question1);

        Question result = javaQuestionService.add(question1);

        assertEquals(question1, result);
        verify(questionRepository, times(1)).add(question1);
        //assertTrue(javaQuestionService.getAll().contains(question1));
    }

    @ParameterizedTest
    @MethodSource("sourceInvalidQuestionObjects")
    void whenAddQuestionObjectIsNullOrIsBlank_thenThrowException(Question question, Class<? extends Exception> exceptionClass) {
        assertThrows(exceptionClass, () -> javaQuestionService.add(question));

        verify(questionRepository, never()).add(any());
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
        when(questionRepository.add("QJava1", "AJava1")).thenReturn(question1);

        Question result = javaQuestionService.add("QJava1", "AJava1");

        assertNotNull(result);
        assertEquals("QJava1", result.getQuestion());
        assertEquals("AJava1", result.getAnswer());
        verify(questionRepository, times(1)).add("QJava1", "AJava1");
    }

    @ParameterizedTest
    @MethodSource("sourceInvalidStrings")
    void whenAddQuestionWithStringsIsNullOrIsBlank_thenThrowException(String question, String answer) {
        assertThrows(IllegalArgumentException.class, () -> javaQuestionService.add(question, answer));
        verify(questionRepository, never()).add(any());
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
        when(questionRepository.remove(question1)).thenReturn(question1);

        Question result = javaQuestionService.remove(question1);

        assertEquals(question1, result);
        verify(questionRepository, times(1)).remove(question1);
    }

    @Test
    void whenRemoveQuestionNotFound_thenReturnNull() {
        when(questionRepository.remove(question2)).thenReturn(null);

        Question result = javaQuestionService.remove(question2);

        assertNull(result);
        verify(questionRepository, times(1)).remove(question2);
    }

    @Test
    void whenRemoveQuestionIsNull_thenThrowException() {
        assertThrows(IllegalArgumentException.class, () -> javaQuestionService.remove(null));
        verify(questionRepository, never()).remove(any());
    }

    @Test
    void whenGetAll_thenReturnAllQuestions() {
        Set<Question> questions = Set.of(question1, question2, question3);
        when(questionRepository.getAll()).thenReturn(questions);

        Collection<Question> result = javaQuestionService.getAll();

        assertEquals(3, result.size());
        assertTrue(result.containsAll(List.of(question1, question2, question3)));
        verify(questionRepository, times(1)).getAll();
    }

    @Test
    void whenGetAllWithNoQuestions_thenReturnEmptyCollection() {
        when(questionRepository.getAll()).thenReturn(Set.of());

        Collection<Question> result = javaQuestionService.getAll();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(questionRepository, times(1)).getAll();
    }

    @Test
    void whenGetRandomQuestion_thenReturnRandomQuestion() {
        Set<Question> questions = Set.of(question1, question2, question3);
        when(questionRepository.getAll()).thenReturn(questions);

        Question result = javaQuestionService.getRandomQuestion();

        assertNotNull(result);
        assertTrue(List.of(question1, question2, question3).contains(result));
        verify(questionRepository, atLeastOnce()).getAll();
    }

    @Test
    void whenGetRandomQuestionNoQuestions_thenThrowException() {
        when(questionRepository.getAll()).thenReturn(Set.of());

        assertThrows(IllegalStateException.class, () -> javaQuestionService.getRandomQuestion());
        verify(questionRepository, times(1)).getAll();
    }

    @Test
    void whenFindFirst_thenReturnFirstMatchingQuestion() {
        Set<Question> questions = Set.of(question1, question2, question3);
        when(questionRepository.getAll()).thenReturn(questions);

        Question result = javaQuestionService.findFirst("QJava2");

        assertNotNull(result);
        assertEquals(question2, result);
        verify(questionRepository, times(1)).getAll();
    }

    @Test
    void whenFindFirstNoMatchFound_thenReturnNull() {
        Set<Question> questions = Set.of(question1, question2);
        when(questionRepository.getAll()).thenReturn(questions);

        Question result = javaQuestionService.findFirst("Java6");

        assertNull(result);
        verify(questionRepository, times(1)).getAll();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"", " ", "   "})
    void whenFindFirstIsNullOrIsBlank_thenThrowException(String pattern) {
        assertThrows(IllegalArgumentException.class, () -> javaQuestionService.findFirst(pattern));
        verify(questionRepository, never()).getAll();
    }

    @Test
    void whenFindAll_thenReturnAllMatchingQuestions() {
        Set<Question> questions = Set.of(question1, question2, question3, question4);
        when(questionRepository.getAll()).thenReturn(questions);

        Collection<Question> result = javaQuestionService.findAll("QJava2");

        assertEquals(2, result.size());
        assertTrue(result.containsAll(List.of(question2, question4)));
        verify(questionRepository, times(1)).getAll();
    }

    @Test
    void whenFindAllNoMatchesFound_thenReturnEmptyCollection() {
        Set<Question> questions = Set.of(question1, question2, question3, question4);
        when(questionRepository.getAll()).thenReturn(questions);

        Collection<Question> result = javaQuestionService.findAll("Java6");

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(questionRepository, times(1)).getAll();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"", " ", "   "})
    void whenFindAllIsNullOrIsBlank_thenThrowException(String pattern) {
        assertThrows(IllegalArgumentException.class, () -> javaQuestionService.findAll(pattern));
        verify(questionRepository, never()).getAll();
    }

}