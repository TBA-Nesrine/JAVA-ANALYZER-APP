package app;
/*
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;*/



public class HistoryDialog {
	/*
	    private static final long serialVersionUID = 1L;
	    
	    // UI Components
	    private JList<String> historyList;
	    private DefaultListModel<String> historyListModel;
	    private JButton deleteButton;
	    private JButton deleteAllButton;
	    private JButton closeButton;
	    
	    // Dependenciesz
	    private final HistoryDialogListener listener;
	    private final List<AnalysisRecord> analysisHistory;
	    
	    
	    public interface HistoryDialogListener {
	        void onAnalysisSelected(AnalysisRecord record);
	        void onAnalysisDeleted(int index);
	        void onAllAnalysesDeleted();
	        void onStatusUpdate(String message);
	    }
	    
	   
	    public HistoryDialog(MainFrame parent, List<AnalysisRecord> analysisHistory, 
	                        HistoryDialogListener listener) {
	        super(parent, "Analysis History", true);
	        this.analysisHistory = analysisHistory;
	        this.listener = listener;
	        this.historyListModel = new DefaultListModel<>();
	        
	        initializeDialog();
	        setupComponents();
	        layoutComponents();
	        updateHistoryList();
	    }
	    
	    
	    private void initializeDialog() {
	        setLayout(new BorderLayout());
	        setLocationRelativeTo(getParent());
	        setResizable(false);
	    }
	    
	    private void setupComponents() {
	        setupHistoryList();
	        setupButtons();
	    }
	    
	    
	    private void setupHistoryList() {
	        historyList = new JList<>(historyListModel);
	        historyList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
	        historyList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
	        historyList.setBackground(new Color(30, 30, 45));
	        historyList.setForeground(Color.WHITE);
	        historyList.setSelectionBackground(UIUtils.accentColor);
	        historyList.setSelectionForeground(Color.WHITE);
	        historyList.setOpaque(true);
	        
	        // Add selection listener
	        historyList.addListSelectionListener(e -> {
	            if (!e.getValueIsAdjusting() && !historyList.isSelectionEmpty()) {
	                loadSelectedAnalysis();
	            }
	        });
	    }
	    
	    
	    private void setupButtons() {
	        deleteButton = UIUtils.createGradientButton("Delete Selected", 
	            UIUtils.primaryColor, UIUtils.secondaryColor);
	        deleteButton.addActionListener(e -> deleteSelectedAnalysis());
	        deleteButton.setPreferredSize(new Dimension(150, 40));
	        
	        deleteAllButton = UIUtils.createGradientButton("Delete All", 
	            UIUtils.primaryColor, UIUtils.secondaryColor);
	        deleteAllButton.addActionListener(e -> deleteAllAnalyses());
	        deleteAllButton.setPreferredSize(new Dimension(150, 40));
	        
	        closeButton = UIUtils.createGradientButton("Close", 
	            UIUtils.accentColor, UIUtils.secondaryColor);
	        closeButton.setPreferredSize(new Dimension(150, 40));
	        closeButton.addActionListener(e -> dispose());
	    }
	    
	    
	    private void layoutComponents() {
	        JPanel dialogPanel = createMainPanel();
	        
	        // Title
	        JLabel titleLabel = createTitleLabel();
	        
	        // History list with scroll pane
	        JScrollPane scrollPane = createScrollPane();
	        
	        // Button panel
	        JPanel buttonPanel = createButtonPanel();
	        
	        // Add components to main panel
	        dialogPanel.add(titleLabel, BorderLayout.NORTH);
	        dialogPanel.add(scrollPane, BorderLayout.CENTER);
	        dialogPanel.add(buttonPanel, BorderLayout.SOUTH);
	        
	        add(dialogPanel);
	        pack();
	    }
	    
	  
	    private JPanel createMainPanel() {
	        JPanel dialogPanel = new JPanel(new BorderLayout()) {
	            private static final long serialVersionUID = 1L;
	            
	            @Override
	            protected void paintComponent(Graphics g) {
	                super.paintComponent(g);
	                Graphics2D g2d = (Graphics2D) g.create();
	                
	                int w = getWidth();
	                int h = getHeight();
	                
	                // Gradient background
	                GradientPaint gp = new GradientPaint(
	                    0, 0, new Color(40, 40, 60),
	                    w, h, new Color(60, 60, 80)
	                );
	                g2d.setPaint(gp);
	                g2d.fillRect(0, 0, w, h);
	                g2d.dispose();
	            }
	        };
	        
	        dialogPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
	        return dialogPanel;
	    }
	    
	   
	    private JLabel createTitleLabel() {
	        JLabel titleLabel = new JLabel("Analysis History");
	        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
	        titleLabel.setForeground(UIUtils.accentColor);
	        titleLabel.setHorizontalAlignment(JLabel.CENTER);
	        return titleLabel;
	    }
	    
	    /**
	     * Create scroll pane for the history list
	     
	    private JScrollPane createScrollPane() {
	        JScrollPane scrollPane = new JScrollPane(historyList);
	        scrollPane.setPreferredSize(new Dimension(450, 300));
	        scrollPane.setBorder(BorderFactory.createEmptyBorder());
	        scrollPane.getViewport().setOpaque(false);
	        scrollPane.setOpaque(false);
	        return scrollPane;
	    }
	    
	    /**
	     * Create the button panel
	     
	    private JPanel createButtonPanel() {
	        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
	        buttonPanel.setOpaque(false);
	        
	        buttonPanel.add(deleteButton);
	        buttonPanel.add(deleteAllButton);
	        buttonPanel.add(closeButton);
	        
	        return buttonPanel;
	    }
	    
	    /**
	     * Update the history list with current data
	     
	    private void updateHistoryList() {
	        historyListModel.clear();
	        analysisHistory.forEach(record -> 
	            historyListModel.addElement(record.getDisplayName()));
	    }
	    
	    /**
	     * Load the selected analysis and notify listener
	     
	    private void loadSelectedAnalysis() {
	        int index = historyList.getSelectedIndex();
	        if (index >= 0 && index < analysisHistory.size()) {
	            AnalysisRecord record = analysisHistory.get(index);
	            listener.onAnalysisSelected(record);
	        }
	    }
	    
	    /**
	     * Delete the selected analysis
	     
	    private void deleteSelectedAnalysis() {
	        int index = historyList.getSelectedIndex();
	        if (index >= 0 && index < analysisHistory.size()) {
	            listener.onAnalysisDeleted(index);
	            updateHistoryList();
	            listener.onStatusUpdate("Analysis deleted");
	        }
	    }
	    
	    /**
	     * Delete all analyses after confirmation
	     
	    private void deleteAllAnalyses() {
	        int confirm = JOptionPane.showConfirmDialog(this, 
	            "Delete ALL analysis history?", 
	            "Confirm Delete All", 
	            JOptionPane.YES_NO_OPTION,
	            JOptionPane.WARNING_MESSAGE);
	        
	        if (confirm == JOptionPane.YES_OPTION) {
	            listener.onAllAnalysesDeleted();
	            updateHistoryList();
	            listener.onStatusUpdate("All history cleared");
	        }
	    }
	    
	    /**
	     * Refresh the history list (call this when history is updated externally)
	     
	    public void refreshHistoryList() {
	        updateHistoryList();
	    }
	    
	    /**
	     * Get the currently selected analysis record
	     * @return Selected AnalysisRecord or null if none selected
	     
	    public AnalysisRecord getSelectedRecord() {
	        int index = historyList.getSelectedIndex();
	        if (index >= 0 && index < analysisHistory.size()) {
	            return analysisHistory.get(index);
	        }
	        return null;
	    }
	    
	    /**
	     * Set the selected item by index
	     * @param index Index to select
	     
	    public void setSelectedIndex(int index) {
	        if (index >= 0 && index < historyListModel.getSize()) {
	            historyList.setSelectedIndex(index);
	        }
	    }
	}*/

