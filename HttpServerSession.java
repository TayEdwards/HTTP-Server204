import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.nio.file.*;

//NAME TAYLAH EDWARDS
//ID: 1593495

public class HttpServerSession extends Thread {

    private Socket socket;

    public HttpServerSession(Socket socket) {
        this.socket = socket;
    }

    /**
     * Create our session on a new thread so we can have concurrent sessions running
     * hopefully
     */
    @Override
    public void run() {
        try {

            BufferedReader read = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            BufferedOutputStream bos = new BufferedOutputStream(socket.getOutputStream());
            HttpServerRequest request = new HttpServerRequest();
            String input;

            // so long as the request is not done and there is a line to read we want to
            // proccess the input
            while (!request.isDone() && (input = read.readLine()) != null) {
                request.process(input);
            }

            // get our files and host
            String fileRequest = request.getFile();
            String host = request.getHost();

            // if we dont have a host we use local host with portnum 50000 feel like the
            // number should be more dynamic tho \_(-_-)_/
            if (host == "null") {
                host = "localhost:50001";
            }

            // create our file path using our host and file request this gets the whole file path. was using to debug and print out
            Path filePath = Paths.get(host, fileRequest).toAbsolutePath();

            //print out our file path for debugging purposes
            //System.out.println("Host: " + host);
            //System.out.println("File Request: " + fileRequest);
            //System.out.println("File Path: " + filePath.toString());
            
            // create our inputstream to read the file which is located at the file path
            try (FileInputStream fis = new FileInputStream(filePath.toString())) {
                byte[] buffer = new byte[1024]; // 1kb
                int bytesRead;

                //status 200 OK
                println(bos, "HTTP/1.1 200 OK");
                println(bos, "Server: HTTP Server");
                println(bos, "Content-Length: " + fis.available());
                println(bos, "Content-Type: " + contentType(filePath.toString()));
                println(bos, "");

                // read the file and catch the end of the stream
                while ((bytesRead = fis.read(buffer)) != -1) {
                    bos.write(buffer, 0, bytesRead);
                    //Thread.sleep(1000);
                }
                bos.flush();

            } catch (IOException e) {
                //404 error message
                errorMessage(bos, fileRequest);
            }

        } catch (Exception e) {
            System.err.println("Exception :" + e);
        } finally {
            try {
                socket.close();
            } catch (IOException e) {
                System.err.println("Cant close socket error:  " + e);
            }
        }
    }

    /**
     * our error 404 message so we can surround our try catch with !file.exists() then put error in the else statement
     * however i couldnt get file.exists working so i have just left this method to use in the 404 error message
     * 
     * @param bos         our buffered out put stream
     * @param fileRequest the file name we are trying to request
     * @throws IOException input and output exeception just because we are working with our BOS
     */
    public void errorMessage(BufferedOutputStream bos, String fileRequest) throws IOException{
        // error 404 message
        println(bos, "HTTP/1.1 404 NOT FOUND");
        println(bos, "Server: HTTP Server");
        println(bos, "");
        println(bos, "Error 404 the file " + fileRequest + " was not found");
        //remember to flush it else we get connection problem
        bos.flush();
    }

    /**
     * Create the string for returning the content type e.g html = text/html
     * 
     * @param fileRequest this is our file path
     * @return should return either html or image png else nothing
     */
    private String contentType(String fileRequest) {
        if (fileRequest.endsWith(".html")) {
            return "text/html";
        }
        if (fileRequest.endsWith(".png")) {
            return "image/png";
        } else {
            return "doesn't exist";
        }
    }

    /**
     * 
     * @param bos buffered out put stream we are using
     * @param s   the string we want to display to the webpage
     * @return boolean?? what is it for
     */
    private boolean println(BufferedOutputStream bos, String s) {
        String news = s + "\r\n";
        byte[] array = news.getBytes();
        try {
            bos.write(array, 0, array.length);
        } catch (IOException e) {
            return false;
        }
        return true;
    }
}
