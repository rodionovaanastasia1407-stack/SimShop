package view;
import javax.swing.table.AbstractTableModel;
import java.util.List;
import model.*;
public class SalesTableModel extends AbstractTableModel {
    private final String[] columns={"№","Дата","ФИО","Телефон","Тариф","Цена ₽","Паспорт"};
    private List<SimSale> rows=List.of();
    private List<Integer> numbers=List.of();
    public void setNumbers(List<Integer> n) { numbers=List.copyOf(n); }
    public void setRows(List<SimSale> list) { rows=List.copyOf(list); fireTableDataChanged(); }
    @Override
    public int getRowCount(){return rows.size();}
    @Override
    public int getColumnCount(){return columns.length;}
    @Override
    public String getColumnName(int c){return columns[c];}
    @Override
    public boolean isCellEditable(int r,int c){return false;}
    @Override
    public Class<?> getColumnClass(int column) {
        return column == 0 || column == 5 ? Integer.class : String.class;
    }
    @Override
    public Object getValueAt(int r,int c){
        SimSale s=rows.get(r);
        return switch(c){case 0 -> numbers.size()==rows.size()?numbers.get(r):r+1; case 1 -> s.date().format(Validators.DATE); case 2 -> s.fullName(); case 3 -> s.phone(); case 4 -> s.tariff(); case 5 -> s.price(); case 6 -> s.passportSeries()+" "+s.passportNumber(); default -> "";};
    }
}
