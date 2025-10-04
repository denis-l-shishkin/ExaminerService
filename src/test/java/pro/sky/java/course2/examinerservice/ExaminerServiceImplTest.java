package pro.sky.java.course2.examinerservice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import pro.sky.java.course2.examinerservice.domain.Question;
import pro.sky.java.course2.examinerservice.service.ExaminerServiceImpl;
import pro.sky.java.course2.examinerservice.service.QuestionService;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ExaminerServiceImplTest {

    @Mock
    private QuestionService questionService;

    @InjectMocks
    private ExaminerServiceImpl examinerService;

    private Question question1;
    private Question question2;
    private Question question3;
    private Question question4;
    private Question question5;

    @BeforeEach
    void setUp() {
        question1 = new Question("Вопрос1", "Ответ1");
        question2 = new Question("Вопрос2", "Ответ2");
        question3 = new Question("Вопрос3", "Ответ3");
        question4 = new Question("Вопрос4", "Ответ4");
        question5 = new Question("Вопрос5", "Ответ5");
    }

    @Test
    void whenGetQuestions_thenReturnAmountOfQuestions() {
        int amount = 3;
        Set<Question> questions = Set.of(question1, question2, question3, question4, question5);

        when(questionService.getAll()).thenReturn(questions);

        Collection<Question> result = examinerService.getQuestions(amount);

        assertNotNull(result);
        assertEquals(amount, result.size());
        verify(questionService, times(1)).getAll();
    }

    @Test
    void whenGetQuestions_thenReturnUniqueQuestions() {
        int amount = 3;
        Set<Question> allQuestions = Set.of(question1, question2, question3, question4, question5);

        when(questionService.getAll()).thenReturn(allQuestions);

        Collection<Question> result = examinerService.getQuestions(amount);

        assertNotNull(result);
        assertEquals(amount, result.size());

        Set<Question> resultSet = new HashSet<>(result);
        assertEquals(amount, resultSet.size());
    }

    @Test
    void whenGetQuestionsAmountBiggerAvailableQuestions_thenThrowException() {
        int amount = 5;
        Set<Question> allQuestions = Set.of(question1, question2, question3); // только 3 вопроса

        when(questionService.getAll()).thenReturn(allQuestions);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> examinerService.getQuestions(amount));

        assertEquals(400, exception.getStatusCode().value());
        assertTrue(exception.getMessage().contains("Запрашиваемое количество превышает имеющиеся в списке вопросы"));
        verify(questionService, times(1)).getAll();
    }
    @ParameterizedTest
    @MethodSource("invalidAmounts")
    void whenGetQuestionsForInvalidAmounts_thenThrowException(int amount) {
        Set<Question> allQuestions = Set.of(question1, question2, question3);
        when(questionService.getAll()).thenReturn(allQuestions);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> examinerService.getQuestions(amount));

        assertEquals(400, exception.getStatusCode().value());
        assertTrue(exception.getMessage().contains("Amount должен быть больше 0"));
    }

    private static Stream<Arguments> invalidAmounts() {
        return Stream.of(
                Arguments.of(0),
                Arguments.of(-1)
        );
    }
}
