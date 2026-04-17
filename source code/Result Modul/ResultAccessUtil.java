/***************************************************************************************
 *  Class: ResultAccessUtil
 *  Project: On Line Voting System
 *  Purpose: Restricts access to election results to EXACTLY 10:00 PM (22:00)
 *           on election day.
 *
 *  Rules:
 *    - Before 10:00 PM  → "Results not yet declared"
 *    - 10:00 PM exactly → Access granted
 *    - After  10:00 PM  → "Result declaration time has passed"
 ****************************************************************************************/

import java.util.Calendar;
import javax.swing.JOptionPane;
import java.awt.Component;

public class ResultAccessUtil {

    /** The exact hour (24-hr) at which results are declared. */
    private static final int RESULT_HOUR = 20; // 8:00 PM

    /**
     * Returns true if the current local hour is 8:00 PM (20:00) or later.
     */
    public static boolean isResultTime() {
        Calendar now = Calendar.getInstance();
        int currentHour = now.get(Calendar.HOUR_OF_DAY); // 0-23
        return currentHour >= RESULT_HOUR;
    }

    /**
     * Checks the current time and shows an appropriate blocking dialog if it is
     * not exactly 10:00 PM.  Calls System.exit(0) after the dialog is dismissed.
     *
     * @param parent  Parent component for the dialog (may be null).
     */
    public static void checkAndBlock(Component parent) {
        Calendar now = Calendar.getInstance();
        int currentHour = now.get(Calendar.HOUR_OF_DAY);

        if (currentHour < RESULT_HOUR) {
            // Too early — results not yet declared
            JOptionPane.showMessageDialog(
                parent,
                "\uD83D\uDDF3\uFE0F  Election Results have NOT been declared yet.\n\n"
                + "Results will be officially declared at 8:00 PM\n"
                + "on Election Day.\n\n"
                + "Please come back after 8:00 PM.",
                "Results Not Yet Available",
                JOptionPane.WARNING_MESSAGE
            );
            System.exit(0);
        }
        // currentHour >= RESULT_HOUR → 8 PM or later, allow access
    }
}
