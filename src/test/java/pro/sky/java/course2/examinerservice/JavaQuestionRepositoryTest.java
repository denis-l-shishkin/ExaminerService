package pro.sky.java.course2.examinerservice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pro.sky.java.course2.examinerservice.domain.Question;
import pro.sky.java.course2.examinerservice.repository.JavaQuestionRepository;

import java.util.Collection;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class JavaQuestionRepositoryTest {

    private JavaQuestionRepository repository;
    private Question testQuestion1;
    private Question testQuestion2;

    @BeforeEach
    void setUp() {
        repository = new JavaQuestionRepository();
        testQuestion1 = new Question("Вопрос1", "Ответ1");
        testQuestion2 = new Question("Вопрос2", "Ответ2");
    }

    @Test
    void whenAddQuestionObject_thenShouldAddQuestionToRepository() {
        Question result = repository.add(testQuestion1);

        assertEquals(testQuestion1, result);
        assertTrue(repository.getAll().contains(testQuestion1));
        //verify(repository, times(1)).add(testQuestion1);
    }

    @Test
    void whenAddDuplicateQuestionObject_thenShouldNotAddQuestionToRepository() {
        repository.add(testQuestion1);

        Question result = repository.add(testQuestion1);

        assertEquals(testQuestion1, result);
        assertEquals(1, repository.getAll().size());
        //verify(repository, never()).add(any());
    }

    @Test
    void whenAddQuestionWithString_thenShouldAddQuestion() {
        Question result = repository.add("Вопрос1", "Ответ1");

        assertNotNull(result);
        assertEquals(testQuestion1, result);
        assertTrue(repository.getAll().contains(result));
    }

    @Test
    void whenRemoveExistingQuestion_thenShouldRemoveQuestion() {
        repository.add(testQuestion1);
        repository.add(testQuestion2);

        Question result = repository.remove(testQuestion1);

        assertEquals(testQuestion1, result);
        assertFalse(repository.getAll().contains(testQuestion1));
        assertTrue(repository.getAll().contains(testQuestion2));
        assertEquals(1, repository.getAll().size());
    }

    @Test
    void whenRemoveNonExistingQuestion_thenShouldReturnNull() {
        repository.add(testQuestion1);
        Question nonExistingQuestion = new Question("Вопрос23", "Ответ23");

        Question result = repository.remove(nonExistingQuestion);

        assertNull(result);
        assertEquals(1, repository.getAll().size());
        assertTrue(repository.getAll().contains(testQuestion1));
    }

    @Test
    void whenGetAllWithRepositoryIsEmpty_thenShouldReturnEmptyCollection() {
        Collection<Question> result = repository.getAll();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void whenGetAll_thenShouldReturnAllQuestions() {
        repository.add(testQuestion1);
        repository.add(testQuestion2);

        Collection<Question> result = repository.getAll();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains(testQuestion1));
        assertTrue(result.contains(testQuestion2));
    }
}
