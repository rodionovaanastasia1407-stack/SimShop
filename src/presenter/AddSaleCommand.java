package presenter;

import model.SaleFormData;
import model.SimShopModel;
import view.SimShopView;

public final class AddSaleCommand implements Command {
    private final SimShopModel model;
    private final SimShopView view;

    public AddSaleCommand(SimShopModel model, SimShopView view) {
        this.model = model;
        this.view = view;
    }

    @Override
    public void execute() {
        String[] fields = view.formValues();
        var form = new SaleFormData(fields[0], fields[1], fields[2], fields[3],
                fields[4], fields[5], view.formTariff());
        String error = model.tryAdd(form.fullName(), form.series(), form.number(),
                form.code(), form.phone(), form.dateText(), form.tariff());
        if (error == null) {
            view.clearError();
        } else {
            view.showError(error);
        }
    }
}
