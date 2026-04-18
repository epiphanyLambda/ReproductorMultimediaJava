import javax.swing.UIManager;
import com.formdev.flatlaf.FlatDarkLaf;

import controller.MainController;
import model.MediaModel;
import view.MainView;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
        } catch (Exception e) {
            e.printStackTrace();
        }

        MainView view = new MainView();
        MediaModel model = new MediaModel();
        new MainController(view, model);

        view.setVisible(true);
    }
}