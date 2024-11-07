package com.fsa.cursus.model.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "category")
@NoArgsConstructor
@AllArgsConstructor
public class Category {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "category_id")
  private Long categoryId;


  @Column(name = "category_name", unique = true)
  private String categoryName;

  @Column(name = "category_status")
  private Boolean categoryStatus;

  /*
   * Relationship
   * */
  @ManyToMany(mappedBy = "categorySet")
  private Set<Course> courseSet;

  public Category(Long categoryId) {
    this.categoryId = categoryId;
  }
}
