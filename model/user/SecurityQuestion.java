package Ap.Sut.model.user;

import java.util.Arrays;
import java.util.List;

public enum SecurityQuestion {
    Q1("What is your first teacher's first name?"),
    Q2("What is the name of your first pet?"),
    Q3("What is your city of birth?"),
    Q4("What is the name of your best childhood friend?"),
    Q5("What is the model of your first car?"),
    Q6("What is your favorite movie?"),
    Q7("What is your favorite color?");

    private final String questionText;

    SecurityQuestion(String questionText) {
        this.questionText = questionText;
    }

    public String getQuestionText() {
        return questionText;
    }

    public static List<SecurityQuestion> getAllQuestions() {
        return Arrays.asList(SecurityQuestion.values());
    }

    public static SecurityQuestion fromNumber(int number) {
        SecurityQuestion[] values = SecurityQuestion.values();
        if (number >= 1 && number <= values.length) {
            return values[number - 1];
        }
        return null;
    }

    @Override
    public String toString() {
        return (this.ordinal() + 1) + ". " + questionText;
    }
}
