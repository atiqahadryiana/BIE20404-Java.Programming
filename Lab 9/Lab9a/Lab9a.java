import java.awt.*;
import javax.swing.*;

// Lab9a - Display an image with text using Image, Canvas and Toolkit classes
public class Lab9a extends Frame {

    private Image image;

    public Lab9a() {
        super("Lab9a");

        // Load the image using the Toolkit class
        Toolkit toolkit = Toolkit.getDefaultToolkit();
        image = toolkit.getImage("logo.png");

        // Make sure the image is fully loaded before drawing
        MediaTracker tracker = new MediaTracker(this);
        tracker.addImage(image, 0);
        try {
            tracker.waitForID(0);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Add the custom Canvas that draws the image and text
        add(new ImageCanvas(image));

        setSize(220, 280);
        setVisible(true);

        // Close the window when the X button is clicked
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent e) {
                System.exit(0);
            }
        });
    }

    // Canvas subclass that paints the image and the "BIE20404" text
    class ImageCanvas extends Canvas {
        private Image img;

        public ImageCanvas(Image img) {
            this.img = img;
        }

        public void paint(Graphics g) {
            // Draw the text "BIE20404" near the top of the frame
            g.setFont(new Font("SansSerif", Font.PLAIN, 14));
            g.drawString("BIE20404", 70, 30);

            // Draw the image below the text
            g.drawImage(img, 50, 50, this);
        }
    }

    public static void main(String[] args) {
        new Lab9a();
    }
}
