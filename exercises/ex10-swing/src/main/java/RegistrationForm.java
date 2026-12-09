import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Exercise (Chapter 4: GUIs with Swing) — matching a layout.
 *
 * Press ▶ on {@code main} to open the window. The nested panels in
 * {@link #buildForm()} stack two labelled text fields above a centred row
 * containing the "Submit" and "Cancel" buttons, as shown in the notes.
 *
 * There is no automated test for this exercise: you check it by running it and
 * comparing with the picture. See "4.5 Testing UI code" for why UI layout is
 * usually verified by eye rather than by a test.
 *
 * Relevant reading: 4.1 Creating and showing a window, 4.2 Java Swing visual
 * components.
 */
public class RegistrationForm {

  /**
   * Builds a form with two name fields and a row of buttons below them.
   *
   * @return the form's root panel
   */
  public static JPanel buildForm() {
    JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 1));
    buttons.add(new JButton("Submit"));
    buttons.add(new JButton("Cancel"));

    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    panel.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));
    panel.add(nameRow("First name:"));
    panel.add(nameRow("Last name:"));
    panel.add(buttons);
    return panel;
  }

  private static JPanel nameRow(String labelText) {
    JTextField field = new JTextField(12);
    JLabel label = new JLabel(labelText);
    label.setLabelFor(field);
    JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 1));
    row.add(label);
    row.add(field);
    return row;
  }

  /** Shows the form in a window so you can compare it with the target picture. */
  public static void main(String[] args) {
    SwingUtilities.invokeLater(
        () -> {
          JFrame frame = new JFrame("Registration");
          frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
          frame.setContentPane(buildForm());
          frame.pack();
          frame.setVisible(true);
        });
  }
}
