package com.fsa.cursus.repository;

import com.fsa.cursus.model.entity.Account;
import com.fsa.cursus.model.entity.Course;
import com.fsa.cursus.model.response.CourseAccountResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

  Optional<Account> findByUsername(String username);

  Optional<Account> findByEmail(String email);

  Optional<Account> findByResetToken(String resetToken);

  @Modifying
  @Transactional
  @Query(value = "INSERT INTO course_account (course_id, account_id) VALUES (:courseId, :accountId)", nativeQuery = true)
  void insertCourseIntoCart(@Param("accountId") Long accountId, @Param("courseId") Long courseId);

  @Query("SELECT c FROM Course c JOIN c.accountSet a WHERE c.courseId = :courseId AND a.accountId = :accountId")
  Course checkCourseIntoCart(@Param("accountId") Long accountId, @Param("courseId") Long courseId);

  @Query("SELECT c FROM Course c JOIN c.accountSet a WHERE a.accountId = :accountId")
  List<Course> readAllCourseFromAccount(@Param("accountId") Long accountId);

  @Modifying
  @Transactional
  @Query(value = "DELETE FROM course_account WHERE course_id = :courseId AND account_id = :accountId", nativeQuery = true)
  void deleteCourseAccount(@Param("accountId") Long accountId, @Param("courseId") Long courseId);
}

