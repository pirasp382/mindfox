package lu.mindfox.services.validation;

import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import lu.mindfox.dto.Message;
import lu.mindfox.enums.Severity;

@Provider
public class ValidationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {

        @Override
        public Response toResponse(ConstraintViolationException exception) {
                final var errorlist = exception.getConstraintViolations().stream()
                                .map(item -> Message.builder()
                                                .content(item.getMessage())
                                                .severity(Severity.ERROR)
                                                .build())
                                .toList();
                return Response.status(Status.BAD_REQUEST)
                                .entity(errorlist)
                                .build();
        }

}
