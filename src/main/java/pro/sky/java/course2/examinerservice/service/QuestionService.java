package pro.sky.java.course2.examinerservice.service;

import org.springframework.stereotype.Component;
import pro.sky.java.course2.examinerservice.domain.Question;

import java.util.Collection;

public interface QuestionService {
    Question add(String question, String answer);
    Question add(Question question);
    Question remove(Question question);
    Question findFirst(String pattern);
    Collection<Question> findAll(String pattern);
    Collection<Question> getAll();
    Question getRandomQuestion();
}
