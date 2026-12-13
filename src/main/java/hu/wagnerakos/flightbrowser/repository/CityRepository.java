package hu.wagnerakos.flightbrowser.repository;

import hu.wagnerakos.flightbrowser.entity.City;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CityRepository extends JpaRepository<City, String> {
}
