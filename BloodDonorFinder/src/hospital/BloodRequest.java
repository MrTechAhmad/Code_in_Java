package hospital;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * BloodRequest - value object representing a hospital blood request.
 * OOP Concepts: Encapsulation, Serializable
 */
public class BloodRequest implements Serializable {

    private static final long serialVersionUID = 5L;

    private String hospitalName;
    private String bloodGroup;
    private int unitsRequested;
    private int matchingDonorsFound;
    private String requestTime;
    private String status;

    public BloodRequest(String hospitalName, String bloodGroup, int units, int donors) {
        this.hospitalName = hospitalName;
        this.bloodGroup = bloodGroup;
        this.unitsRequested = units;
        this.matchingDonorsFound = donors;
        this.requestTime = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        this.status = donors >= units ? "FULFILLED" : "PARTIAL";
    }

    public String getHospitalName() { return hospitalName; }
    public String getBloodGroup() { return bloodGroup; }
    public int getUnitsRequested() { return unitsRequested; }
    public int getMatchingDonorsFound() { return matchingDonorsFound; }
    public String getRequestTime() { return requestTime; }
    public String getStatus() { return status; }

    public Object[] toTableRow() {
        return new Object[]{hospitalName, bloodGroup, unitsRequested,
                matchingDonorsFound, status, requestTime};
    }

    @Override
    public String toString() {
        return String.format("BloodRequest[Hospital=%s, Group=%s, Units=%d, Found=%d, Status=%s]",
                hospitalName, bloodGroup, unitsRequested, matchingDonorsFound, status);
    }
}
