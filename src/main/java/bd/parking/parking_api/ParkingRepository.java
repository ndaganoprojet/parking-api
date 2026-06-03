package bd.parking.parking_api;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ParkingRepository {

    private JdbcTemplate jdbc;

    public ParkingRepository (JdbcTemplate jdbc){
        this.jdbc=jdbc;
    }

    public void createTable (){
           String sql = "CREATE TABLE IF NOT EXISTS vehicles ("
                   + "plate TEXT PRIMARY KEY,"
                   + "owner TEXT,"
                   + "category TEXT)";
        jdbc.execute(sql);
    }
    public List <Vehicle> getAllVehicles(){
return jdbc.query("SELECT * FROM vehicles", (rs, rowNum) -> {
    return new Vehicle(
        rs.getString("plate"),
        rs.getString("owner"),
        rs.getString("category")
    );
});

    }
    public void save(Vehicle vehicle){
String sql="INSERT INTO vehicles (plate, owner,category) VALUES(?,?,?)";
jdbc.update(sql, vehicle.plateNumber,vehicle.ownerName,vehicle.category);

    }
    public void deleteVehicle (String plate){
        String sql="DELETE FROM vehicles WHERE plate=?";
        jdbc.update(sql, plate);
    }
    public void updateVehicle(String plate, String newOwner){
        String sql="UPDATE vehicles SET owner=? WHERE plate=?";
        jdbc.update(sql, newOwner, plate);
    }
}