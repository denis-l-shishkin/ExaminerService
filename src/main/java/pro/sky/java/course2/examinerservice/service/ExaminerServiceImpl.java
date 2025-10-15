package pro.sky.java.course2.examinerservice.service;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pro.sky.java.course2.examinerservice.domain.Question;

import java.util.*;

@Service
public class ExaminerServiceImpl implements ExaminerService {
    private final Random random;
    private final QuestionService javaQuestionService;
    private final QuestionService mathQuestionService;

    public ExaminerServiceImpl(
            @Qualifier ("javaQuestionService") QuestionService javaQuestionService,
            @Qualifier ("mathQuestionService") QuestionService mathQuestionService) {
        this.random = new Random();
        this.javaQuestionService = javaQuestionService;
        this.mathQuestionService = mathQuestionService;
    }

    @Override
    public Collection<Question> getQuestions(int amount) {
        Collection<Question> javaQuestions = javaQuestionService.getAll();
        Collection<Question> mathQuestions = mathQuestionService.getAll();

        int javaTotal = javaQuestions.size();
        int mathTotal = mathQuestions.size();
        if (amount <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Amount должен быть больше 0");
        }
        if (amount > (javaTotal + mathTotal)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Запрашиваемое количество превышает общее количество вопросов.");
        }

        return getFinishedQuestions(amount, javaQuestions, mathQuestions);
    }

    private Collection<Question> getFinishedQuestions(int amount,
                                                         Collection<Question> javaQuestions,
                                                         Collection<Question> mathQuestions) {
        Set<Question> result = new HashSet<>();

        int javaCount = (amount % 2 == 0) ? amount / 2 : (amount / 2) + 1;
        int mathCount = amount - javaCount;

        if (javaCount == 0 && mathCount == 0) {
            return result;
        }

        List<Question> javaList = new ArrayList<>(javaQuestions);
        List<Question> mathList = new ArrayList<>(mathQuestions);

        while (result.size() < javaCount) {
            int randomIndex = random.nextInt(javaList.size());
            Question randomQuestion = javaList.get(randomIndex);
            result.add(randomQuestion);
        }
        while (result.size() < mathCount + javaCount) {
            int randomIndex = random.nextInt(mathQuestions.size());
            Question randomQuestion = mathList.get(randomIndex);
            result.add(randomQuestion);
        }

        return result;
    }
}
