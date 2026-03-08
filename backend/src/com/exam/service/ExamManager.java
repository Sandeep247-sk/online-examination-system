package com.exam.service;

import com.exam.model.Question;
import com.exam.model.Result;
import com.exam.model.Student;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class ExamManager {
    private List<Student> students = new ArrayList<>();
    private List<Question> questions = new ArrayList<>();
    private List<Result> results = new ArrayList<>();

    public ExamManager() {
        loadMockQuestions();
    }

    private void loadMockQuestions() {
        questions.add(new Question(1, "What is the size of int variable in Java?", 
            Arrays.asList("8 bit", "16 bit", "32 bit", "64 bit"), 2));
            
        questions.add(new Question(2, "What is the default value of local variables in Java?", 
            Arrays.asList("null", "0", "Depends on data type", "Not assigned"), 3));
            
        questions.add(new Question(3, "Which of the following is not an OOP concept in Java?", 
            Arrays.asList("Polymorphism", "Inheritance", "Compilation", "Encapsulation"), 2));
            
        questions.add(new Question(4, "Which keyword is used to prevent method overriding?", 
            Arrays.asList("static", "final", "abstract", "volatile"), 1));
            
        questions.add(new Question(5, "What is the parent class of all classes in Java?", 
            Arrays.asList("Object", "Main", "System", "String"), 0));
    }

    public Student registerStudent(String id, String name) {
        Optional<Student> existing = students.stream().filter(s -> s.getId().equals(id)).findFirst();
        if (existing.isPresent()) {
            return existing.get(); // Return existing student
        }
        Student s = new Student(id, name);
        students.add(s);
        return s;
    }

    public List<Question> getAllQuestions() {
        return questions;
    }

    public Result submitExam(String studentId, List<Integer> studentAnswers) {
        int score = 0;
        for (int i = 0; i < questions.size() && i < studentAnswers.size(); i++) {
            if (questions.get(i).getCorrectOptionIndex() == studentAnswers.get(i)) {
                score++;
            }
        }
        
        Result result = new Result(studentId, score, questions.size());
        results.add(result);
        return result;
    }

    public Optional<Student> getStudent(String studentId) {
        return students.stream().filter(s -> s.getId().equals(studentId)).findFirst();
    }

    public Optional<Result> getResult(String studentId) {
        // Return latest result for that student
        return results.stream().filter(r -> r.getStudentId().equals(studentId))
                .reduce((first, second) -> second);
    }
}
