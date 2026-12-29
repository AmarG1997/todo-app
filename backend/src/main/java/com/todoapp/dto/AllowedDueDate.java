package com.todoapp.dto;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.time.LocalDate;

/** Checks that a due date is from 2000 to 2100, because Java has no ready-made check for that. */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = AllowedDueDate.Validator.class)
public @interface AllowedDueDate {

    String message() default "Due date must be from 2000-01-01 to 2100-12-31.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    /** Compares the due date with the first and the last allowed day. */
    class Validator implements ConstraintValidator<AllowedDueDate, LocalDate> {

        private static final LocalDate FIRST_DAY = LocalDate.of(2000, 1, 1);
        private static final LocalDate LAST_DAY = LocalDate.of(2100, 12, 31);

        @Override
        public boolean isValid(LocalDate dueDate, ConstraintValidatorContext context) {
            // A missing date is the job of @NotNull, so that the user sees only one message.
            return dueDate == null || !(dueDate.isBefore(FIRST_DAY) || dueDate.isAfter(LAST_DAY));
        }
    }
}
