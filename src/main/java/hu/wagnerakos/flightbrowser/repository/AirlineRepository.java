package hu.wagnerakos.flightbrowser.repository;

import hu.wagnerakos.flightbrowser.entity.Airline;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AirlineRepository extends JpaRepository<Airline, String> {
}
