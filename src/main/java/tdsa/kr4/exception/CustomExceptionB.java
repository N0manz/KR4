package tdsa.kr4.exception;

import org.springframework.http.HttpStatus;


public class CustomExceptionB extends RuntimeException {

    public static final HttpStatus STATUS = HttpStatus.NOT_FOUND;

    public CustomExceptionB(String message) {
        super(message);
    }
}
