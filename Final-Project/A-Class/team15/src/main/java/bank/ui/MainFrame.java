package bank.ui;

import bank.domain.FinancialProduct;
import bank.service.TransferService;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public final class MainFrame extends JFrame {
    private static final String TITLE = "은행 이체 및 금융상품 계산";

    public static void open(TransferService transfers, List<FinancialProduct> products) {
        Ui.install();
        new MainFrame(transfers, products).setVisible(true);
    }

    private MainFrame(TransferService transfers, List<FinancialProduct> products) {
        super(TITLE);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        var layout = new CardLayout();
        var screens = new JPanel(layout);
        screens.add(new TransferPanel(transfers), "transfer");
        screens.add(new ProductPanel(products), "products");

        var transfer = navigationButton("계좌 이체", () -> layout.show(screens, "transfer"));
        var product = navigationButton("상품 계산", () -> layout.show(screens, "products"));
        var group = new ButtonGroup();
        group.add(transfer);
        group.add(product);
        transfer.setSelected(true);

        var sidebar = new JPanel(new BorderLayout());
        sidebar.add(Ui.section("업무 메뉴", Ui.inset(Ui.stack(transfer, product))), BorderLayout.NORTH);
        sidebar.setPreferredSize(new Dimension(146, 0));

        var workspace = new JPanel(new BorderLayout(12, 0));
        workspace.setBorder(Ui.padding(12, 12, 12, 12));
        workspace.add(sidebar, BorderLayout.WEST);
        workspace.add(screens, BorderLayout.CENTER);
        add(header(), BorderLayout.NORTH);
        add(workspace, BorderLayout.CENTER);

        Rectangle workArea = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setMinimumSize(new Dimension(Math.min(825, workArea.width), Math.min(390, workArea.height)));
        setSize(Math.min(925, workArea.width), Math.min(435, workArea.height));
        setLocationRelativeTo(null);
    }

    private static JToggleButton navigationButton(String title, Runnable action) {
        var button = new JToggleButton(title);
        button.setMargin(new Insets(8, 11, 8, 11));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setForeground(Ui.NAVY);
        button.addActionListener(event -> action.run());
        return button;
    }

    private static JPanel header() {
        var panel = new JPanel(new BorderLayout());
        panel.setBackground(Ui.NAVY);
        panel.setBorder(Ui.padding(13, 16, 13, 16));
        JLabel title = Ui.heading(TITLE, 21);
        title.setIcon(new Ui.BankMark(Color.WHITE, 25));
        title.setIconTextGap(12);
        title.setForeground(Color.WHITE);
        panel.add(title);
        return panel;
    }
}
