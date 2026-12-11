import javax.swing.SwingUtilities;
import model.SimShopModel;
import presenter.SimShopPresenter;
import view.SimShopFrame;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            var model = new SimShopModel();
            var view = new SimShopFrame();
            var presenter = new SimShopPresenter(model, view);

            view.bind(presenter);
            presenter.refresh();
            view.setVisible(true);
        });
    }
}