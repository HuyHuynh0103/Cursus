package com.fsa.cursus.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "chapters")
public class Chapter implements Serializable {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "chapter_id")
  private Long chapterId;

  @Column(name = "title", nullable = false, length = 150)
  @NotBlank(message = "Title cannot be blank")
  private String title;

  @Column(name = "description", columnDefinition = "MEDIUMTEXT")
  private String description;

  @Column(name = "status", nullable = false)
  @NotNull(message = "Status is required")
  private boolean status;

  @Column(name = "created_at")
  private long createdAt;

  @Column(name = "updated_at")
  private long updatedAt;

  @ManyToOne
  @JoinColumn(name = "course_id")  // Khóa ngoại liên kết với bảng Course
  private Course course;

  @OneToMany(mappedBy = "chapter", fetch = FetchType.LAZY, orphanRemoval = true)
  private List<Lesson> lessons = new ArrayList<>();  // Một chương có nhiều bài học
}
