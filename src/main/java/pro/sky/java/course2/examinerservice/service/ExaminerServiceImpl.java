package pro.sky.java.course2.examinerservice.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pro.sky.java.course2.examinerservice.domain.Question;

import java.util.*;

@Service
public class ExaminerServiceImpl implements ExaminerService {
    private final Random random;
    private final QuestionService questionService;

    public ExaminerServiceImpl(QuestionService questionService) {
        this.random = new Random();
        this.questionService = questionService;
    }

    @Override
    public Collection<Question> getQuestions(int amount) {
        Collection<Question> questions = questionService.getAll();
        if (amount <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Amount должен быть больше 0");
        }
        if (amount > questions.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Запрашиваемое количество превышает имеющиеся в списке вопросы.");
        }
        Set<Question> randomQuestions = new HashSet<>();
        List<Question> questionList = new ArrayList<>(questions);

        while (randomQuestions.size() < amount) {
            int randomIndex = random.nextInt(questionList.size());
            Question randomQuestion = questionList.get(randomIndex);
            randomQuestions.add(randomQuestion);
        }
        return randomQuestions;
    }
}
