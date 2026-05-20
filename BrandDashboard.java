import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class BrandDashboard extends JFrame implements ActionListener {

    int brandId;
    String brandName;

    JTextField nameField, dateField, budgetField, addressField;
    JTextArea eventArea, productArea, expectationArea;

    JButton createBtn, loadCampaignBtn, loadAppBtn, selectBtn, rejectBtn;

    JTable campaignTable, applicationTable;
    DefaultTableModel campaignModel, appModel;

    JTextField campaignIdField;

    public BrandDashboard(int brandId, String brandName) {

        this.brandId = brandId;
        this.brandName = brandName;

        setTitle("Brand Dashboard");
        setSize(900, 600);
        setLayout(new FlowLayout());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // ===== CREATE CAMPAIGN =====
        add(new JLabel("Campaign Name:"));
        nameField = new JTextField(10);
        add(nameField);

        add(new JLabel("Event Details:"));
        eventArea = new JTextArea(2, 15);
        add(new JScrollPane(eventArea));

        add(new JLabel("Address:"));
        addressField = new JTextField(10);
        add(addressField);

        add(new JLabel("Date:"));
        dateField = new JTextField(10);
        add(dateField);

        add(new JLabel("Products:"));
        productArea = new JTextArea(2, 15);
        add(new JScrollPane(productArea));

        add(new JLabel("Budget:"));
        budgetField = new JTextField(10);
        add(budgetField);

        add(new JLabel("Expectation:"));
        expectationArea = new JTextArea(2, 15);
        add(new JScrollPane(expectationArea));

        createBtn = new JButton("Create Campaign");
        add(createBtn);

        // ===== CAMPAIGN TABLE =====
        loadCampaignBtn = new JButton("Load Campaigns");
        add(loadCampaignBtn);

        campaignModel = new DefaultTableModel(
                new String[]{"ID", "Name", "Budget", "Date"}, 0);

        campaignTable = new JTable(campaignModel);
        add(new JScrollPane(campaignTable));

        // ===== APPLICATION TABLE =====
        loadAppBtn = new JButton("Load Applications");
        add(loadAppBtn);

        appModel = new DefaultTableModel(
                new String[]{"App ID", "Influencer ID", "Social Media", "Status"}, 0);

        applicationTable = new JTable(appModel);
        add(new JScrollPane(applicationTable));

        // ===== SELECT / REJECT =====
        add(new JLabel("Application ID:"));
        campaignIdField = new JTextField(10);
        add(campaignIdField);

        selectBtn = new JButton("Select");
        rejectBtn = new JButton("Reject");

        add(selectBtn);
        add(rejectBtn);

        // EVENTS
        createBtn.addActionListener(this);
        loadCampaignBtn.addActionListener(this);
        loadAppBtn.addActionListener(this);
        selectBtn.addActionListener(this);
        rejectBtn.addActionListener(this);

        setVisible(true);
        
    }

    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == createBtn) {
            try (Connection conn = DBConnection.getConnection()) {

                String sql = "INSERT INTO campaigns (brand_id, campaign_name, event_details, address, date, products, budget, expectation) VALUES (?,?,?,?,?,?,?,?)";

                PreparedStatement ps = conn.prepareStatement(sql);

                ps.setInt(1, brandId);
                ps.setString(2, nameField.getText());
                ps.setString(3, eventArea.getText());
                ps.setString(4, addressField.getText());
                ps.setString(5, dateField.getText());
                ps.setString(6, productArea.getText());
                ps.setString(7, budgetField.getText());
                ps.setString(8, expectationArea.getText());

                ps.executeUpdate();

                JOptionPane.showMessageDialog(this, "Campaign Created!");
                loadCampaigns();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }

        if (e.getSource() == loadCampaignBtn) loadCampaigns();
        if (e.getSource() == loadAppBtn) loadApplications();

        if (e.getSource() == selectBtn) updateStatus("SELECTED");
        if (e.getSource() == rejectBtn) updateStatus("REJECTED");
    }

    // ===== DATABASE METHODS =====

    void loadCampaigns() {
        campaignModel.setRowCount(0);

        try (Connection conn = DBConnection.getConnection()) {

            ResultSet rs = conn.prepareStatement("SELECT * FROM campaigns WHERE brand_id=" + brandId).executeQuery();

            while (rs.next()) {
                campaignModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("campaign_name"),
                        rs.getString("budget"),
                        rs.getString("date")
                });
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    void loadApplications() {
        appModel.setRowCount(0);

        try (Connection conn = DBConnection.getConnection()) {

            ResultSet rs = conn.prepareStatement(
                    "SELECT * FROM applications WHERE campaign_id IN (SELECT id FROM campaigns WHERE brand_id=" + brandId + ")"
            ).executeQuery();

            while (rs.next()) {
                appModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getInt("influencer_id"),
                        rs.getString("social_media"),
                        rs.getString("status")
                });
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    void updateStatus(String status) {
        try (Connection conn = DBConnection.getConnection()) {

            PreparedStatement ps = conn.prepareStatement(
                    "UPDATE applications SET status=? WHERE id=?");

            ps.setString(1, status);
            ps.setInt(2, Integer.parseInt(campaignIdField.getText()));

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Updated to " + status);
            loadApplications();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    public static void main(String[] args) {
        new BrandDashboard(1, "Demo Brand");
    }
}