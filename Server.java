import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class Server extends Frame implements Runnable, ActionListener {
    TextArea textArea;
    TextField textField;
    Button send;
    Thread chat;
    Socket socket;
    ServerSocket serverSocket;
    DataInputStream dataInputStream;
    DataOutputStream dataOutputStream;

    Server() {
        // Initialize UI components
        textArea = new TextArea();
        textField = new TextField();
        send = new Button("Send");

        // Set layout manager
        setLayout(new BorderLayout());

        // Styling TextArea
        textArea.setEditable(false);
        textArea.setBackground(new Color(240, 240, 240));
        textArea.setFont(new Font("Arial", Font.PLAIN, 14));
        textArea.setForeground(Color.BLACK);

        // Styling TextField
        textField.setFont(new Font("Arial", Font.PLAIN, 14));
        textField.setPreferredSize(new Dimension(400, 30)); // Ensuring the text field is visible
        textField.setBackground(new Color(255, 255, 255)); // White background

        // Styling Button
        send.setFont(new Font("Arial", Font.BOLD, 14));
        send.setBackground(new Color(50, 150, 255));
        send.setForeground(Color.WHITE);

        // ActionListener for the send button
        send.addActionListener(this);

        // Panel for input
        Panel inputPanel = new Panel();
        inputPanel.setLayout(new FlowLayout(FlowLayout.LEFT));  
        inputPanel.add(textField);
        inputPanel.add(send);

        // Add components to the layout
        add(textArea, BorderLayout.CENTER);
        add(inputPanel, BorderLayout.SOUTH); 

        // Set the frame properties
        setTitle("Chat Server");
        setSize(500, 500);
        setVisible(true);
        setResizable(false);

        // Add window close behavior
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                System.exit(0);
            }
        });

        // Try to establish server socket
        try {
            serverSocket = new ServerSocket(9898);
            System.out.println("Server started, waiting for client...");

            // Accept client connection
            socket = serverSocket.accept();
            System.out.println("Client connected.");

            // Initialize input and output streams after accepting the client connection
            dataInputStream = new DataInputStream(socket.getInputStream());
            dataOutputStream = new DataOutputStream(socket.getOutputStream());

            // Start the chat thread to receive messages
            chat = new Thread(this);
            chat.setDaemon(true);
            chat.start();

        } catch (Exception e) {
            System.out.println("Error: " + e);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String msg = textField.getText();
        if (!msg.isEmpty()) {
            textArea.append("Me: " + msg + "\n");
            textField.setText(""); 
            try {
                dataOutputStream.writeUTF(msg);
                dataOutputStream.flush();
            } catch (Exception e1) {
                System.out.println("Error: " + e1);
            }
        }
    }

    @Override
    public void run() {
        while (true) {
            try {
                String msg = dataInputStream.readUTF();
                textArea.append("You: " + msg + "\n");
            } catch (Exception e) {
                System.out.println("Error: " + e);
            }
        }
    }

    public static void main(String[] args) {
        new Server();
    }
}
