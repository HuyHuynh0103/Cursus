package com.fsa.cursus.repository;

import com.fsa.cursus.model.entity.Cart;
import com.fsa.cursus.model.entity.CartDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {

  @Query("SELECT c FROM Cart c WHERE c.account.accountId = :accountId")
  List<Cart> getAllCartFromAccountId(@Param("accountId") Long accountId);

  @Modifying
  @Transactional
  @Query(value = "DELETE FROM course_account WHERE account_id = :accountId", nativeQuery = true)
  void deleteCartFromAccount(@Param("accountId") Long accountId);

  @Query("""
    SELECT ca FROM CartDetail ca 
      WHERE ca.account.accountId = :accountId 
        AND ca.course.courseId = :courseId
  """)
  Optional<CartDetail> checkCourseHasBought(@Param("accountId") Long accountId, @Param("courseId") Long courseId);
}
