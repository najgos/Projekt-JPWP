package sztab;

public enum IncidentType {

    ZALANIE("Zalanie", TeamType.STRAZ),
    DRZEWO("Drzewo", TeamType.TECHNICZNA),
    EWAKUACJA("Ewakuacja", TeamType.EWAKUACYJNA);

    private final String label;
    private final TeamType requiredTeam;

    IncidentType(String label, TeamType requiredTeam) {
        this.label = label;
        this.requiredTeam = requiredTeam;
    }

    public String getLabel() {
        return label;
    }

    public TeamType getRequiredTeam() {
        return requiredTeam;
    }
}
