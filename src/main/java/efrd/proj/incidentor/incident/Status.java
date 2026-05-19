package efrd.proj.incidentor.incident;

public enum Status{
    NEW,
    IN_PROGRESS,
    REJECTED,
    RESOLVED;

    public static Status of(String stringRole){
        return switch (stringRole) {
            case "NEW" -> NEW;
            case "IN PROGRESS" -> IN_PROGRESS;
            case "RESOLVED" -> RESOLVED;
            case "REJECTED" -> REJECTED;
            default -> null;
        };
    }
}