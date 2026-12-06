package tradeserver;

import java.awt.Font;
import java.awt.GridLayout;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import main.UserAccounts;

public class CardTrade extends JFrame {
    private String playerName;
    private int[] myCards = new int[20];
    private int[] dupes = new int[20];
    private String[] cardnames= new String[20];

    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;

    // GUI Components
    private JComboBox<String> myCardDropdown;
    private JLabel theirOfferLabel;
    private JLabel statusLabel;
    private JButton offerButton;
    private JButton acceptButton;

    // Trade State
    private String myCurrentOffer = null;
    private String theirCurrentOffer = null;
    private boolean iAccepted = false;
    private boolean theyAccepted = false;

    public CardTrade(String playerName, int[] card, int[] dupes, boolean isHost, String hostIp, int port) {
        this.playerName = playerName;
        for(int i=0;i<20;i++){
            this.myCards[i]=card[i];
            this.dupes[i]=dupes[i];
        }
        
        for (int i=0; i<myCards.length;i++) {
            if (myCards[i]==0) {
                cardnames[i]=null;
                continue;
            }
            cardnames[i] = (i+1)+" Card, Duplicates: "+dupes[i];
        }

        setupGUI();
        connectNetwork(isHost, hostIp, port);
    }

    private void setupGUI() {
        setTitle("Card Trade Window - " + playerName);
        setSize(420, 260);
        setLocationRelativeTo(null); // Centers the pop-up window
        setLayout(new GridLayout(5, 1, 10, 10));

        // 1. My Card Selection
        JPanel myPanel = new JPanel();
        myPanel.add(new JLabel("Your Cards:"));
        myCardDropdown = new JComboBox<>(cardnames);
        myPanel.add(myCardDropdown);
        offerButton = new JButton("Offer Selected Card");
        myPanel.add(offerButton);
        add(myPanel);

        // 2. Partner's Offer Display
        JPanel theirPanel = new JPanel();
        theirOfferLabel = new JLabel("Partner's Offer: [Waiting...]");
        theirOfferLabel.setFont(new Font("Arial", Font.BOLD, 14));
        theirPanel.add(theirOfferLabel);
        add(theirPanel);

        // 3. Accept Button
        JPanel actionPanel = new JPanel();
        acceptButton = new JButton("Accept Trade");
        acceptButton.setEnabled(false); // Disabled until both players offer a card
        actionPanel.add(acceptButton);
        add(actionPanel);

        // 4. Status Bar
        statusLabel = new JLabel("Status: Initializing connection...", SwingConstants.CENTER);
        add(statusLabel);

        // Button Listeners
        offerButton.addActionListener(e -> sendOffer());
        acceptButton.addActionListener(e -> acceptTrade());

        setVisible(true);
    }

    private void connectNetwork(boolean isHost, String hostIp, int port) {
        new Thread(() -> {
            try {
                if (isHost) {
                    updateStatus("Waiting for trading partner on port " + port + "...");
                    ServerSocket serverSocket = new ServerSocket(port);
                    socket = serverSocket.accept();
                } else {
                    updateStatus("Connecting to " + hostIp + ":" + port + "...");
                    socket = new Socket(hostIp, port);
                }

                out = new PrintWriter(socket.getOutputStream(), true);
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                updateStatus("Connected! Select a card to offer.");

                listenForMessages();
            } catch (IOException e) {
                updateStatus("Connection Error: " + e.getMessage());
            }
        }).start();
    }

    private void listenForMessages() {
        try {
            String message;
            while ((message = in.readLine()) != null) {
                if (message.startsWith("OFFER:")) {
                    theirCurrentOffer = message.substring(6);
                    iAccepted = false;
                    theyAccepted = false;
                    SwingUtilities.invokeLater(() -> {
                        theirOfferLabel.setText("Partner's Offer: " + theirCurrentOffer);
                        acceptButton.setEnabled(myCurrentOffer != null && theirCurrentOffer != null);
                        updateStatus("Partner offered " + theirCurrentOffer + ". Click Accept to confirm.");
                    });
                } else if (message.equals("ACCEPT")) {
                    theyAccepted = true;
                    updateStatus("Partner accepted the trade!");
                    checkTradeCompletion();
                }
            }
        } catch (IOException e) {
            updateStatus("Partner disconnected.");
        }
    }

