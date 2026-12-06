package com.mycompany.libyanheritageproject;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.ComponentOrientation;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Main Swing Graphical User Interface (GUI) for the Libyan Heritage Sites Management System.
 * Provides interactive forms for booking tickets, gate QR verification, maintenance reporting,
 * and registering archaeological sites backed by SQL Server.
 *
 * @author Student 03463
 */
public class MainFrame extends JFrame {

    private final HeritageDAO dao;
    private final GateStaff gateStaff;
    private final SiteInspector defaultInspector;

    private JLabel dbStatusLabel;

    // Booking tab components
    private JComboBox<HeritageSite> bookingSiteCombo;
    private JTextField visitorNameField;
    private JComboBox<String> visitorCategoryCombo;
    private JTextField identityField;
    private JLabel feePreviewLabel;
    private DefaultTableModel ticketsTableModel;

    // Gate verification tab components
    private JTextField scanTicketField;
    private JTextArea gateResultArea;

    // Maintenance tab components
    private JComboBox<HeritageSite> reportSiteCombo;
    private JTextField inspectorNameField;
    private JComboBox<MaintenanceReport.SeverityLevel> severityCombo;
    private JTextArea damageDescArea;
    private DefaultTableModel reportsTableModel;

    // Heritage sites tab components
    private JTextField siteIdField;
    private JTextField siteNameField;
    private JTextField siteLocationField;
    private JTextField siteCapacityField;
    private DefaultTableModel sitesTableModel;

    /**
     * Constructs and initializes the main application window and loads initial database records.
     */
    public MainFrame() {
        this.dao = new HeritageDAO();
        this.gateStaff = new GateStaff("GS-01", "عمر الحاسي", "البوابة الرئيسية");
        this.defaultInspector = new SiteInspector("INS-01", "د. خالد المنفي", "مصلحة الآثار");

        setTitle("نظام إدارة وحجز الأماكن الأثرية بليبيا - Advanced OOP");
        setSize(980, 660);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createMainTabs(), BorderLayout.CENTER);
        add(createFooterPanel(), BorderLayout.SOUTH);

        applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        refreshAllData();
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout(10, 5));
        header.setBackground(new Color(27, 79, 114));
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel titleLabel = new JLabel("نظام إدارة وحجز الأماكن الأثرية بليبيا");
        titleLabel.setFont(new Font("Tahoma", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);

        dbStatusLabel = new JLabel("جاري فحص الاتصال...");
        dbStatusLabel.setFont(new Font("Tahoma", Font.BOLD, 12));
        dbStatusLabel.setForeground(new Color(249, 231, 159));

        JButton refreshBtn = new JButton("تحديث البيانات");
        refreshBtn.addActionListener(e -> refreshAllData());

        JPanel leftControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftControls.setOpaque(false);
        leftControls.add(refreshBtn);
        leftControls.add(dbStatusLabel);

        header.add(titleLabel, BorderLayout.EAST);
        header.add(leftControls, BorderLayout.WEST);
        return header;
    }

    private JTabbedPane createMainTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Tahoma", Font.BOLD, 13));

        tabs.addTab("حجز تذكرة زيارة", createBookingPanel());
        tabs.addTab("بوابة الدخول ومسح QR", createGatePanel());
        tabs.addTab("بلاغات الصيانة والأضرار", createMaintenancePanel());
        tabs.addTab("إدارة المعالم الأثرية", createSitesPanel());

        return tabs;
    }

    private JPanel createBookingPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("بيانات حجز التذكرة (احتساب الرسوم تلقائياً وفق الجنسية)"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        bookingSiteCombo = new JComboBox<>();
        visitorNameField = new JTextField(20);
        visitorCategoryCombo = new JComboBox<>(new String[]{
            "مواطن ليبي (5 د.ل - سعر مدعوم)",
            "سائح أجنبي (40 د.ل - سعر قياسي)"
        });
        identityField = new JTextField(20);
        feePreviewLabel = new JLabel("الرسوم المستحقة: 5.0 د.ل");
        feePreviewLabel.setFont(new Font("Tahoma", Font.BOLD, 13));
        feePreviewLabel.setForeground(new Color(25, 111, 61));

        visitorCategoryCombo.addActionListener(e -> {
            if (visitorCategoryCombo.getSelectedIndex() == 0) {
                feePreviewLabel.setText("الرسوم المستحقة: 5.0 د.ل (مواطن ليبي)");
            } else {
                feePreviewLabel.setText("الرسوم المستحقة: 40.0 د.ل (سائح أجنبي)");
            }
        });

        JButton bookBtn = new JButton("إصدار وحفظ التذكرة");
        bookBtn.setFont(new Font("Tahoma", Font.BOLD, 13));
        bookBtn.addActionListener(e -> handleBookTicket());

        addFormRow(form, gbc, 0, "المعلم الأثري:", bookingSiteCombo);
        addFormRow(form, gbc, 1, "اسم الزائر بالكامل:", visitorNameField);
        addFormRow(form, gbc, 2, "فئة الزائر:", visitorCategoryCombo);
        addFormRow(form, gbc, 3, "الرقم الوطني / جواز السفر:", identityField);

        gbc.gridx = 0;
        gbc.gridy = 4;
        form.add(feePreviewLabel, gbc);
        gbc.gridx = 1;
        form.add(bookBtn, gbc);

        ticketsTableModel = new DefaultTableModel(
                new String[]{"رقم التذكرة", "رمز QR", "الموقع", "اسم الزائر", "الفئة", "الهوية", "التاريخ", "الرسوم", "الحالة"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable ticketsTable = new JTable(ticketsTableModel);
        ticketsTable.setRowHeight(24);

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(ticketsTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createGatePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        top.setBorder(BorderFactory.createTitledBorder("فحص التذاكر وتنظيم الدخول - " + gateStaff.getProfileSummary()));

        scanTicketField = new JTextField(25);
        JButton verifyBtn = new JButton("مسح والتحقق من التذكرة");
        verifyBtn.setFont(new Font("Tahoma", Font.BOLD, 13));
        verifyBtn.addActionListener(e -> handleGateVerification());

        top.add(new JLabel("أدخل رقم التذكرة أو رمز QR:"));
        top.add(scanTicketField);
        top.add(verifyBtn);

        gateResultArea = new JTextArea(12, 50);
        gateResultArea.setEditable(false);
        gateResultArea.setFont(new Font("Tahoma", Font.PLAIN, 14));
        gateResultArea.setBorder(BorderFactory.createTitledBorder("نتيجة الفحص عند البوابة"));

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(gateResultArea), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createMaintenancePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("رفع بلاغ فني وجدولة أعمال الصيانة"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        reportSiteCombo = new JComboBox<>();
        inspectorNameField = new JTextField(defaultInspector.getFullName(), 20);
        severityCombo = new JComboBox<>(MaintenanceReport.SeverityLevel.values());
        damageDescArea = new JTextArea(3, 25);
        damageDescArea.setLineWrap(true);

        JButton submitReportBtn = new JButton("حفظ بلاغ الصيانة");
        submitReportBtn.setFont(new Font("Tahoma", Font.BOLD, 13));
        submitReportBtn.addActionListener(e -> handleSubmitReport());

        addFormRow(form, gbc, 0, "المعلم الأثري:", reportSiteCombo);
        addFormRow(form, gbc, 1, "اسم المفتش الميداني:", inspectorNameField);
        addFormRow(form, gbc, 2, "مستوى الخطورة:", severityCombo);
        addFormRow(form, gbc, 3, "وصف الضرر:", new JScrollPane(damageDescArea));

        gbc.gridx = 1;
        gbc.gridy = 4;
        form.add(submitReportBtn, gbc);

        reportsTableModel = new DefaultTableModel(
                new String[]{"رقم البلاغ", "الموقع الأثري", "المفتش", "الخطورة", "وصف الضرر", "التاريخ"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable reportsTable = new JTable(reportsTableModel);
        reportsTable.setRowHeight(24);

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(reportsTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createSitesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("تسجيل وتوثيق معلم أثري جديد"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        siteIdField = new JTextField(15);
        siteNameField = new JTextField(20);
        siteLocationField = new JTextField(20);
        siteCapacityField = new JTextField(10);

        JButton addSiteBtn = new JButton("تسجيل المعلم في قاعدة البيانات");
        addSiteBtn.setFont(new Font("Tahoma", Font.BOLD, 13));
        addSiteBtn.addActionListener(e -> handleAddSite());

        addFormRow(form, gbc, 0, "رمز الموقع (مثال SITE-05):", siteIdField);
        addFormRow(form, gbc, 1, "اسم المعلم الأثري:", siteNameField);
        addFormRow(form, gbc, 2, "المدينة / المنطقة:", siteLocationField);
        addFormRow(form, gbc, 3, "الطاقة الاستيعابية اليومية:", siteCapacityField);

        gbc.gridx = 1;
        gbc.gridy = 4;
        form.add(addSiteBtn, gbc);

        sitesTableModel = new DefaultTableModel(
                new String[]{"رمز الموقع", "اسم المعلم الأثري", "الموقع الجغرافي", "الزوار الحاليون", "السعة اليومية القصوى"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable sitesTable = new JTable(sitesTableModel);
        sitesTable.setRowHeight(24);

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(sitesTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createFooterPanel() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBorder(BorderFactory.createEmptyBorder(4, 12, 6, 12));
        User[] activeStaff = {gateStaff, defaultInspector};
        StringBuilder staffInfo = new StringBuilder("المستخدمون النشطون: ");
        for (int i = 0; i < activeStaff.length; i++) {
            staffInfo.append(activeStaff[i].getProfileSummary());
            if (i < activeStaff.length - 1) {
                staffInfo.append("  |  ");
            }
        }
        JLabel footerLabel = new JLabel(staffInfo.toString());
        footerLabel.setFont(new Font("Tahoma", Font.PLAIN, 11));
        footer.add(footerLabel);
        return footer;
    }

    private void addFormRow(JPanel form, GridBagConstraints gbc, int row, String labelText, java.awt.Component comp) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.25;
        form.add(new JLabel(labelText), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.75;
        form.add(comp, gbc);
    }

    private void handleBookTicket() {
        HeritageSite selectedSite = (HeritageSite) bookingSiteCombo.getSelectedItem();
        String name = visitorNameField.getText().trim();
        String identity = identityField.getText().trim();

        if (selectedSite == null) {
            JOptionPane.showMessageDialog(this, "لا يوجد معلم أثري محدد. تأكد من الاتصال بقاعدة البيانات.", "تنبيه", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (name.isEmpty() || identity.isEmpty()) {
            JOptionPane.showMessageDialog(this, "يرجى إدخال اسم الزائر ورقم الهوية أو الجواز.", "بيانات ناقصة", JOptionPane.WARNING_MESSAGE);
            return;
        }

        PricingStrategy strategy = (visitorCategoryCombo.getSelectedIndex() == 0)
                ? new LibyanPricingStrategy(identity)
                : new ForeignPricingStrategy(identity);

        Visitor visitor = new Visitor("V-" + System.currentTimeMillis(), name, strategy);
        Ticket ticket = visitor.bookTicket(selectedSite, LocalDate.now());

        try {
            dao.saveTicket(ticket, visitor);
            JOptionPane.showMessageDialog(this,
                    "تم إصدار وحفظ التذكرة بنجاح!\n"
                    + "رقم التذكرة: " + ticket.getTicketId() + "\n"
                    + "رمز QR: " + ticket.getQrCodeHash() + "\n"
                    + "الرسوم: " + ticket.getFee() + " د.ل",
                    "نجاح الحجز", JOptionPane.INFORMATION_MESSAGE);
            visitorNameField.setText("");
            identityField.setText("");
            refreshAllData();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "خطأ في حفظ التذكرة بقاعدة البيانات:\n" + ex.getMessage(),
                    "خطأ قاعدة بيانات", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleGateVerification() {
        String code = scanTicketField.getText().trim();
        if (code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "يرجى إدخال رقم التذكرة أو رمز QR للفحص.", "تنبيه", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String message = gateStaff.verifyTicketEntry(dao, code);
            gateResultArea.setForeground(new Color(20, 90, 50));
            gateResultArea.setText(message);
            scanTicketField.setText("");
            refreshAllData();
        } catch (InvalidTicketException | CapacityExceededException ex) {
            gateResultArea.setForeground(new Color(146, 43, 33));
            gateResultArea.setText("رفض الدخول:\n" + ex.getMessage());
            JOptionPane.showMessageDialog(this, ex.getMessage(), "رفض الدخول", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            gateResultArea.setForeground(Color.RED);
            gateResultArea.setText("خطأ اتصال بقاعدة البيانات:\n" + ex.getMessage());
        }
    }

    private void handleSubmitReport() {
        HeritageSite selectedSite = (HeritageSite) reportSiteCombo.getSelectedItem();
        String inspectorName = inspectorNameField.getText().trim();
        String desc = damageDescArea.getText().trim();
        MaintenanceReport.SeverityLevel level = (MaintenanceReport.SeverityLevel) severityCombo.getSelectedItem();

        if (selectedSite == null || inspectorName.isEmpty() || desc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "يرجى تعبئة جميع حقول بلاغ الصيانة.", "بيانات ناقصة", JOptionPane.WARNING_MESSAGE);
            return;
        }

        SiteInspector inspector = new SiteInspector("INS-TMP", inspectorName, "مصلحة الآثار");
        MaintenanceReport report = inspector.createDamageReport(selectedSite, desc, level);

        try {
            dao.saveMaintenanceReport(report);
            JOptionPane.showMessageDialog(this, "تم حفظ بلاغ الصيانة بنجاح برقم: " + report.getReportId(),
                    "تم التسجيل", JOptionPane.INFORMATION_MESSAGE);
            damageDescArea.setText("");
            refreshAllData();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "فشل حفظ البلاغ:\n" + ex.getMessage(),
                    "خطأ قاعدة بيانات", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleAddSite() {
        String id = siteIdField.getText().trim();
        String name = siteNameField.getText().trim();
        String loc = siteLocationField.getText().trim();
        String capText = siteCapacityField.getText().trim();

        if (id.isEmpty() || name.isEmpty() || loc.isEmpty() || capText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "يرجى تعبئة جميع بيانات المعلم الأثري.", "بيانات ناقصة", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int capacity = Integer.parseInt(capText);
            if (capacity <= 0) {
                throw new NumberFormatException("Capacity must be positive");
            }
            HeritageSite newSite = new HeritageSite(id, name, loc, capacity);
            dao.addSite(newSite);
            JOptionPane.showMessageDialog(this, "تم تسجيل المعلم الأثري بنجاح.", "تم التسجيل", JOptionPane.INFORMATION_MESSAGE);
            siteIdField.setText("");
            siteNameField.setText("");
            siteLocationField.setText("");
            siteCapacityField.setText("");
            refreshAllData();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "يرجى إدخال رقم صحيح موجب للطاقة الاستيعابية.", "خطأ إدخال", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "فشل تسجيل المعلم في قاعدة البيانات:\n" + ex.getMessage(),
                    "خطأ قاعدة بيانات", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Reloads sites, tickets, and maintenance reports from SQL Server and updates connection status.
     */
    public void refreshAllData() {
        boolean connected = DatabaseConnection.testConnection();
        if (connected) {
            dbStatusLabel.setText("متصل بقاعدة البيانات (SQL Server)");
            dbStatusLabel.setForeground(new Color(171, 235, 198));
        } else {
            dbStatusLabel.setText("غير متصل بقاعدة البيانات");
            dbStatusLabel.setForeground(new Color(245, 183, 177));
            return;
        }

        try {
            List<HeritageSite> sites = dao.getAllSites();
            bookingSiteCombo.removeAllItems();
            reportSiteCombo.removeAllItems();
            sitesTableModel.setRowCount(0);

            for (HeritageSite site : sites) {
                bookingSiteCombo.addItem(site);
                reportSiteCombo.addItem(site);
                sitesTableModel.addRow(new Object[]{
                    site.getSiteId(),
                    site.getName(),
                    site.getLocation(),
                    site.getCurrentVisitorsCount(),
                    site.getDailyCapacity()
                });
            }

            ticketsTableModel.setRowCount(0);
            for (Object[] row : dao.getAllTicketsTableData()) {
                ticketsTableModel.addRow(row);
            }

            reportsTableModel.setRowCount(0);
            for (Object[] row : dao.getAllReportsTableData()) {
                reportsTableModel.addRow(row);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "حدث خطأ أثناء تحميل البيانات:\n" + ex.getMessage(),
                    "خطأ", JOptionPane.ERROR_MESSAGE);
        }
    }
}
