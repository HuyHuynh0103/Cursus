package com.fsa.cursus.model.response;

import com.fsa.cursus.model.entity.Lesson;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class ChapterLessonsResponse {

  private long chapterId;
  private Set<Lesson> lessonSet;
}
