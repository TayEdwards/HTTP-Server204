//NAME TAYLAH EDWARDS
//ID: 1593495
public class HttpServerRequest {

    private String file = null;
    private String host = null;
    private boolean done = false;
    private int line = 0;

    public boolean isDone() { return done; } //how we tell if we have finished our string
    public String getFile() { return file; } //return our appended file
    public String getHost() { return host; } //if we have a Host


    /**
     * our method for processing the files it takes the string and checks for a well formed GET response
     * if we dont give it file to look for it will take us to home file being index.html
     */
    public void process(String in)
    {
    //if our string is null or empty then we must be done set done to true
     if(in == null || in.isEmpty()){
        done = true;
        return;
     }
     //increment our line counter each time the process is called
     line++;
     //if line = 1 we have started our process
     if(line == 1){
        String parts[] = in.split(" ");
        //this will be well formed get request if three parts length and 1 part is GET at position 0
        if(parts.length == 3 && parts[0].compareTo("GET") == 0){
            //remove the first slash
            String filepath = parts[1].substring(1);
            
            //debugging code
            //System.out.println(in);

            //if we end with / we need to append to the index.html filename
            if(filepath.endsWith("/") || filepath.isEmpty()){
                filepath += "index.html";
            }

            //System.out.println(filepath);
            
            file = filepath;
        }
     }
     //if header is supplied we want to get the text
     else if (in.startsWith("Host: ")) {
         // how much of the text follows?
         host = in.substring(6).trim();
     }
    }
}
