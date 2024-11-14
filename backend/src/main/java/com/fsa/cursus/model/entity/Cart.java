package com.fsa.cursus.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "cart")
public class Cart {

  /*
  *
  * Attributes
  *
  * */
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "cart_id")
  private long cartId;

  @NotNull
  @Column(name = "total_item")
  private int totalItem;

  @NotNull
  @Column(name = "total_price")
  private double totalPrice;

  @NotNull
  @Column(name = "created_at", nullable = false, updatable = false)
  private long createdAt = System.currentTimeMillis();

  /*
  *
  * Relations
  *
  * */
  @ManyToOne
  @JoinColumn(name = "account_id")
  private Account account;

  @OneToMany(mappedBy = "cart")
  private Set<CartDetail> cartDetailSet = new HashSet<>();
}
