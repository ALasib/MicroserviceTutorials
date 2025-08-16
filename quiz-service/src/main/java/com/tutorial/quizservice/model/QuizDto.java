package com.tutorial.quizservice.model;

import lombok.Data;

@Data
public class QuizDto {
    private String title;
    private String categoryName;
    private Integer numQuestions;
}
