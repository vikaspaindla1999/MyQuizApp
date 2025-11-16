package com.example.QuizApp.service;

import com.example.QuizApp.model.Question;
import com.example.QuizApp.model.QuestionWrapper;
import com.example.QuizApp.model.Quiz;
import com.example.QuizApp.model.Response;
import com.example.QuizApp.repo.QuestionRepo;
import com.example.QuizApp.repo.QuizRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class QuizService {

    @Autowired
   private QuizRepo quizRepo;

    @Autowired
    private QuestionRepo questionRepo;


    public ResponseEntity<String> createQuiz(String category, Integer numQ, String title) {

        Quiz quiz = new Quiz();
        List<Question> questions=questionRepo.findRandomQuestionsByCategory(category,numQ);
        quiz.setTitle(title);
        quiz.setQuestions(questions);
        quizRepo.save(quiz);
        return new ResponseEntity<>("success", HttpStatus.CREATED);
    }

    public ResponseEntity<List<QuestionWrapper>> getQuiz(Integer id) {
           Quiz quiz= quizRepo.findById(id).orElse(new Quiz());
        List<QuestionWrapper> questionWrappers=new ArrayList<>();
           if(quiz!=null){
               List<Question> questions=quiz.getQuestions();
               for(Question question:questions){
                   QuestionWrapper questionWrapper=new QuestionWrapper(question.getId(),question.getQuestionTitle(),question.getOption1(),question.getOption2(),question.getOption3(),question.getOption4());
                   questionWrappers.add(questionWrapper);
               }
           }

        return new ResponseEntity<>(questionWrappers,HttpStatus.OK);
    }

    public ResponseEntity<Integer> getScore(Integer id, List<Response> response) {
         Quiz quiz=quizRepo.findById(id).orElse(new Quiz());
         Integer score=0;
         List<Question> questions=quiz.getQuestions();
         for(Response r:response){

             for(Question question:questions){
                 if(r.getId()==question.getId()){
                     if(r.getUserResponse().equalsIgnoreCase(question.getRightAnswer()))
                         score++;
                 }
             }
         }

         return new ResponseEntity<>(score,HttpStatus.OK);

    }
}
