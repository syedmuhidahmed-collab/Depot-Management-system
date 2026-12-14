
/*
 * complete every method and constructor marked TODO.
 * Do NOT change the package, the class name, or any method or constructor
 * name, parameter list or return type. You may add private fields and
 * private helper methods.
 */
package model;

/**
 * Represents a depot worker: the class responsible for processing
 * customers from the queue, calculating the collection fee for their
 * parcel, and releasing (marking as collected) that parcel.
 *
 * Fee formula (fixed and deterministic, for testability):
 *   fee = (weight * 0.5) + (volume * 0.1) + (daysInDepot * 0.2)
 *   if the parcel ID starts with 'X', a 10% discount is then applied
 *   the result is rounded to 2 decimal places
 */
public class Worker {

    private String name;

    /**
     * Creates a worker.
     *
     * @param name the worker's name (must not be null or blank)
     * @throws IllegalArgumentException if name is null or blank
     */
    public Worker(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Worker name cannot be null or blank");
        }
        this.name = name;
    }

    /**
     * @return the worker's name
     */
    public String getName() {
        return name;
    }

    /**
     * Calculates the collection fee for the given parcel using the fixed
     * formula described in the class documentation above.
     */
    public double calculateFee(Parcel parcel) {
        if (parcel == null) {
            throw new IllegalArgumentException("Parcel cannot be null");
        }

        double fee = (parcel.getWeight() * 0.5)
                + (parcel.getVolume() * 0.1)
                + (parcel.getDaysInDepot() * 0.2);

        if (parcel.getId().startsWith("X")) {
            fee = fee * 0.9;
        }

        return Math.round(fee * 100.0) / 100.0;
    }

  /**
  * Processes the customer at the front of the queue: looks up their
  * parcel, calculates the fee, marks the parcel as collected, logs the
  * event, and returns a ProcessingResult describing what happened.
  *
  * Returns a failure ProcessingResult (never null, never throws) if the
  * queue is empty, if the customer's parcel cannot be found, or if that
  * parcel has already been collected.
  */
    public ProcessingResult processNextCustomer(CustomerQueue queue, ParcelMap parcels) {
        if (queue == null) {
            throw new IllegalArgumentException("Customer queue cannot be null");
       }

        if (parcels == null) {
            throw new IllegalArgumentException("Parcel map cannot be null");
       }

        if (queue.isEmpty()) {
            return ProcessingResult.failure("No customers are waiting in the queue");
      }

        Customer customer = queue.peek();

        if (customer == null) {
            return ProcessingResult.failure("No customers are waiting in the queue");
       }

        Parcel parcel = parcels.getParcel(customer.getParcelId());

        if (parcel == null) {
            queue.dequeue();
            Log.getInstance().logEvent(
                    "Parcel not found for customer: " + customer.getName());
            return ProcessingResult.failure(
                    "Parcel not found: " + customer.getParcelId());
     }

        if (parcel.isCollected()) {
            queue.dequeue();
            Log.getInstance().logEvent(
                    "Parcel already collected: " + parcel.getId());
            return ProcessingResult.failure(
            		"Parcel already collected: " + parcel.getId());
      }
        queue.dequeue();

        double fee = calculateFee(parcel);
        parcel.setCollected(true);

        Log.getInstance().logEvent(
                "Parcel " + parcel.getId()
                + " collected by " + customer.getName()
                + ", fee £" + fee
        );

        return ProcessingResult.success(customer, parcel, fee);
    }
}
