package Ap.Sut.model.user;

public class PasswordResetRequest {

    private String username;
    private String email;
    private String answer;
    private String newPassword;

    public PasswordResetRequest(String username, String email) {
        this.username = username;
        this.email = email;
    }

    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getAnswer() { return answer; }
    public String getNewPassword() { return newPassword; }

    public void setAnswer(String answer) { this.answer = answer; }
    public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
}
