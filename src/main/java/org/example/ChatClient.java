package org.example;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ChatClient extends Thread{

    Socket s;
    BufferedReader input;
    PrintWriter output;
    ChatClientUI ui;
    int myId = -1;

    public ChatClient(ChatClientUI ui)
    {
        this.ui=ui;
    }

    public void run(){
        try{
            s = new Socket("localhost" , 5000);

            input = new BufferedReader(new InputStreamReader(s.getInputStream()));

            output = new PrintWriter(s.getOutputStream(), true);

            String msg;
            while ((msg = input.readLine()) != null)
            {
                if (msg.startsWith("ID:")) {
                    myId = Integer.parseInt(msg.substring(3));
                } else if (msg.contains(":")) {
                    String idStr = msg.substring(0, msg.indexOf(":"));
                    try {
                        int senderId = Integer.parseInt(idStr);
                        String message = msg.substring(msg.indexOf(":") + 1);
                        boolean isFromMe = (senderId == myId);
                        ui.showMessage(message, isFromMe);
                    } catch (Exception e) {
                        ui.showMessage(msg, false);
                    }
                } else {
                    ui.showMessage(msg, false);
                }
            }
        }  catch (Exception e)
        {
            ui.showMessage("Connection error", false);
        }
    }

    public void send(String msg) {
        output.println(msg);
    }

}
