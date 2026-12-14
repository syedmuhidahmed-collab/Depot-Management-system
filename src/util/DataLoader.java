/*
 * complete every method and constructor marked TODO.
 * Do NOT change the package, the class name, or any method or constructor
 * name, parameter list or return type. You may add private fields and
 * private helper methods.
 */
package util;

import model.InvalidParcelDataException;
import model.Customer;
import model.Parcel;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads Parcel and Customer data from plain-text, comma-separated files.
 *
 * Expected parcel file format, one parcel per line:
 *   id,weight,length,width,height,daysInDepot
 *   e.g. C101,10,2,5,2,2
 *
 * Expected customer file format, one customer per line:
 *   sequenceNumber,name,parcelId
 *   e.g. 1,John Brown,C101
 *
 * Blank lines and lines starting with '#' are ignored in both files.
 */
public final class DataLoader {

    private DataLoader() {
        // utility class: no instances
    }

    /**
     * Reads parcels from a text file in the format described above. Leading
     * and trailing spaces around each line and each field are ignored.
     *
     * @param filePath path of the parcel data file
     * @return the parcels, in file order
     * @throws IOException                if the file cannot be read
     * @throws InvalidParcelDataException if a line does not have exactly six
     *                                    fields, or holds invalid parcel data
     */
    public static List<Parcel> loadParcels(String filePath) throws IOException, InvalidParcelDataException {
    	List<Parcel> parcels = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;

            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                String[] fields = line.split(",", -1);

                if (fields.length != 6) {
                    throw new InvalidParcelDataException("Invalid parcel data: " + line);
                }

                try {
                    String id = fields[0].trim();
                    double weight = Double.parseDouble(fields[1].trim());
                    double length = Double.parseDouble(fields[2].trim());
                    double width = Double.parseDouble(fields[3].trim());
                    double height = Double.parseDouble(fields[4].trim());
                    int daysInDepot = Integer.parseInt(fields[5].trim());

                    parcels.add(new Parcel(id, weight, length, width, height, daysInDepot));

                } catch (NumberFormatException e) {
                    throw new InvalidParcelDataException("Invalid parcel data: " + line);
                }
            }
        }

        return parcels;
    }
    	// placeholder so that the class compiles: replace it
    

    /**
     * Reads customers from a text file in the format described above. Leading
     * and trailing spaces around each line and each field are ignored.
     *
     * @param filePath path of the customer data file
     * @return the customers, in file order
     * @throws IOException if the file cannot be read or a line does not have
     *                     three fields
     */
    public static List<Customer> loadCustomers(String filePath) throws IOException {
    	List<Customer> customers = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;

            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                String[] fields = line.split(",", -1);

                if (fields.length != 3) {
                    throw new IOException("Invalid customer data: " + line);
                }

                try {
                    int sequenceNumber = Integer.parseInt(fields[0].trim());
                    String name = fields[1].trim();
                    String parcelId = fields[2].trim();

                    customers.add(new Customer(sequenceNumber, name, parcelId));

                } catch (IllegalArgumentException e) {
                    throw new IOException("Invalid customer data: " + line, e);
                }
            }
        }
        return customers;// placeholder so that the class compiles: replace it
    }
}
