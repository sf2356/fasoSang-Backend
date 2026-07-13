package felixDEV.fasoSang.model.enums;

public enum GroupeSanguin {
    A_PLUS("A+"),
    A_MOINS("A-"),
    B_PLUS("B+"),
    B_MOINS("B-"),
    AB_PLUS("AB+"),
    AB_MOINS("AB-"),
    O_PLUS("O+"),
    O_MOINS("O-");

    private final String code;

    GroupeSanguin(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
