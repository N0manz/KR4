package tdsa.kr4.exception;

import org.springframework.http.HttpStatus;


public class CustomExceptionA extends RuntimeException {

    public static final HttpStatus STATUS = HttpStatus.CONFLICT;

    public CustomExceptionA(String message) {
        super(message);
    }
}
