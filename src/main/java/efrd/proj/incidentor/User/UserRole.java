package efrd.proj.incidentor.User;


public enum UserRole{
    ADMIN,
    EXECUTOR,
    AUDITOR;

    public static UserRole of(String stringRole){
        return switch (stringRole) {
            case "admin" -> ADMIN;
            case "executor" -> EXECUTOR;
            case "auditor" -> AUDITOR;
            default -> null;
        };
    }
}
