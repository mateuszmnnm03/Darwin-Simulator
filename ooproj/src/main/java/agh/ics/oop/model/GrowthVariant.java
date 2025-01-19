package agh.ics.oop.model;

public enum GrowthVariant {
    EQUATORIAL,
    RICH;

    public String toString() {
        switch (this) {
            case EQUATORIAL:
                return "equatorial";
            case RICH:
                return "rich";
        }
        return "";
    }
}
