package hei.school.error;

public class DomainException extends RuntimeException {

    public enum Reason {
        INVALID,
        NOT_FOUND,
        CONFLICT,
        UNPROCESSABLE
    }

    private final Reason reason;

    private DomainException(Reason reason, String message) {
        super(message);
        this.reason = reason;
    }

    public Reason getReason() {
        return reason;
    }

    public static DomainException badRequest(String message) {
        return new DomainException(Reason.INVALID, message);
    }

    public static DomainException notFound(String message) {
        return new DomainException(Reason.NOT_FOUND, message);
    }

    public static DomainException conflict(String message) {
        return new DomainException(Reason.CONFLICT, message);
    }

    public static DomainException unprocessableEntity(String message) {
        return new DomainException(Reason.UNPROCESSABLE, message);
    }
}
