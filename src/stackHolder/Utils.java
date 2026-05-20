import javax.swing.*;

public class Utils {

    public static void showMessage(String message) {
        JOptionPane.showMessageDialog(null, message);
    }

    public static int showConfirm(String message) {
        return JOptionPane.showConfirmDialog(null, message, "Confirm", JOptionPane.YES_NO_OPTION);
    }
}
