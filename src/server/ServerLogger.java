package server;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;
public class ServerLogger {
    private final static Logger logger=Logger.getLogger("CarRentalServer");
    static {
        try{
           FileHandler fileHandler=new FileHandler("server.log", true);
           fileHandler.setFormatter(new SimpleFormatter());
           logger.addHandler(fileHandler);
        }catch(Exception e){
            System.out.println("Logger setup error: " + e.getMessage());

        }
    }

    public static void info(String message){
logger.info(message);
    }

     public static void error(String message) {
        logger.log(Level.SEVERE, message);
    }
}
