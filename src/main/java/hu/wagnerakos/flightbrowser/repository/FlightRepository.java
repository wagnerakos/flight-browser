package hu.wagnerakos.flightbrowser.repository;

import hu.wagnerakos.flightbrowser.entity.Flight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FlightRepository extends JpaRepository<Flight, String> {
}
