package bootcamp.ch02;

public enum RequestStatus {

    APPLIED("申請中"),
    APPROVED("承認済み"),
    REJECTED("却下");

    private final String label;

    RequestStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
