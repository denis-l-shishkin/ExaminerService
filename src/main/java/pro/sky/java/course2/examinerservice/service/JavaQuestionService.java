package pro.sky.java.course2.examinerservice.service;

import org.springframework.stereotype.Service;
import pro.sky.java.course2.examinerservice.domain.Question;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class JavaQuestionService implements QuestionService {
    private final Set<Question> questions = new HashSet<>();
    private Random random = new Random();

    @Override
    public Question add(Question question) {
        validateQuestion(question);
        questions.add(question);
        return question;
    }

    @Override
    public Question add(String question, String answer) {
        validateStrings(question, answer);
        Question q = new Question(question, answer);
        questions.add(q);
        return q;
    }

    @Override
    public Question remove(Question question) {
        validateQuestion(question);
        if (questions.remove(question)) {
            return question;
        }
        return null;
    }

    @Override
    public Collection<Question> getAll() {
        return questions;
    }

    @Override
    public Question getRandomQuestion() {
        if (questions.isEmpty()) {
            throw new IllegalStateException("Список вопросов пуст!");
        }

        int randomIndex = random.nextInt(questions.size());
        int currentIndex = 0;

        for (Question question : questions) {
            if (randomIndex == currentIndex) {
                return question;
            }
            currentIndex++;
        }
        return null;
    }

    private void validateQuestion(Question question) {
        if (question == null) {
            throw new IllegalArgumentException("Вопрос не может быть null");
        }
        validateStrings(question.getQuestion(), question.getAnswer());
    }

    private void validateStrings(String question, String answer) {
        if (question == null || answer == null) {
            throw new IllegalArgumentException("Поле вопрос и ответ не могут быть null");
        }
        if (question.isBlank() || answer.isBlank()) {
            throw new IllegalArgumentException("Поле вопрос и ответ не могут быть пустыми или содержать только пробелы");
        }
    }

    /*В задании указано реализовать поиск, но в задании к интерфейсу
    QuestionService нет соответствующих методов.
    Реализовал непосредственно в данном классе.
    При выполнении раздела повышенной сложности,
    для реализации их в MathQuestionService,
    вынесу их в интерфейс и переопределю в классах реализующих интерфейс.
     */

    public Question findFirst(String pattern) {
        if (pattern == null || pattern.trim().isEmpty()) {
            throw new IllegalArgumentException("Некорректный запрос");
        }
        for (Question question : questions) {
            if (question.getQuestion().contains(pattern)) {
                return question;
            }
        }
        return null;
    }

    public Collection<Question> findAll(String pattern) {
        if (pattern == null || pattern.trim().isEmpty()) {
            throw new IllegalArgumentException("Некорректный запрос");
        }
        return questions.stream()
                .filter(question -> question.getQuestion().contains(pattern))
                .collect(Collectors.toList());
    }


}
