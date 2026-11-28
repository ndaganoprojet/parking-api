package bd.parking.parking_api;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class ParkingRepository {

    private static final RowMapper<Vehicle> MAPPER = (rs, rowNum) -> new Vehicle(
            rs.getString("plate"),
            rs.getString("owner"),
            rs.getString("category"));

    private final JdbcTemplate jdbc;

    public ParkingRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Vehicle> getAllVehicles() {
        return jdbc.query("SELECT * FROM vehicles", MAPPER);
    }

    public Optional<Vehicle> findByPlate(String plate) {
        return jdbc.query("SELECT * FROM vehicles WHERE plate=?", MAPPER, plate)
                .stream().findFirst();
    }

    public void save(Vehicle vehicle) {
        jdbc.update("INSERT INTO vehicles (plate, owner, category) VALUES (?,?,?)",
                vehicle.plateNumber, vehicle.ownerName, vehicle.category);
    }

    // returns how many rows were deleted (0 means the plate did not exist)
    public int deleteVehicle(String plate) {
        return jdbc.update("DELETE FROM vehicles WHERE plate=?", plate);
    }

    public int updateVehicle(String plate, String newOwner) {
        return jdbc.update("UPDATE vehicles SET owner=? WHERE plate=?", newOwner, plate);
    }
}
