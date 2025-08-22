package com.microservice.orderservice.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "ORDER_MICROSERVICE")
public class Order {

	@Id
	//@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;
	private String orderName;
	private int quantity;
	private double price;

	public Order() {
		super();
	}

	public Order(int id, String orderName, int quantity, double price) {
		super();
		this.id = id;
		this.orderName = orderName;
		this.quantity = quantity;
		this.price = price;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getName() {
		return orderName;
	}

	public void setName(String orderName) {
		this.orderName = orderName;
	}

	public int getQty() {
		return quantity;
	}

	public void setQty(int qty) {
		this.quantity = qty;
	}

	public double getPrice() {
		return price;
	}

	public void setPrice(double price) {
		this.price = price;
	}

	@Override
	public String toString() {
		return "Order [id=" + id + ", name=" + orderName + ", qty=" + quantity + ", price=" + price + "]";
	}

}
