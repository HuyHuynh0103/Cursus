package com.fsa.cursus.repository;

import com.fsa.cursus.model.entity.CartDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CartDetailRepository extends JpaRepository<CartDetail, Long> {

  @Query("SELECT cd FROM CartDetail cd WHERE cd.account.accountId = :accountId")
  List<CartDetail> getCartDetailFromAccount(@Param("accountId") Long accountId);
}
