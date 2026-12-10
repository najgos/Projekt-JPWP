package sztab;

public enum Difficulty {

    LATWY("Łatwy", 14.0, 7.0, 40.0, 3, true),
    SREDNI("Średni", 10.0, 5.0, 30.0, 2, true),
    TRUDNY("Trudny", 7.0, 3.0, 22.0, 2, false);

    private final String label;
    private final double spawnIntervalStart;
    private final double spawnIntervalEnd;
    private final double incidentTime;
    private final int teamsPerType;
    private final boolean showsRequiredTeam;

    Difficulty(String label, double spawnIntervalStart, double spawnIntervalEnd,
               double incidentTime, int teamsPerType, boolean showsRequiredTeam) {
        this.label = label;
        this.spawnIntervalStart = spawnIntervalStart;
        this.spawnIntervalEnd = spawnIntervalEnd;
        this.incidentTime = incidentTime;
        this.teamsPerType = teamsPerType;
        this.showsRequiredTeam = showsRequiredTeam;
    }

    public String getLabel() {
        return label;
    }

    public double getSpawnIntervalStart() {
        return spawnIntervalStart;
    }

    public double getSpawnIntervalEnd() {
        return spawnIntervalEnd;
    }

    public double getIncidentTime() {
        return incidentTime;
    }

    public int getTeamsPerType() {
        return teamsPerType;
    }

    public boolean showsRequiredTeam() {
        return showsRequiredTeam;
    }
}
