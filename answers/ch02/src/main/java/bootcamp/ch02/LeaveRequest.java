package bootcamp.ch02;

public class LeaveRequest implements Request {

    private final String applicantName;
    private final int days;

    public LeaveRequest(String applicantName, int days) {
        this.applicantName = applicantName;
        this.days = days;
    }

    @Override
    public String getApplicantName() {
        return applicantName;
    }

    public int getDays() {
        return days;
    }

    @Override
    public boolean requiresManagerApproval() {
        return days >= 3;
    }

    @Override
    public String summary() {
        return "休暇申請: " + days + "日（" + applicantName + "）";
    }
}
