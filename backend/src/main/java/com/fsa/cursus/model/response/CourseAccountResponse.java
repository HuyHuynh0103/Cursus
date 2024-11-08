package com.fsa.cursus.model.response;

import com.fsa.cursus.model.entity.Account;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.Set;

@Getter
@Setter
public class CourseAccountResponse implements Serializable {

  private long courseId;
  private long accountId;
}
