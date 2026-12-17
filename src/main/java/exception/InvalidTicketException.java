package exception;

import lombok.experimental.StandardException;

@StandardException
public class InvalidTicketException extends RuntimeException {
}

/*public class InvalidTicketException extends RuntimeException {
    public InvalidTicketException(String message) {
        super(message);
    }
}*/