	// ========================================
	// UPDATED AnalysisPanel CODE SECTION
	// ========================================

	/*
	 * Here's how to update your AnalysisPanel class to use the new HistoryDialog:
	 * 
	 * 1. Remove the showHistoryDialog() method and related helper methods
	 * 2. Implement the HistoryDialogListener interface
	 * 3. Replace the history button action with the new dialog
	 */

	/* Add this to your AnalysisPanel class: */

	// Implement the interface
	// public class AnalysisPanel extends JPanel implements AnalysisResultHandler, HistoryDialog.HistoryDialogListener {

	// Replace the history button action listener:
	/*
	historyButton.addActionListener(e -> {
	    HistoryDialog dialog = new HistoryDialog(mainFrame, analysisHistory, this);
	    dialog.setVisible(true);
	});
	*/

	// Implement the required listener methods:
	/*
	@Override
	public void onAnalysisSelected(AnalysisRecord record) {
	    // Clear current table and load selected analysis
	    tableModel.setRowCount(0);
	    record.metrics.forEach(this::addMetricsToTable);
	    analysisResults.clear();
	    analysisResults.addAll(record.metrics);
	    updateStatus("Viewing: " + record.getDisplayName(), UIUtils.successColor);
	}

	@Override
	public void onAnalysisDeleted(int index) {
	    if (index >= 0 && index < analysisHistory.size()) {
	        analysisHistory.remove(index);
	        saveHistory();
	        
	        // Clear table if we were viewing the deleted analysis
	        tableModel.setRowCount(0);
	        analysisResults.clear();
	    }
	}

	@Override
	public void onAllAnalysesDeleted() {
	    analysisHistory.clear();
	    saveHistory();
	    
	    // Clear current display
	    tableModel.setRowCount(0);
	    analysisResults.clear();
	}

	@Override
	public void onStatusUpdate(String message) {
	    updateStatus(message, UIUtils.successColor);
	}
	*/

