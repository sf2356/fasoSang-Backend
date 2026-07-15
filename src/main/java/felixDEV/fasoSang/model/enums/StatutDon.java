package felixDEV.fasoSang.model.enums;

public enum StatutDon {
    REALISE("Réalisé"),
    ANNULE("Annulé"),
    REPORTE("Reporté"),
    EN_ATTENTE("En attente de validation");

    private final String label;

    StatutDon(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}


