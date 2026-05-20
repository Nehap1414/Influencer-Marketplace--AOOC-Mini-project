import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class InfluencerDashboard extends JFrame implements ActionListener {

    int influencerId;
    String influencerName;

    JTable campaignTable, appTable;
    DefaultTableModel campaignModel, appModel;

    JTextField campaignIdField, socialField;
    JTextArea messageArea;

    JButton loadBtn, applyBtn, loadAppBtn;

    public InfluencerDashboard(int influencerId, String influencerName) {

        this.influencerId = influencerId;
        this.influencerName = influencerName;

        setTitle("Influencer Dashboard");
        setSize(800, 600);
        setLayout(new FlowLayout());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // ===== LOAD CAMPAIGNS =====
        loadBtn = new JButton("Load Campaigns");
        add(loadBtn);

        campaignModel = new DefaultTableModel(
                new String[]{"ID", "Brand", "Name", "Budget", "Date"}, 0);

        campaignTable = new JTable(campaignModel);
        add(new JScrollPane(campaignTable));

        // ===== APPLY SECTION =====
        add(new JLabel("Campaign ID:"));
        campaignIdField = new JTextField(10);
        add(campaignIdField);

        add(new JLabel("Social Media:"));
        socialField = new JTextField(10);
        add(socialField);

        add(new JLabel("Message:"));
        messageArea = new JTextArea(3, 20);
        add(new JScrollPane(messageArea));

        applyBtn = new JButton("Apply");
        add(applyBtn);

        // ===== APPLICATION STATUS =====
        loadAppBtn = new JButton("Load My Applications");
        add(loadAppBtn);

        appModel = new DefaultTableModel(
                new String[]{"ID", "Campaign", "Social", "Status"}, 0);

        appTable = new JTable(appModel);
        add(new JScrollPane(appTable));

        // EVENTS
        loadBtn.addActionListener(this);
        applyBtn.addActionListener(this);
        loadAppBtn.addActionListener(this);

        setVisible(true);
    }

    // ===== ACTION HANDLER =====
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == loadBtn) loadCampaigns();
        if (e.getSource() == applyBtn) applyCampaign();
        if (e.getSource() == loadAppBtn) loadMyApplications();
    }

    // ===== DATABASE LOGIC =====

    void loadCampaigns() {
        campaignModel.setRowCount(0);

        try (Connection conn = DBConnection.getConnection()) {

            ResultSet rs = conn.prepareStatement("SELECT * FROM campaigns").executeQuery();

            while (rs.next()) {
                campaignModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getInt("brand_id"),
                        rs.getString("campaign_name"),
                        rs.getString("budget"),
                        rs.getString("date")
                });
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    void applyCampaign() {
        try (Connection conn = DBConnection.getConnection()) {

            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO applications VALUES (NULL,?,?,?,?,?)");

            ps.setInt(1, Integer.parseInt(campaignIdField.getText()));
            ps.setInt(2, influencerId);
            ps.setString(3, socialField.getText());
            ps.setString(4, messageArea.getText());
            ps.setString(5, "PENDING");

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Applied!");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    void loadMyApplications() {
        appModel.setRowCount(0);

        try (Connection conn = DBConnection.getConnection()) {

            PreparedStatement ps = conn.prepareStatement(
                    "SELECT a.id, c.campaign_name, a.social_media, a.status " +
                    "FROM applications a JOIN campaigns c ON a.campaign_id=c.id WHERE influencer_id=?");

            ps.setInt(1, influencerId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                appModel.addRow(new Object[]{
                        rs.getInt(1),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getString(4)
                });
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    public static void main(String[] args) {
        new InfluencerDashboard(1, "Demo");
    }
}
