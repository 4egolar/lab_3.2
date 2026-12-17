package exception;

import lombok.experimental.StandardException;

@StandardException
public class DuplicateTicketException extends Exception {
}

/*
public class DuplicateTicketException extends Exception {
    public DuplicateTicketException(String message) {
        super(message);
    }
}*/
