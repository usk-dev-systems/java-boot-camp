package bootcamp.ch02;

public interface Request {

    String getApplicantName();

    boolean requiresManagerApproval();

    String summary();
}
