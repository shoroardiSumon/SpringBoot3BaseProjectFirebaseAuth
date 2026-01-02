package com.example.base.repository;

import com.example.base.entity.UserDevices;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserDevicesRepository extends JpaRepository<UserDevices, Integer> {
     /**
      * Finds all UserDevices associated with a specific user ID.
      *
      * @param userId the ID of the user whose devices are to be retrieved
      * @return a list of UserDevices associated with the specified user ID
      */
    List<UserDevices> findByUserId(Integer userId);
}

