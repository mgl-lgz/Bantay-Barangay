package cachemebaby.example.demo;

import cachemebaby.example.demo.account.StaffPortal;
import cachemebaby.example.demo.home.ResidentPortal;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.ModelAndView;

import java.time.DateTimeException;
import java.util.Map;

@ControllerAdvice(assignableTypes = {ResidentPortal.class, StaffPortal.class})
public class PortalErrors {
    @ExceptionHandler(
            value = {
                IllegalArgumentException.class,
                IllegalStateException.class,
                DateTimeException.class,
                ServletRequestBindingException.class,
                MethodArgumentTypeMismatchException.class,
                MaxUploadSizeExceededException.class
            },
            produces = "application/json")
    @ResponseBody
    public ResponseEntity<Map<String, String>> json(Exception error) {
        return ResponseEntity.badRequest().body(Map.of("message", message(error)));
    }

    @ExceptionHandler({
        IllegalArgumentException.class,
        IllegalStateException.class,
        DateTimeException.class,
        ServletRequestBindingException.class,
        MethodArgumentTypeMismatchException.class,
        MaxUploadSizeExceededException.class
    })
    public ModelAndView form(Exception error) {
        var result = new ModelAndView("form-error");
        result.setStatus(org.springframework.http.HttpStatus.BAD_REQUEST);
        result.addObject("problem", message(error));
        return result;
    }

    private String message(Exception error) {
        if (error instanceof MaxUploadSizeExceededException) return "Choose a file up to 25 MB.";
        if (error instanceof DateTimeException
                || error instanceof ServletRequestBindingException
                || error instanceof MethodArgumentTypeMismatchException)
            return "Check the date, session, and required fields.";
        String text = error.getMessage();
        if (text == null || text.startsWith("SQLite") || text.startsWith("No enum constant"))
            return "Refresh the form and check the selected values.";
        return text;
    }
}
