package com.example.scantrap.gadget;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

@Entity
public class Gadget {

    @Id
    @GeneratedValue
    private Long id;
}
