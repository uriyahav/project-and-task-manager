package com.example.taskmanager.exception;

import com.example.taskmanager.entity.TaskStatus;
import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;

import static org.assertj.core.api.Assertions.assertThat;
@AutoConfigureMockMvc(addFilters = false)

class ApiExceptionHandlerTest {
    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    @Test
    void handleUnreadable_withInvalidEnum_shouldListAllowedValues() throws Exception {
        JsonParser parser = new JsonFactory().createParser("\"INVALID\"");
        InvalidFormatException cause = InvalidFormatException.from(parser, "Invalid enum", "INVALID", TaskStatus.class);
        HttpMessageNotReadableException ex = new HttpMessageNotReadableException("bad body", cause);
        ResponseEntity<?> response = handler.handleUnreadable(ex);
        assertThat(response.getStatusCode().value()).isEqualTo(400);
        assertThat(response.getBody()).asInstanceOf(org.assertj.core.api.InstanceOfAssertFactories.MAP)
                .containsEntry("allowedValues", "TODO, IN_PROGRESS, DONE");
    }

    @Test
    void handleUnreadable_withoutSpecificCause_shouldFallbackMessage(){
        HttpMessageNotReadableException ex = new HttpMessageNotReadableException("bad");
        ResponseEntity<?> response = handler.handleUnreadable(ex);
        assertThat(response.getStatusCode().value()).isEqualTo(400);
        assertThat(response.getBody()).asInstanceOf(org.assertj.core.api.InstanceOfAssertFactories.MAP)
                .containsEntry("message", "Malformed request body");
    }
}

