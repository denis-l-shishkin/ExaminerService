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
import pro.sky.java.course2.examinerservice.repository.QuestionRepository;
import pro.sky.java.course2.examinerservice.service.JavaQuestionService;
import pro.sky.java.course2.examinerservice.service.MathQuestionService;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MathQuestionServiceTest {

    @Mock
    private QuestionRepository questionRepository;

    @InjectMocks
    private MathQuestionService mathQuestionService;

    private Question question1;
    private Question question2;
    private Question question3;
    private Question question4;

    @BeforeEach
    void setUp() {

        question1 = new Question("QMath1", "AMath1");
        question2 = new Question("QMath2", "AMath2");
        question3 = new Question("QMath3", "AMath3");
        question4 = new Question("QMath21", "AMath2");
    }

    @Test
    void whenAddQuestionObject_thenCorrectAddQuestion() {
        when(questionRepository.add(question1)).thenReturn(question1);

        Question result = mathQuestionService.add(question1);

        assertEquals(question1, result);
        verify(questionRepository, times(1)).add(question1);
        //assertTrue(javaQuestionService.getAll().contains(question1));
    }

    @ParameterizedTest
    @MethodSource("sourceInvalidQuestionObjects")
    void whenAddQuestionObjectIsNullOrIsBlank_thenThrowException(Question question, Class<? extends Exception> exceptionClass) {
        assertThrows(exceptionClass, () -> mathQuestionService.add(question));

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
        when(questionRepository.add("QMath1", "AMath1")).thenReturn(question1);

        Question result = mathQuestionService.add("QMath1", "AMath1");

        assertNotNull(result);
        assertEquals("QMath1", result.getQuestion());
        assertEquals("AMath1", result.getAnswer());
        verify(questionRepository, times(1)).add("QMath1", "AMath1");
    }

    @ParameterizedTest
    @MethodSource("sourceInvalidStrings")
    void whenAddQuestionWithStringsIsNullOrIsBlank_thenThrowException(String question, String answer) {
        assertThrows(IllegalArgumentException.class, () -> mathQuestionService.add(question, answer));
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

        Question result = mathQuestionService.remove(question1);

        assertEquals(question1, result);
        verify(questionRepository, times(1)).remove(question1);
    }

    @Test
    void whenRemoveQuestionNotFound_thenReturnNull() {
        when(questionRepository.remove(question2)).thenReturn(null);

        Question result = mathQuestionService.remove(question2);

        assertNull(result);
        verify(questionRepository, times(1)).remove(question2);
    }

    @Test
    void whenRemoveQuestionIsNull_thenThrowException() {
        assertThrows(IllegalArgumentException.class, () -> mathQuestionService.remove(null));
        verify(questionRepository, never()).remove(any());
    }

    @Test
    void whenGetAll_thenReturnAllQuestions() {
        Set<Question> questions = Set.of(question1, question2, question3);
        when(questionRepository.getAll()).thenReturn(questions);

        Collection<Question> result = mathQuestionService.getAll();

        assertEquals(3, result.size());
        assertTrue(result.containsAll(List.of(question1, question2, question3)));
        verify(questionRepository, times(1)).getAll();
    }

    @Test
    void whenGetAllWithNoQuestions_thenReturnEmptyCollection() {
        when(questionRepository.getAll()).thenReturn(Set.of());

        Collection<Question> result = mathQuestionService.getAll();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(questionRepository, times(1)).getAll();
    }

    @Test
    void whenGetRandomQuestion_thenReturnRandomQuestion() {
        Set<Question> questions = Set.of(question1, question2, question3);
        when(questionRepository.getAll()).thenReturn(questions);

        Question result = mathQuestionService.getRandomQuestion();

        assertNotNull(result);
        assertTrue(List.of(question1, question2, question3).contains(result));
        verify(questionRepository, atLeastOnce()).getAll();
    }

    @Test
    void whenGetRandomQuestionNoQuestions_thenThrowException() {
        when(questionRepository.getAll()).thenReturn(Set.of());

        assertThrows(IllegalStateException.class, () -> mathQuestionService.getRandomQuestion());
        verify(questionRepository, times(1)).getAll();
    }

    @Test
    void whenFindFirst_thenReturnFirstMatchingQuestion() {
        Set<Question> questions = Set.of(question1, question2, question3);
        when(questionRepository.getAll()).thenReturn(questions);

        Question result = mathQuestionService.findFirst("QMath2");

        assertNotNull(result);
        assertEquals(question2, result);
        verify(questionRepository, times(1)).getAll();
    }

    @Test
    void whenFindFirstNoMatchFound_thenReturnNull() {
        Set<Question> questions = Set.of(question1, question2);
        when(questionRepository.getAll()).thenReturn(questions);

        Question result = mathQuestionService.findFirst("Math6");

        assertNull(result);
        verify(questionRepository, times(1)).getAll();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"", " ", "   "})
    void whenFindFirstIsNullOrIsBlank_thenThrowException(String pattern) {
        assertThrows(IllegalArgumentException.class, () -> mathQuestionService.findFirst(pattern));
        verify(questionRepository, never()).getAll();
    }

    @Test
    void whenFindAll_thenReturnAllMatchingQuestions() {
        Set<Question> questions = Set.of(question1, question2, question3, question4);
        when(questionRepository.getAll()).thenReturn(questions);

        Collection<Question> result = mathQuestionService.findAll("QMath2");

        assertEquals(2, result.size());
        assertTrue(result.containsAll(List.of(question2, question4)));
        verify(questionRepository, times(1)).getAll();
    }

    @Test
    void whenFindAllNoMatchesFound_thenReturnEmptyCollection() {
        Set<Question> questions = Set.of(question1, question2, question3, question4);
        when(questionRepository.getAll()).thenReturn(questions);

        Collection<Question> result = mathQuestionService.findAll("Math6");

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(questionRepository, times(1)).getAll();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"", " ", "   "})
    void whenFindAllIsNullOrIsBlank_thenThrowException(String pattern) {
        assertThrows(IllegalArgumentException.class, () -> mathQuestionService.findAll(pattern));
        verify(questionRepository, never()).getAll();
    }

}