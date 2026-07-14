package felixDEV.fasoSang.model.enums;

public enum TypeNotification {
    URGENT("Urgent"),
    RAPPEL("Rappel"),
    INFO("Information");

    private final String label;

    TypeNotification(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
