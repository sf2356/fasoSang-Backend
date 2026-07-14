package felixDEV.fasoSang.model.enums;

public enum StatutCampagne {
    PLANIFIEE("planifiee"),
    EN_COURS("enCours"),
    TERMINEE("terminee"),
    ANNULEE("annulee"),;

    private final String label;

    StatutCampagne(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
