package bootcamp.ch02;

public class ExpenseRequest implements Request {

    private final String applicantName;
    private final String purpose;
    private final int amount;

    public ExpenseRequest(String applicantName, String purpose, int amount) {
        this.applicantName = applicantName;
        this.purpose = purpose;
        this.amount = amount;
    }

    @Override
    public String getApplicantName() {
        return applicantName;
    }

    public int getAmount() {
        return amount;
    }

    @Override
    public boolean requiresManagerApproval() {
        return amount >= 30000;
    }

    @Override
    public String summary() {
        return "経費申請: " + purpose + " " + amount + "円（" + applicantName + "）";
    }
}
