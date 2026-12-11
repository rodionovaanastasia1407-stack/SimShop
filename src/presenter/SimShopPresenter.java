package presenter;

import model.SimShopModel;
import view.SimShopView;

public class SimShopPresenter implements SimShopListener {
    private final SimShopModel model;
    private final SimShopView view;
    private final Command addCommand;

    public SimShopPresenter(SimShopModel model, SimShopView view) {
        this.model = model;
        this.view = view;
        this.addCommand = new AddSaleCommand(model, view);
        model.addChangeListener(this::refresh);
    }

    @Override
    public void onAdd() {
        addCommand.execute();
    }

    @Override
    public void onFilterChanged() { refresh(); }

    @Override
    public void onPeriodChanged() { refresh(); }

    @Override
    public void onStatTariffChanged() { refresh(); }

    @Override
    public void onFormChanged() { view.clearError(); }

    public void refresh() {
        var list = model.filtered(view.filterTariff(), view.filterName());
        view.showRowNumbers(list.stream().map(model::numberOf).toList());
        view.showTable(list);
        view.showStatus(list.size(), model.total(), model.revenue(list), model.average(list));
        view.showPeriodCount(model.countPeriod(list, view.statPeriod()));
        view.showTariffRevenue(model.revenueByTariff(list, view.statTariff()));
        view.showTop3(model.top3(list));
        view.showUnique(model.uniqueClients(list));
    }
}
