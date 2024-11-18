package com.fsa.cursus.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "courses")
@NoArgsConstructor
@AllArgsConstructor
public class Course implements Serializable {

  /*
   *
   * Attributes
   *
   * */
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "course_id")
  private Long courseId;

  @Column(name = "name", nullable = false, length = 100)
  private String name;

  @Column(name = "description", length = 500)
  private String description;

  @Column(name = "image")
  private String image;

  @Column(name = "summary", length = 200)
  private String summary;

  @Column(name = "total_duration")
  private int totalDuration; // Đơn vị: phút

  @Column(name = "price", nullable = false)
  private double price;  // Giá bán

  @Column(name = "created_at")
  private long createdAt;

  @Column(name = "updated_at")
  private long updatedAt;
  /*
   *
   * Relations
   *
   * */
  @OneToMany(mappedBy = "course", fetch = FetchType.LAZY, orphanRemoval = true)
  private Set<Feedback> feedbacks = new HashSet<>();

  @OneToMany(mappedBy = "course", fetch = FetchType.LAZY, orphanRemoval = true)
  private List<Chapter> chapters = new ArrayList<>();  // Một khóa học có nhiều chương

  @OneToMany(mappedBy = "course")
  private Set<CartDetail> cartDetailSet = new HashSet<>();

  @ManyToOne
  @JoinColumn(name = "account_id")  // Khóa ngoại liên kết với bảng Account
  private Account account;

  @ManyToMany
  @JoinTable(name = "course_category",
          joinColumns = @JoinColumn(name = "course_id"),
          inverseJoinColumns = @JoinColumn(name = "category_id", referencedColumnName = "category_id")
  )
  private Set<Category> categorySet;

  @ManyToMany
  @JoinTable(name = "course_account",
    joinColumns = @JoinColumn(name = "course_id"),
    inverseJoinColumns = @JoinColumn(name = "account_id", referencedColumnName = "account_id")
  )
  private Set<Account> accountSet;


  public Course(Long courseId) {
    this.courseId = courseId;
  }

  public Course(long l, String testCourse, String test, Object o, String test1, int i, double v, long l1, long l2) {
  }
}
