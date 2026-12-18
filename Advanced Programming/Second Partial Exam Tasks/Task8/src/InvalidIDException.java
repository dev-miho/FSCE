public class InvalidIDException extends Exception {
    public InvalidIDException(String id) {
        super(String.format("ID %s is not valid", id));
    }
}