	// Remove these methods from AnalysisPanel:
	// - showHistoryDialog()
	// - updateHistoryList()
	// - loadSelectedAnalysis()
	// - deleteSelectedAnalysis()
	// - deleteAllAnalyses()
	// - Related fields: historyListModel, historyList, deleteButton, deleteAllButton, closeHistoryButton
	
	 /*private static final String HISTORY_FILE = "analysis_history.dat";
	    private List<AnalysisRecord> analysisHistory = new ArrayList<>();
	    
	    
	    private void saveHistory() {
		    try (ObjectOutputStream oos = new ObjectOutputStream(
		            new FileOutputStream(HISTORY_FILE))) {
		        oos.writeObject(analysisHistory);
		    } catch (IOException e) {
		        System.err.println("Error saving history: " + e.getMessage());
		        e.printStackTrace();
		    }
		}
	    
	    private void loadHistory() {
		    File file = new File(HISTORY_FILE);
		    if (file.exists()) {
		        try (ObjectInputStream ois = new ObjectInputStream(
		                new FileInputStream(file))) {
		            analysisHistory = (List<AnalysisRecord>) ois.readObject();
		            updateHistoryList();
		        } catch (IOException | ClassNotFoundException e) {
		            System.err.println("Error loading history: " + e.getMessage());
		        }
		    }
		}
	    
	    private void updateHistoryList() {
	        historyListModel.clear();
	        analysisHistory.forEach(record -> 
	            historyListModel.addElement(record.getDisplayName()));
	    }
	    
	    public void addRecord(AnalysisRecord record) {
	        analysisHistory.add(record);
	        saveHistory();
	    }
	    
	    // Other history management methods...
	    
	    */
	
