package bd.parking.parking_api;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/vehicles")
public class ParkingController {

    private final ParkingRepository repository;

    public ParkingController(ParkingRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Vehicle> getAll() {
        return repository.getAllVehicles();
    }

    @PostMapping
    public ResponseEntity<?> add(@RequestBody Vehicle vehicle) {
        if (isBlank(vehicle.plateNumber) || isBlank(vehicle.ownerName)) {
            return error(HttpStatus.BAD_REQUEST, "plateNumber and ownerName are required");
        }
        if (repository.findByPlate(vehicle.plateNumber).isPresent()) {
            return error(HttpStatus.CONFLICT, "Plate " + vehicle.plateNumber + " is already parked");
        }
        repository.save(vehicle);
        return ResponseEntity.status(HttpStatus.CREATED).body(vehicle);
    }

    @PutMapping("/{plate}")
    public ResponseEntity<?> update(@PathVariable String plate, @RequestBody Vehicle vehicle) {
        if (isBlank(vehicle.ownerName)) {
            return error(HttpStatus.BAD_REQUEST, "ownerName is required");
        }
        if (repository.findByPlate(plate).isEmpty()) {
            return error(HttpStatus.NOT_FOUND, "No vehicle with plate " + plate);
        }
        repository.updateVehicle(plate, vehicle.ownerName);
        return ResponseEntity.ok(repository.findByPlate(plate).get());
    }

    @DeleteMapping("/{plate}")
    public ResponseEntity<?> delete(@PathVariable String plate) {
        if (repository.deleteVehicle(plate) == 0) {
            return error(HttpStatus.NOT_FOUND, "No vehicle with plate " + plate);
        }
        return ResponseEntity.noContent().build();
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }

    private static ResponseEntity<Map<String, String>> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("message", message));
    }
    @GetMapping("/{plate}")
public ResponseEntity<?> get(@PathVariable String plate) {
    
    if (repository.findByPlate(plate).isEmpty()) {
        return error(HttpStatus.NOT_FOUND, "No vehicle with plate " + plate);
    }
    return ResponseEntity.ok(repository.findByPlate(plate).get());
}
    
}
