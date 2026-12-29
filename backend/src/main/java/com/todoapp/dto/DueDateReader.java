package com.todoapp.dto;

import java.time.LocalDate;
import tools.jackson.databind.util.StdConverter;

/** Reads a due date only when it is written as YYYY-MM-DD. The JSON library accepts more forms. */
class DueDateReader extends StdConverter<String, LocalDate> {

    @Override
    public LocalDate convert(String text) {
        return LocalDate.parse(text);
    }
}
