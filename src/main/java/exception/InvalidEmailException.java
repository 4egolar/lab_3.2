package exception;

import lombok.experimental.StandardException;

@StandardException
public class InvalidEmailException extends RuntimeException {
}

/*
public class InvalidEmailException extends RuntimeException {
    public InvalidEmailException(String message) {
        super(message);
    }
}
*/