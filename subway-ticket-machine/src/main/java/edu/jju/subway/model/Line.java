package edu.jju.subway.model;

public enum Line {
    LINE_1("1号线"),
    LINE_2("2号线");

    private final String displayName;

    Line(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
