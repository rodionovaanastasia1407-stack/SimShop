package view;
import model.*;
import presenter.SimShopListener;
import javax.swing.*;
import javax.swing.event.*;
import java.awt.*;
import java.util.List;
public class SimShopFrame extends JFrame implements SimShopView {
    private final JTextField[] fields=new JTextField[6];
    private final JComboBox<String> formTariff=tariffs(false), filterTariff=tariffs(true), statTariff=tariffs(false);
    private final JComboBox<String> period=new JComboBox<>(new String[]{"День","Неделя","Месяц","Год"});
    private final JTextField query=new JTextField(20);
    private final JButton add=new JButton("Оформить");
    private final JLabel error=new JLabel(" "), shown=new JLabel(), status=new JLabel(), unique=new JLabel(), count=new JLabel("0",SwingConstants.CENTER), money=new JLabel("0 ₽",SwingConstants.CENTER);
    private final JTextArea top=new JTextArea(3,18);
    private final SalesTableModel tableModel=new SalesTableModel();
    private static final Color BLUE=new Color(43,105,171);
    public SimShopFrame(){
        super("Салон связи — оформление SIM-карт");
        setDefaultCloseOperation(EXIT_ON_CLOSE); setMinimumSize(new Dimension(900,650)); setSize(1250,800); setLocationRelativeTo(null);
        JPanel root=new JPanel(new BorderLayout(8,8)); root.setBorder(BorderFactory.createEmptyBorder(12,12,12,12)); setContentPane(root);
        JPanel upper=new JPanel(new BorderLayout(8,8)); root.add(upper,BorderLayout.NORTH);
        JPanel form=panel("Новое оформление",new BorderLayout(8,8)); upper.add(form,BorderLayout.NORTH);
        JPanel inputs=new JPanel(new GridLayout(2,4,12,8)); form.add(inputs,BorderLayout.CENTER);
        String[] names={"ФИО клиента","Серия паспорта","Номер паспорта","Код подразделения","Номер телефона","Дата оформления"};
        for(int i=0;i<fields.length;i++){fields[i]=new JTextField(15); inputs.add(labeled(names[i],fields[i]));}
        fields[5].setText(SimShopModel.TODAY.format(Validators.DATE)); inputs.add(labeled("Тариф",formTariff)); inputs.add(labeled(" ",add));
        add.setBackground(BLUE); add.setForeground(Color.WHITE); add.setOpaque(true); error.setForeground(new Color(190,30,30)); form.add(error,BorderLayout.SOUTH);
        JPanel filters=panel("Фильтры",new GridLayout(1,3,12,0)); filters.add(labeled("Тариф",filterTariff)); filters.add(labeled("ФИО содержит",query)); filters.add(shown); upper.add(filters,BorderLayout.SOUTH);
        JPanel journal=panel("Журнал оформлений (только чтение)",new BorderLayout()); JTable table=new JTable(tableModel); table.setRowHeight(26); table.getTableHeader().setReorderingAllowed(false); table.getColumnModel().getColumn(0).setPreferredWidth(35); table.getColumnModel().getColumn(2).setPreferredWidth(190); journal.add(new JScrollPane(table)); root.add(journal,BorderLayout.CENTER);
        JPanel lower=new JPanel(new BorderLayout(8,8)); root.add(lower,BorderLayout.SOUTH);
        JPanel cards=new JPanel(new GridLayout(1,3,12,0)); lower.add(cards,BorderLayout.CENTER);
        period.setSelectedItem("Год"); statTariff.setSelectedItem("Безлим"); cards.add(metric("Оформлено за период","Период",period,count,"номеров за выбранный период")); cards.add(metric("Выручка по тарифу","Тариф",statTariff,money,"выручка по выбранному тарифу"));
        JPanel ranking=panel("Топ-3 тарифа",new BorderLayout()); top.setEditable(false); top.setFocusable(false); top.setOpaque(false); top.setFont(new Font(Font.SANS_SERIF,Font.PLAIN,16)); ranking.add(top); cards.add(ranking);
        JPanel footer=new JPanel(new BorderLayout()); footer.setBorder(BorderFactory.createEmptyBorder(12,8,12,8)); footer.add(status,BorderLayout.WEST); footer.add(unique,BorderLayout.EAST); lower.add(footer,BorderLayout.SOUTH);
    }
    private static JComboBox<String> tariffs(boolean all){ JComboBox<String> c=new JComboBox<>(); if(all)c.addItem("Все"); for(String t:SimShopModel.TARIFFS)c.addItem(t); return c; }
    private static JPanel panel(String title,LayoutManager layout){ JPanel p=new JPanel(layout); p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder(title),BorderFactory.createEmptyBorder(6,8,8,8))); return p; }
    private static JPanel labeled(String label,JComponent component){ JPanel p=new JPanel(new BorderLayout(0,3)); p.add(new JLabel(label),BorderLayout.NORTH); p.add(component,BorderLayout.CENTER); return p; }
    private static JPanel metric(String title,String label,JComboBox<String> combo,JLabel value,String hint){ JPanel p=panel(title,new BorderLayout(4,8)); p.add(labeled(label,combo),BorderLayout.NORTH); value.setFont(value.getFont().deriveFont(Font.BOLD,32f)); value.setForeground(BLUE); value.setPreferredSize(new Dimension(100,75)); p.add(value,BorderLayout.CENTER); p.add(new JLabel(hint,SwingConstants.CENTER),BorderLayout.SOUTH); return p; }
    private static void watch(JTextField f,Runnable action){ f.getDocument().addDocumentListener(new DocumentListener(){public void insertUpdate(DocumentEvent e){action.run();} public void removeUpdate(DocumentEvent e){action.run();} public void changedUpdate(DocumentEvent e){action.run();}}); }
    public void bind(SimShopListener l){ add.addActionListener(e->l.onAdd()); filterTariff.addActionListener(e->l.onFilterChanged()); watch(query,l::onFilterChanged); period.addActionListener(e->l.onPeriodChanged()); statTariff.addActionListener(e->l.onStatTariffChanged()); for(JTextField f:fields)watch(f,l::onFormChanged); formTariff.addActionListener(e->l.onFormChanged()); }
    public String[] formValues(){return java.util.Arrays.stream(fields).map(JTextField::getText).toArray(String[]::new);}
    public String formTariff(){return (String)formTariff.getSelectedItem();} public String filterTariff(){return (String)filterTariff.getSelectedItem();} public String filterName(){return query.getText();} public String statPeriod(){return (String)period.getSelectedItem();} public String statTariff(){return (String)statTariff.getSelectedItem();}
    public void showRowNumbers(List<Integer> n){tableModel.setNumbers(n);} public void showTable(List<SimSale> list){tableModel.setRows(list);}
    public void showStatus(int n,int total,int revenue,String average){shown.setText("Показано "+n+" из "+total+" записей");status.setText("Записей: "+n+"     Выручка: "+revenue+" ₽     Средний чек: "+average);}
    public void showPeriodCount(int n){count.setText(String.valueOf(n));} public void showTariffRevenue(int sum){money.setText(sum+" ₽");} public void showTop3(List<String> lines){top.setText(String.join("\n",lines));} public void showUnique(int n){unique.setText("Уникальных клиентов: "+n);} public void showError(String message){error.setText(message);} public void clearError(){error.setText(" ");}
}
