package exception;

import lombok.experimental.StandardException;

@StandardException
public class TicketNotFoundException extends Exception {
}

/*public class TicketNotFoundException extends Exception{
    public TicketNotFoundException(String message) {
        super(message);
    }
}*/
