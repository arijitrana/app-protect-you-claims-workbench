package com.protectyou.claimsworkbench.respository;

import com.protectyou.claimsworkbench.entity.Repairer;
import com.protectyou.claimsworkbench.enums.PolicyType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RepairerRepository extends JpaRepository<Repairer, Long> {

    List<Repairer> findByRepairerTypeAndMarketAndActiveFlagTrueOrderByName(PolicyType repairerType, String market);
}
