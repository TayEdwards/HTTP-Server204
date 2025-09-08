import java.net.*;
import java.io.*;
import java.util.*;
//NAME TAYLAH EDWARDS
//ID: 1593495
class HttpServer
{
    public static void main(String[] args){
        int portNum = 50001;
        System.out.println("Web server starting on " + portNum);
        try{
            //try making out server socket with the portNumber
            try(ServerSocket serverSocket = new ServerSocket(portNum)){
                while(true){
                    Socket soc = serverSocket.accept(); //accepts connection
                    InetAddress clientSocket = soc.getInetAddress();    //get the client inetaddress. WHOS CONNECTING
                    String clientIP = clientSocket.getHostAddress();    //get the ip addres 
                    System.out.println("Connect received from ip address: "+ clientIP); //print out ip address

                    //create our server session
                    HttpServerSession session = new HttpServerSession(soc);
                    //create our thread on the session
                    session.start();
                }
            }
        }catch(Exception e){
            System.err.println(e);
        }

    }
}