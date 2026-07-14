package felixDEV.fasoSang.model.enums;

public enum NiveauUrgence {
    NORMAL("normal"),
    ELEVE("eleve"),
    CRITIQUE("critique"),;

    private final String label;
    NiveauUrgence(String label){
        this.label = label;
    }
    public String getLabel() {
        return label;
    }
}