    private void sendOffer() {
        if (out == null || myCardDropdown.getSelectedItem() == null) return;
        myCurrentOffer = myCardDropdown.getSelectedItem().toString();
        iAccepted = false;
        theyAccepted = false;
        String cur;
        if(myCurrentOffer.substring(1,2).equals(" ")) {
            cur = myCurrentOffer.substring(0,1);
        }
        else {
            cur = myCurrentOffer.substring(0,2);
        }
        int my = Integer.parseInt(cur);
        my--;
        int val = myCards[my];
        if(val==0){
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(this,
                        "Cannot trade card. Not enough.",
                        "Trade Error",
                        JOptionPane.ERROR_MESSAGE);
                    updateStatus("Trade failed. You don't have the card you offered.");
                });
                iAccepted = false;
                return;
            }
        out.println("OFFER:" + myCurrentOffer);
        acceptButton.setEnabled(theirCurrentOffer != null);
        updateStatus("You offered: " + myCurrentOffer);
    }

    private void acceptTrade() {
        if (out == null) return;
        String theirCur;
        if(theirCurrentOffer.substring(1,2).equals(" ")) {
            theirCur = theirCurrentOffer.substring(0,1);
        }
        else {
            theirCur = theirCurrentOffer.substring(0,2);
        }
        int their = Integer.parseInt(theirCur);
        if (dupes[their-1] >= 9) {
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(this,
                        "Cannot accept trade. You already have the maximum number of duplicates for this card.",
                        "Trade Error",
                        JOptionPane.ERROR_MESSAGE);
                updateStatus("Trade failed. You already have the maximum number of duplicates for this card.");
            });
            iAccepted = false;
            return;
        }
        iAccepted = true;
        acceptButton.setEnabled(false);
        out.println("ACCEPT");
        updateStatus("You accepted. Waiting for partner...");
        try{
            checkTradeCompletion();
        } catch (IOException e) {
            System.out.println("error");
        }
    }

    private synchronized void checkTradeCompletion() throws IOException{
        if (iAccepted && theyAccepted) {
            if(myCurrentOffer.substring(1,2).equals(" ")) {
                myCurrentOffer = myCurrentOffer.substring(0,1);
            }
            else {
                myCurrentOffer = myCurrentOffer.substring(0,2);
            }
            int my = Integer.parseInt(myCurrentOffer);
            if(theirCurrentOffer.substring(1,2).equals(" ")) {
                theirCurrentOffer = theirCurrentOffer.substring(0,1);
            }
            else {
                theirCurrentOffer = theirCurrentOffer.substring(0,2);
            }
            int their = Integer.parseInt(theirCurrentOffer);
            my--; //make sure it is for index not card
            their--;
            loadUserData();
            int val = myCards[my];
            if(val==0){
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this,
                            "Trade Failed! You don't have the card you offered.",
                            "Trade Error",
                            JOptionPane.ERROR_MESSAGE);
                    updateStatus("Trade failed. You don't have the card you offered.");
                });
                iAccepted = false;
                theyAccepted = false;
                return;
            }
            else if (dupes[my] > 0) {
                dupes[my]--;
            }
            else {
                myCards[my]--;
            }

            val = myCards[their];
            if (val == 0) {
                myCards[their] = 1;  
            }
            else if (val == 1 && dupes[their] < 9) {
                dupes[their]++;  
            }
            else{
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this,
                            "Trade Failed! You already have the maximum number of duplicates for this card.",
                            "Trade Error",
                            JOptionPane.ERROR_MESSAGE);
                    updateStatus("Trade failed. You already have the maximum number of duplicates for this card.");
                });
                iAccepted = false;
                theyAccepted = false;
                return;
            }
            UserAccounts.updateCards(playerName, myCards);  //updates cards
            UserAccounts.updateDuplicates(playerName, dupes); //updates dupes

            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(this,
                        "Trade Complete!\nYou gave: " + myCurrentOffer + "\nYou received: " + theirCurrentOffer,
                        "Trade Successful",
                        JOptionPane.INFORMATION_MESSAGE);

                // Reset UI for next trade
                 for (int i=0; i<myCards.length;i++) {
                    if (myCards[i]==0) {
                        cardnames[i]=null;
                        continue;
                    }
                    cardnames[i] = (i+1)+" Card, Duplicates: "+dupes[i];
                }
                myCardDropdown.setModel(new DefaultComboBoxModel<>(cardnames));
                myCurrentOffer = null;
                theirCurrentOffer = null;
                iAccepted = false;
                theyAccepted = false;
                theirOfferLabel.setText("Partner's Offer: [Waiting...]");
                acceptButton.setEnabled(false);
                updateStatus("Saved to Collection. Ready for another trade.");
            });
        }
    }

    public void loadUserData() throws IOException {
        String loggedInUsername =
            UserAccounts.getCurrentUser();

        if (loggedInUsername == null) {
            throw new IllegalStateException(
                "No user is logged in."
            );
        }
        int[] UserCards =  
            UserAccounts.getCards(loggedInUsername);

        int[] UserDup =
            UserAccounts.getDuplicates(loggedInUsername);
        playerName = loggedInUsername;
        myCards = UserCards;
        dupes = UserDup;
    }

    private void updateStatus(String text) {
        SwingUtilities.invokeLater(() -> statusLabel.setText("Status: " + text));
    }

}
