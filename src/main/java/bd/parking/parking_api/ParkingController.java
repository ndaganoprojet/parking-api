package bd.parking.parking_api;

import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;

@RestController
public class ParkingController {
    private final ParkingRepository repository;

public ParkingController(ParkingRepository repository) {
    this.repository = repository;
    this.repository.createTable();
}
    @GetMapping ("/vehicles")
    public List<Vehicle> vehicle(){

        return repository.getAllVehicles();
    }
    @PostMapping ("/vehicles")
    public String addVehicle(@RequestBody Vehicle vehicle){
repository.save(vehicle);
        return "Vehicle " + vehicle.plateNumber + " received";
    }
    @DeleteMapping("/vehicles/{plate}")
public String deleteVehicle(@PathVariable String plate){
repository.deleteVehicle(plate);
    return "Vehicle with plate " + plate + " was  deleted ";
}
@PutMapping("/vehicles/{plate}")

public String updateVehicle (@PathVariable String plate, @RequestBody Vehicle vehicle){
repository.updateVehicle(plate,vehicle.ownerName);
    return "The new name is  "+ plate + " updated" ;
}




}
