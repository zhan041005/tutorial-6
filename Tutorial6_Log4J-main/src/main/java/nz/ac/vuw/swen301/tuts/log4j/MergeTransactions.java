package nz.ac.vuw.swen301.tuts.log4j;
import org.apache.log4j.Logger;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.text.DateFormat;
import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


/**
 * The purpose of this class is to read and merge financial transactions, and print a summary:
 * - total amount 
 * - highest/lowest amount
 * - number of transactions 
 * @author jens dietrich
 */
public class MergeTransactions {

    private static final Logger fileLogger  = Logger.getLogger("FILE");
    private static final Logger transLogger = Logger.getLogger("TRANSACTIONS");

    private static DateFormat DATE_FORMAT   = new SimpleDateFormat("dd-MM-yyyy");
    private static NumberFormat CURRENCY_FORMAT = NumberFormat.getCurrencyInstance(Locale.getDefault());

    public static void main(String[] args) {
        List<Purchase> transactions = new ArrayList<>();

        readData("transactions1.csv", transactions);
        readData("transactions2.csv", transactions);
        readData("transactions3.csv", transactions);
        readData("transactions4.csv", transactions);

        // print some info for the user  -> INFO
        transLogger.info(transactions.size() + " transactions imported");
        transLogger.info("total value: " + CURRENCY_FORMAT.format(computeTotalValue(transactions)));
        transLogger.info("max value: " + CURRENCY_FORMAT.format(computeMaxValue(transactions)));
    }

    private static double computeTotalValue(List<Purchase> transactions) {
        double v = 0.0;
        for (Purchase p : transactions) v += p.getAmount();
        return v;
    }

    private static double computeMaxValue(List<Purchase> transactions) {
        double v = 0.0;
        for (Purchase p : transactions) v = Math.max(v, p.getAmount());
        return v;
    }

    private static void readData(String fileName, List<Purchase> transactions) {
        File file = new File(fileName);
        String line = null;
        BufferedReader reader = null;

        // print info for user  -> INFO
        transLogger.info("import data from " + fileName);

        try {
            reader = new BufferedReader(new FileReader(file));
            while ((line = reader.readLine()) != null) {
                String[] values = line.split(",");
                Purchase purchase = new Purchase(
                        values[0],
                        Double.parseDouble(values[1]),
                        DATE_FORMAT.parse(values[2])
                );
                transactions.add(purchase);

                // this is for debugging only  -> DEBUG
                fileLogger.debug("imported transaction " + purchase);
            }
        } catch (FileNotFoundException x) {
            // print warning  -> WARN
            fileLogger.warn("file " + fileName + " does not exist - skip");
        } catch (IOException x) {
            // print error message and details  -> ERROR
            fileLogger.error("problem reading file " + fileName, x);
        } catch (ParseException x) {
            fileLogger.error("cannot parse date from string - please check whether syntax is correct: " + line, x);
        } catch (NumberFormatException x) {
            fileLogger.error("cannot parse double from string - please check whether syntax is correct: " + line, x);
        } catch (Exception x) {
            fileLogger.error("exception reading data from file " + fileName + ", line: " + line, x);
        } finally {
            try {
                if (reader != null) reader.close();
            } catch (IOException e) {
                fileLogger.error("cannot close reader used to access " + fileName, e);
            }
        }
    }
}