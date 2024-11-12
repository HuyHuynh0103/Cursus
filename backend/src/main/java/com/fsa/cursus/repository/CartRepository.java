package com.fsa.cursus.repository;

import com.fsa.cursus.model.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {

  @Query("SELECT c FROM Cart c WHERE c.account.accountId = :accountId")
  List<Cart> getAllCartFromAccountId(@Param("accountId") Long accountId);
}
