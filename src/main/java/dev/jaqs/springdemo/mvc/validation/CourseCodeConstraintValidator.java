package dev.jaqs.springdemo.mvc.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class CourseCodeConstraintValidator implements ConstraintValidator<CourseCode, String> {

    private String coursePrefix;

    @Override
    public void initialize(CourseCode courseCode) {
        coursePrefix = courseCode.value();
        ConstraintValidator.super.initialize(courseCode);
    }

    @Override
    public boolean isValid(String courseCode, ConstraintValidatorContext constraintValidatorContext) {
        // Here it goes the validation code ... like check db for example
        if (courseCode == null) {
            return true; // nothing to validate, so I'll let you go on
        }
        return courseCode.startsWith(coursePrefix);
    }
}
