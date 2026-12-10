package sztab;

public enum TeamType {

    STRAZ("Straż pożarna", "STR"),
    TECHNICZNA("Pogotowie techniczne", "TECH"),
    EWAKUACYJNA("Zespół ewakuacyjny", "EWA");

    private final String label;
    private final String shortName;

    TeamType(String label, String shortName) {
        this.label = label;
        this.shortName = shortName;
    }

    public String getLabel() {
        return label;
    }

    public String getShortName() {
        return shortName;
    }
}
