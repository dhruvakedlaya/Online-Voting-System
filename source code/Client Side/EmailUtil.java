import javax.mail.*;
import javax.mail.internet.*;
import java.util.*;
import java.util.List;

/**
 * EmailUtil — Gmail SMTP email sender.
 *
 * SETUP (required before use):
 *  1. Enable 2-Step Verification on your Gmail account.
 *  2. Generate a Gmail App Password:
 *       Gmail → Account → Security → App Passwords → Generate
 *  3. Replace SENDER_EMAIL and SENDER_PASSWORD below with your values.
 *
 *  Required JAR: javax.mail.jar (or jakarta.mail.jar)
 *  Download from: https://mvnrepository.com/artifact/com.sun.mail/javax.mail
 */
public class EmailUtil {

    // ── CONFIGURE THESE TWO VALUES ────────────────────────────────────────────
    private static final String SENDER_EMAIL    = "your_email@gmail.com";   // <-- your Gmail address
    private static final String SENDER_PASSWORD = "xxxx xxxx xxxx xxxx";    // <-- 16-char App Password
    // ─────────────────────────────────────────────────────────────────────────

    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final int    SMTP_PORT = 587;

    /** Build a shared authenticated Gmail SMTP session. */
    private static Session buildSession() {
        Properties props = new Properties();
        props.put("mail.smtp.auth",            "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host",            SMTP_HOST);
        props.put("mail.smtp.port",            String.valueOf(SMTP_PORT));
        return Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(SENDER_EMAIL, SENDER_PASSWORD);
            }
        });
    }

    /**
     * Send a "Your vote is registered" confirmation email to the voter.
     *
     * @param toEmail       voter's registered email address
     * @param voterName     voter's full name
     * @param candidateName the candidate they voted for
     */
    public static void sendVoteConfirmation(String toEmail, String voterName, String candidateName) {
        try {
            Session session = buildSession();
            Message msg = new MimeMessage(session);
            msg.setFrom(new InternetAddress(SENDER_EMAIL));
            msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            msg.setSubject("Vote Registered Successfully - Online Voting System");

            String body =
                "Dear " + voterName + ",\n\n"
                + "Your vote has been successfully registered.\n\n"
                + "You voted for  :  " + candidateName + "\n\n"
                + "Thank you for participating in the democratic process.\n"
                + "This is your one-time vote confirmation. No further votes will be accepted.\n\n"
                + "Regards,\n"
                + "Online Voting System";

            msg.setText(body);
            Transport.send(msg);
            System.out.println("Vote confirmation email sent to: " + toEmail);

        } catch (MessagingException e) {
            System.out.println("Vote confirmation email failed: " + e.getMessage());
        }
    }

    /**
     * Send election winner announcement to all registered voters.
     *
     * @param emails      list of all voter email addresses
     * @param winnerName  name of the winning candidate/party
     * @param winnerVotes vote count of the winner
     * @param totalVotes  total votes cast across all candidates
     */
    public static void sendWinnerAnnouncement(List<String> emails,
                                               String winnerName,
                                               int winnerVotes,
                                               int totalVotes) {
        double percentage = totalVotes > 0 ? (winnerVotes * 100.0 / totalVotes) : 0;

        String body =
            "OFFICIAL ELECTION RESULT\n"
            + "=========================================\n\n"
            + "WINNER  :  " + winnerName + "\n"
            + "Votes Received  :  " + winnerVotes + "\n"
            + "Total Votes Cast  :  " + totalVotes + "\n"
            + String.format("Vote Share  :  %.1f%%\n\n", percentage)
            + "Result declared at 8:00 PM on Election Day.\n\n"
            + "Thank you for participating in this election.\n\n"
            + "Regards,\n"
            + "Online Voting System";

        try {
            Session session = buildSession();
            for (String toEmail : emails) {
                try {
                    Message msg = new MimeMessage(session);
                    msg.setFrom(new InternetAddress(SENDER_EMAIL));
                    msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
                    msg.setSubject("Election Result Declared - Online Voting System");
                    msg.setText(body);
                    Transport.send(msg);
                    System.out.println("Winner email sent to: " + toEmail);
                } catch (MessagingException e) {
                    System.out.println("Failed to send to " + toEmail + ": " + e.getMessage());
                }
            }
        } catch (Exception e) {
            System.out.println("Winner announcement send failed: " + e.getMessage());
        }
    }
}
