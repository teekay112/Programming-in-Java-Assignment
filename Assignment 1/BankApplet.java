import java.applet.Applet;
import java.awt.Graphics;

public class BankApplet extends Applet {
    private String customerName;
    private String branchName;

    public void init() {
        customerName = getParameter("customer");
        branchName = getParameter("branch");
        if (customerName == null) {
            customerName = "Unknown Customer";
        }
        if (branchName == null) {
            branchName = "Unspecified Branch";
        }
    }

    public void start() {
        // Called after init(), or when the applet resumes.
    }

    public void stop() {
        // Called when the applet is suspended or hidden.
    }

    public void destroy() {
        // Called immediately before the applet is removed.
    }

    public void paint(Graphics g) {
        g.drawString("Customer: " + customerName, 20, 30);
        g.drawString("Branch: " + branchName, 20, 50);
    }
}