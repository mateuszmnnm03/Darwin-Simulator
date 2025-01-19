package agh.ics.oop.model;

public enum MutationOption {
    FULLY_RANDOM,
    GENES_SWITCH,
    PREDESTINED;

    public String toString() {
        switch (this) {
            case FULLY_RANDOM:
                return "random";
            case GENES_SWITCH:
                return "switch";
            case PREDESTINED:
                return "predestined";
        }
        return "";
    }
}