	/*static final String HISTORY_FILE = "analysis_history.dat";
    private List<AnalysisRecord> analysisHistory = new ArrayList<>();

    public void addRecord(AnalysisRecord record) {
        analysisHistory.add(record);
        saveHistory();
    }

    public List<AnalysisRecord> getHistory() {
        return new ArrayList<>(analysisHistory);
    }

    @SuppressWarnings("unchecked")
    public void loadHistory() {
        File file = new File(HISTORY_FILE);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                analysisHistory = (List<AnalysisRecord>) ois.readObject();
            } catch (IOException | ClassNotFoundException e) {
                System.err.println("Error loading history: " + e.getMessage());
            }
        }
    }

    public void saveHistory() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(HISTORY_FILE))) {
            oos.writeObject(analysisHistory);
        } catch (IOException e) {
            System.err.println("Error saving history: " + e.getMessage());
        }
    }

    public void deleteRecord(int index) {
        if (index >= 0 && index < analysisHistory.size()) {
            analysisHistory.remove(index);
            saveHistory();
        }
    }

    public void clearHistory() {
        analysisHistory.clear();
        saveHistory();
    }*/
	/*private List<AnalysisRecord> analysisHistory = new ArrayList<>();
    private DefaultListModel<String> historyListModel = new DefaultListModel<>();
    private JList<String> historyList;
    private JButton deleteButton, deleteAllButton,closeHistoryButton;
    private static final String HISTORY_FILE = "analysis_history.dat";
    private MainFrame mainFrame;
	
	private void showHistoryDialog() {
        

        JDialog historyDialog = new JDialog(mainFrame, "Analysis History", true);
        historyDialog.setLayout(new BorderLayout());

        JPanel dialogPanel = new JPanel(new BorderLayout()) {
            
		
			private static final long serialVersionUID = 1L;

			@Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();

                int w = getWidth();
                int h = getHeight();

                // Gradient background
                GradientPaint gp = new GradientPaint(
                    0, 0, new Color(40, 40, 60),
                    w, h, new Color(60, 60, 80)
                );
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
                g2d.dispose();
            }
        };
        dialogPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Analysis History");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(UIUtils.accentColor);
        titleLabel.setHorizontalAlignment(JLabel.CENTER);

        historyList = new JList<>(historyListModel);
        historyList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        historyList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        historyList.setBackground(new Color(30, 30, 45));
        historyList.setForeground(Color.WHITE);
        historyList.setSelectionBackground(UIUtils.accentColor);
        historyList.setSelectionForeground(Color.WHITE);
        historyList.setOpaque(true);
        historyList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !historyList.isSelectionEmpty()) {
                loadSelectedAnalysis();
            }
        });

        JScrollPane scrollPane = new JScrollPane(historyList);
        scrollPane.setPreferredSize(new Dimension(450, 300));
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setOpaque(false);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setOpaque(false);

        deleteButton = UIUtils.createGradientButton("Delete Selected", UIUtils.primaryColor, UIUtils.secondaryColor);
        deleteButton.addActionListener(e -> deleteSelectedAnalysis());
        deleteButton.setPreferredSize(new Dimension(150,40));

        deleteAllButton = UIUtils.createGradientButton("Delete All", UIUtils.primaryColor, UIUtils.secondaryColor);
        deleteAllButton.addActionListener(e -> deleteAllAnalyses());
        deleteAllButton.setPreferredSize(new Dimension(150,40));

        closeHistoryButton = UIUtils.createGradientButton("Close", UIUtils.accentColor, UIUtils.secondaryColor);
        closeHistoryButton.setPreferredSize(new Dimension(150,40));
        closeHistoryButton.addActionListener(e -> historyDialog.dispose());

        buttonPanel.add(deleteButton);
        buttonPanel.add(deleteAllButton);
        buttonPanel.add(closeHistoryButton);
        updateHistoryList();
        dialogPanel.add(titleLabel, BorderLayout.NORTH);
        dialogPanel.add(scrollPane, BorderLayout.CENTER);
        dialogPanel.add(buttonPanel, BorderLayout.SOUTH);
        historyDialog.add(dialogPanel);
        historyDialog.pack();
       // historyDialog.setSize(500, 450);
        historyDialog.setLocationRelativeTo(mainFrame);
        historyDialog.setResizable(false);
        historyDialog.setVisible(true);
    }


	private void updateHistoryList() {
	    historyListModel.clear();
	    analysisHistory.forEach(record -> 
	        historyListModel.addElement(record.getDisplayName()));
	}
	
	private void loadSelectedAnalysis() {
	    int index = historyList.getSelectedIndex();
	    if (index >= 0) {
	        AnalysisRecord record = analysisHistory.get(index);
	        tableModel.setRowCount(0);
	        record.metrics.forEach(this::addMetricsToTable);
	        analysisResults.clear();
	        analysisResults.addAll(record.metrics);
	        statusLabel.setText("Viewing: " + record.getDisplayName());
	    }
	}
	
	private void deleteSelectedAnalysis() {
	    int index = historyList.getSelectedIndex();
	    if (index >= 0) {
	        analysisHistory.remove(index);
	        saveHistory();
	        updateHistoryList();
	        tableModel.setRowCount(0);
	        statusLabel.setText("Analysis deleted");
	    }
	}
	
	private void deleteAllAnalyses() {
	    int confirm = JOptionPane.showConfirmDialog(mainFrame, 
	        "Delete ALL analysis history?", "Confirm", 
	    JOptionPane.YES_NO_OPTION);
	
	if (confirm == JOptionPane.YES_OPTION) {
	    analysisHistory.clear();
	    saveHistory();
	    updateHistoryList();
	    tableModel.setRowCount(0);
	    statusLabel.setText("All history cleared");
	    }
	}
	
	
	
	private void saveHistory() {
	    try (ObjectOutputStream oos = new ObjectOutputStream(
	            new FileOutputStream(HISTORY_FILE))) {
	        oos.writeObject(analysisHistory);
	    } catch (IOException e) {
	        System.err.println("Error saving history: " + e.getMessage());
	        e.printStackTrace();
	    }
	}
	
	@SuppressWarnings("unchecked")
	private void loadHistory() {
	    File file = new File(HISTORY_FILE);
	    if (file.exists()) {
	        try (ObjectInputStream ois = new ObjectInputStream(
	                new FileInputStream(file))) {
	            analysisHistory = (List<AnalysisRecord>) ois.readObject();
	            updateHistoryList();
	        } catch (IOException | ClassNotFoundException e) {
	            System.err.println("Error loading history: " + e.getMessage());
	        }
	    }
	}*/

}
